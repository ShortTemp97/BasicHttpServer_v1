package com.ot.testing.Testing.basicserver.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.RequestHandlers.GetRequestHandler;
import com.ot.testing.Testing.basicserver.RequestHandlers.HttpRequestHandler;
import com.ot.testing.Testing.basicserver.RequestHandlers.PostRequestHandler;
import com.ot.testing.Testing.basicserver.RequestHandlers.PutRequestHandler;
import com.ot.testing.Testing.basicserver.pojo.HttpParsingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;
import com.ot.testing.Testing.basicserver.pojo.HttpResponse;
import com.ot.testing.Testing.basicserver.pojo.HttpStatusCode;
import com.ot.testing.Testing.basicserver.pojo.HttpWriteResponse;
import com.ot.testing.Testing.basicserver.pojo.PrepareResponse;
import com.ot.testing.Testing.basicserver.utils.BasicConfig;

public class HttpConnectionWorker implements Runnable {
	private static final Logger LOG = LoggerFactory.getLogger(HttpConnectionWorker.class);

	private Socket socket;
	private Path webRoot;

	public HttpConnectionWorker(Socket socket, Path webRoot) {
		this.socket = socket;
		this.webRoot = webRoot;
	}

	@Override
	public void run() {
		LOG.info("Worker started on {}", Thread.currentThread().getName());

		long startTime = System.currentTimeMillis();
		String requestId = Thread.currentThread().getName() + "-" + System.nanoTime();

		OutputStream out = null;
		InputStream in = null;
		try {
			in = new BufferedInputStream(socket.getInputStream());
			out = new BufferedOutputStream(socket.getOutputStream());

			LOG.info("[{}] Worker started", requestId);
			LOG.debug("[{}] Starting HTTP parsing", requestId);
			HttpRequest request = SimpleHttpParser.parse(in);
			LOG.debug("[{}] Parsed request method= '{}' path= '{}' version= '{}'", requestId, request.getMethod(),
					request.getPath(), request.getVersion());
			HttpResponse response = handleResponse(request);
			LOG.debug("[{}] Response prepared status={}", requestId, response.getStatus());
			ResponseWriter writer = new HttpWriteResponse();
			
			LOG.debug("[{}] Writing response status={} bodySize={}", requestId, response.getStatus(),
					response.getBody() == null ? 0 : response.getBody().length);
			writer.write(out, response);
			LOG.debug("[{}] Response sent successfully", requestId);

		} catch (HttpParsingException e) {
			try {
				LOG.warn("[{}] Request failed with status={} reason={}", requestId, e.getStatus(), e.getMessage());
//				HttpResponse response = errorResponse(e);
				byte[] body = ("Error: " + (e.getMessage()!=null? e.getMessage(): e.getStatus().getStatusMessage())).getBytes(StandardCharsets.UTF_8);
				HttpResponse response=PrepareResponse.prepareResponse(e.getStatus(), "text/plain; charset=utf-8", body, null, null);
				out = socket.getOutputStream();
				ResponseWriter writer = new HttpWriteResponse();
				writer.write(out, response);
			} catch (IOException io) {
				LOG.error("[{}] Unexpected I/O error while processing request", requestId, e);
			}
		} catch (IOException e) {
			LOG.error("[{}] Unhandled exception while processing request", requestId, e);
		} catch (Exception e) {
			LOG.error("[{}] Failed to process the request.", requestId, e);
		} finally {
			long duration = System.currentTimeMillis() - startTime;
			LOG.info("[{}] Request completed in {} ms", requestId, duration);
			closeSocket();
		}
	}

	public void closeSocket() {
		if (socket == null)
			return;
		try {
			if (!socket.isClosed()) {
				socket.close();
				LOG.info("Connection closed - thread: {}", Thread.currentThread().getName());
			}
		} catch (IOException e) {
			LOG.error("Failed to close socket", e);
		}
	}

	private HttpResponse handleResponse(HttpRequest request) throws HttpParsingException {
		LOG.info("Validating the request target: '{}' to prepare the user response", request.getPath());
		if (request.getPath() == null || request.getPath().isBlank()) {
			request.setPath("/");
		}

		if (!request.getPath().startsWith("/")) {
			request.setPath("/" + request.getPath());
		}

		if (request.getPath().contains("..")) {
			LOG.error("Invalid Request path found.");
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
					"Invalid Reqeust path found in the user request");
		}
		String target = request.getPath();
		try {
			LOG.debug("Resolving target='{}' against webRoot='{}'", target, webRoot);

			String relativePath = target.equals("/") ? "" : target.substring(1);
			Path root = webRoot.toAbsolutePath().normalize();
			Path filePath = root.resolve(relativePath).normalize();
			LOG.debug("Resolved file path='{}'", filePath);
			
			if (!filePath.startsWith(root)) {
				LOG.error("Root path: '{}' is not matching with filepath: '{}'", root, filePath);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_403_FORBIDDEN,
						"Forbidden: Invalid reqeust path. ");
			}
			
			HttpRequestHandler handler;
			LOG.debug("Dispatching request method={}", request.getMethod());
			return switch (request.getMethod()) {
			case GET -> {
//				handler = new GetRequestHandler(root, filePath, root.resolve("client/index.html"));
				
				handler = new GetRequestHandler(root, filePath);
				yield handler.handleRequest(request);
			}
			case POST -> {
				handler=new PostRequestHandler(root, filePath);
				yield handler.handleRequest(request);
			}
			case PUT -> {
				handler=new PutRequestHandler(root, filePath);
				yield handler.handleRequest(request);
			}
			case HEAD -> {
				throw new UnsupportedOperationException("HEAD not implemented");
			}
			case PATCH -> {
				throw new UnsupportedOperationException("PATCH not implemented");
			}
			case DELETE -> {
				throw new UnsupportedOperationException("DELETE not implemented");
			}
			default -> throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST);
			};

		} catch (IOException e) {
			LOG.error("I/O failure while processing request: {}",request.getMethod(), e);

			throw new HttpParsingException(HttpStatusCode.SERVER_ERROR_500_INTERNAL_SERVER_ERROR,
					"Failed to serve request", e);
		}
	}

//	private HttpResponse handleResponse(HttpRequest request) throws HttpParsingException {
//	    LOG.info("Validating the request target: '{}' to prepare the user response", request.getPath());
//
//	    if (request.getPath() == null || request.getPath().isBlank()) {
//	        request.setPath("/");
//	    }
//
//	    if (!request.getPath().startsWith("/")) {
//	        request.setPath("/" + request.getPath());
//	    }
//
//	    if (request.getPath().contains("..")) {
//	        throw new HttpParsingException(
//	                HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
//	                "Invalid request path found in the user request"
//	        );
//	    }
//
//	    String target = request.getPath();
//	    Path root = webRoot.toAbsolutePath().normalize();
//	    Path appRoot = root.resolve("client").normalize();   // <-- your React build root
//	    Path filePath = null;
//
//	    try {
//	        LOG.info("Request Target : {}", target);
//
//	        if (target.equals("/client") || target.equals("/client/")) {
//	            filePath = appRoot.resolve("index.html").normalize();
//	        } else if (target.startsWith("/client/")) {
//	            // /client/assets/... -> tmp/client/assets/...
//	            String relative = target.substring("/client/".length());
//	            filePath = appRoot.resolve(relative).normalize();
//	        } else if (target.startsWith("/assets/")) {
//	            // /assets/... -> tmp/client/assets/...
//	            String relative = target.substring(1);
//	            filePath = appRoot.resolve(relative).normalize();
//	        }
//
//	        if (filePath != null && !filePath.startsWith(appRoot)) {
//	            throw new HttpParsingException(
//	                    HttpStatusCode.CLIENT_ERROR_403_FORBIDDEN,
//	                    "Forbidden: Invalid request path"
//	            );
//	        }
//
//	        HttpRequestHandler handler;
//	        return switch (request.getMethod()) {
//	            case GET -> {
//	                handler = new GetRequestHandler(appRoot, filePath, appRoot.resolve("index.html"));
//	                yield handler.handleRequest(request);
//	            }
//	            case POST -> throw new UnsupportedOperationException("POST not implemented");
//	            case PUT -> throw new UnsupportedOperationException("PUT not implemented");
//	            case HEAD -> throw new UnsupportedOperationException("HEAD not implemented");
//	            case PATCH -> throw new UnsupportedOperationException("PATCH not implemented");
//	            case DELETE -> throw new UnsupportedOperationException("DELETE not implemented");
//	            default -> throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST);
//	        };
//
//	    } catch (IOException e) {
//	        throw new HttpParsingException(
//	                HttpStatusCode.SERVER_ERROR_500_INTERNAL_SERVER_ERROR,
//	                "Failed to serve request",
//	                e
//	        );
//	    }
//	}

//	private HttpResponse errorResponse(HttpParsingException e) {
//
//		LOG.error("Request parsing error: {} (status={})", e.getMessage(), e.getStatus());
//		
//		HttpResponse response = new HttpResponse();
//		response.setStatus(e.getStatus().getStatusCode());
//		response.setReasonPhrase(e.getStatus().getStatusMessage());
//		response.setHeaders("Content-Type", "text/plain; charset=utf-8");
//		response.setHeaders("Connection", "close");
//		response.setHeaders("Server", "SimpleJavaServer/1.0");
//		response.setHeaders("Date", BasicConfig.getZonalDate());
//		response.setHeaders("Cache-Control", "no-cache");
//		byte[] body = ("Error: " + (e.getMessage()!=null? e.getMessage(): e.getStatus().getStatusMessage())).getBytes(StandardCharsets.UTF_8);
//		response.setBody(body);
//		response.setHeaders("Content-Length", String.valueOf(body.length));
//
//		return response;
//	}

}
