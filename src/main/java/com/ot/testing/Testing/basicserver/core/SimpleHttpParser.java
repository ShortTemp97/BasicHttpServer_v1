package com.ot.testing.Testing.basicserver.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.SocketTimeoutException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.pojo.HttpMethod;
import com.ot.testing.Testing.basicserver.pojo.HttpParsingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;
import com.ot.testing.Testing.basicserver.pojo.HttpStatusCode;

public class SimpleHttpParser {
	private static final Logger LOG = LoggerFactory.getLogger(SimpleHttpParser.class);

	public static HttpRequest parse(InputStream in) throws HttpParsingException {
		HttpRequest request = new HttpRequest();
		try {
			LOG.debug("Starting HTTP request parsing");
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			//This will read one line as "HTTPVerb RequestPathWithQueryParams HTTPVersion"
			String requestLine = reader.readLine();
			if (requestLine == null || requestLine.isBlank()) {
				LOG.warn("Received empty HTTP request");
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST, "Request line is empty");
			}

			LOG.info("Incoming request line: '{}'", requestLine);
			String[] parts = requestLine.split("\\s+");
			LOG.debug("Validating the length of request line. Length: {}", parts.length);
			if (parts.length != 3) {
				LOG.warn("Malformed request line received: '{}'", requestLine);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
						"Invalid request line format");
			}
			//Separating the HTTP path with queryParams if any available. 
			String rawPath = parts[1].trim();
			String requestTarget = null;
			String queryParam = null;
			
			int queryParamIndex = parts[1].indexOf('?');
			//if queryParamIndex=0, then only we have '?' present and if more than one, then we have additional params.
			if (queryParamIndex >= 0) {
				requestTarget = rawPath.substring(0, queryParamIndex);
				queryParam = rawPath.substring(queryParamIndex);
				LOG.info("Pasing Query Parameters from Request Target: {}", queryParam);
				
				//Mapping the QueryParams with the HttpRequest in the form of Key, Value pairs.
				Map<String, String> queryParamsList = parseQueryParam(queryParam);
				queryParamsList.forEach((key, value)->{
					LOG.debug("Attaching the Query Parameters Key: '{}' and Value: '{}' to request", key, value);
					request.setQueryParams(key, value);
				});
			} else {
				LOG.info("No Query Parameters exists in with Request Target. ");
				requestTarget=rawPath;
			}
			
			String methodToken = parts[0].trim().toUpperCase();
			String path = requestTarget;
			String version = parts[2].trim();
			LOG.debug("Parsed request -> method={}, path={}, version={}", methodToken, path, version);
			boolean isSupportedHttpMethod = HttpMethod.LOOKUP.containsKey(methodToken);
			
			//Validating HTTP Method (HTTP Verb).
			LOG.debug("Validating request method: {}", methodToken);
			if (methodToken == null || !isSupportedHttpMethod) {
				LOG.error("Unsupported request method received: {}", methodToken);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_405_METHOD_NOT_ALLOWED,
						"'" + methodToken + "' is not supported by Server. ");
			}
			
			//Validating the HTTP Version
			LOG.debug("Validating HTTP Version: {}", version);
			if (!version.toUpperCase().startsWith("HTTP/")) {
				LOG.warn("Unsupported HTTP version received: {}", version);
				throw new HttpParsingException(HttpStatusCode.SERVER_ERROR_505_HTTP_VERSION_NOT_SUPPORTED,
						"Unsupported HTTP version");
			}
			
			//Validating RequestPath
			if (!path.startsWith("/")) {
				LOG.warn("Invalid request path received: {}", path);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST, "Invalid request path");
			}

			LOG.info("HTTP request validated successfully ['{}', '{}']", methodToken, path);

			request.setMethod(HttpMethod.LOOKUP.get(methodToken));
			request.setPath(path);
			request.setVersion(version);
			
			//Reading out remaining header for its keys and values separated by index of ':'. 
			String line;
			while ((line = reader.readLine()) != null && !line.isBlank()) {

				int separator = line.indexOf(':');
				if (separator <= 0) {
					LOG.debug("Skipping malformed header line: {}", line);
					continue;
				}
				String name = line.substring(0, separator).toLowerCase();
				String value = line.substring(separator + 1);

				if (name.toLowerCase().equals("cookie") || name.toLowerCase().equals("authorization")
						|| name.toLowerCase().equals("set-cookie")) {
					LOG.debug("Parsed request header -> {}: [PROTECTED]", name);
				} else {
					LOG.debug("Parsed request header -> {}: {}", name, value);
				}

				request.setHeaders(name, value);
			}

			LOG.debug("Parsed {} HTTP headers", request.getHeaders().size());
			
			//Reading Content-Length
			String contentLengthStr = request.getHeaders().get("content-length");
			LOG.debug("Content-Length header detected: {}", contentLengthStr);
			if (contentLengthStr != null) {
				int contentLength = 0;
				try {
					contentLength = Integer.parseInt(contentLengthStr.trim());
				} catch (NumberFormatException e) {
					LOG.warn("Invalid Content-Length value received: {}", contentLengthStr);

					throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
							"Invalid Content-Length header", e);
				}
				
				//If this is POST/PATCH/PUT request, then reading body after header.
				boolean supportsRequestBody = request.getMethod() == HttpMethod.POST
						|| request.getMethod() == HttpMethod.PUT || request.getMethod() == HttpMethod.PATCH;
				if (supportsRequestBody) {

					char[] buffer = new char[contentLength];
					int totalRead = 0;

					while (totalRead < contentLength) {
						LOG.debug("Reading request body ({} bytes)", contentLength);

						int read = reader.read(buffer, totalRead, contentLength);
						if (read == -1) {
							LOG.warn("Unexpected end of stream while reading request body. Expected={}, Received={}",
									contentLength, totalRead);
							throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
									"Incomplete request body");
						}

						totalRead += read;
						LOG.debug("Read {} bytes from request body (total={}/{})", read, totalRead, contentLength);
					}

					request.setBody(new String(buffer).getBytes());
				}
			}

		} catch (SocketTimeoutException e) {
			LOG.warn("Client read timeout reached");
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_408_REQUEST_TIMEOUT,
					"Client did not send request in time", e);
		} catch (IOException e) {
			LOG.error("Internal Server Error.", e);
			throw new HttpParsingException(HttpStatusCode.SERVER_ERROR_500_INTERNAL_SERVER_ERROR,
					"Failed to parse request");
		}

		return request;
	}
	
	public static Map<String, String> parseQueryParam(String queryParamString){
		Map<String, String> queryParams=new HashMap<String, String>();
		
		queryParamString = queryParamString.replace("&amp;", "&");
		queryParamString = queryParamString.replace("&lt;", "<");
		queryParamString = queryParamString.replace("&gt;", ">");
		queryParamString = queryParamString.replace("&quot;", "\"");
		queryParamString = queryParamString.replace("&#39;", "'");
		
		String queryString=queryParamString.substring(1);
		String []params=queryString.split("&");
		for(String param:params) {
			String keyValuePair[]=param.split("=");
			if(keyValuePair.length==2) {
				String key=URLDecoder.decode(keyValuePair[0], StandardCharsets.UTF_8);
				String value=URLDecoder.decode(keyValuePair[1], StandardCharsets.UTF_8);
				queryParams.put(key, value);
			}else {
				LOG.info("Inproper key/value: '{}' passed in the url with parameter length: {}", keyValuePair[0], keyValuePair.length);
			}
		}
		
		return queryParams;
	}
}
