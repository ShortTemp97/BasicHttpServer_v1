package com.ot.testing.Testing.basicserver.RequestHandlers;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.pojo.FileMetadata;
import com.ot.testing.Testing.basicserver.pojo.HttpParsingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;
import com.ot.testing.Testing.basicserver.pojo.HttpResponse;
import com.ot.testing.Testing.basicserver.pojo.HttpStatusCode;
import com.ot.testing.Testing.basicserver.pojo.PrepareResponse;
import com.ot.testing.Testing.basicserver.utils.FileStorage;
import com.ot.testing.Testing.basicserver.utils.MetadataService;

public class GetRequestHandler implements HttpRequestHandler {
	private static final Logger LOG = LoggerFactory.getLogger(GetRequestHandler.class);

	private final Path rootPath;
	private final Path requestPath;
	private final Path spaFallback;
	private final MetadataService metadataService;
	private final FileStorage storage;

	public GetRequestHandler(Path rootPath, Path requestPath) {
		this(rootPath, requestPath, null); // normal mode, no fallback
	}

	public GetRequestHandler(Path rootPath, Path requestPath, Path spaFallback) {
		this.rootPath = rootPath;
		this.requestPath = requestPath;
		this.spaFallback = spaFallback;
		this.metadataService=new MetadataService();
		this.storage=new FileStorage();
	}

	@Override
	public HttpResponse handleRequest(HttpRequest request) throws HttpParsingException, IOException {
		
		Path actualFile = null;

		if (Files.isDirectory(requestPath)) {
			if (!request.getPath().endsWith("/")) {
				return redirect(request.getPath() + "/");
			}
			LOG.info("Request Path: '{}' is directory", requestPath);
			actualFile = requestPath.resolve("index.html");
		}

		// 2. Try exact file
		else if (Files.isRegularFile(requestPath)) {
			LOG.info("Request Path includes the file: '{}'", requestPath);
			actualFile = requestPath;
		}

		String filename = Path.of(request.getPath()).getFileName().toString();
		String filePath = Path.of(request.getPath()).getParent().toString();
		// Check in DB.
		try {
			LOG.info("Request file name/Id: {}, request filePath: {}", filename, filePath);
			
			FileMetadata metadata = metadataService.findById(filename);
			if (metadata != null) {
				
				if(!Path.of(metadata.location()).equals(Path.of(filePath))){
					LOG.debug("Request Path: {}, Actual Path in DB: {}", Path.of(filePath), Path.of(metadata.location()));
					LOG.error("Invalid request path. No such file exists at: {}, with ID: {}", filePath, filename);
					throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND, "No such file exists at path: "+ request.getPath());
				}
				
				Path actualFilePath = storage.fetchFile(rootPath, filePath, metadata.name());
				return PrepareResponse.prepareResponse(HttpStatusCode.SUCCESS_200_OK, metadata.contentType(),
						Files.readAllBytes(actualFilePath), null, metadata);
			}
		} catch (NumberFormatException e) {
			LOG.warn("Filename is not the document ID that is searchable in DB: ", filename);
		} catch (SQLException e) {
			LOG.error("Failed to fetch the record metadata from DB", e);
		} catch (FileNotFoundException e) {
			LOG.error("File not found with Name/ID: {} on Path: {}", filename, filePath);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND,
					"No such file exists at location: " + filePath);
		}

		LOG.info("Resolved path: {}", actualFile);
		// 3. SPA fallback: if no file found and spaFallback is set
		if (actualFile == null || !Files.exists(actualFile)) {
			if (spaFallback != null && Files.exists(spaFallback)) {
				LOG.info("No file found for '{}', falling back to SPA entry: '{}'", requestPath, spaFallback);
				actualFile = spaFallback;
			} else {
				LOG.warn("File not found: {} (SPA fallback: {})", requestPath, spaFallback);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND,
						"Request path not found: " + request.getPath());
			}
		}

		// Security: make sure the resolved file is still inside rootPath
		if (!actualFile.normalize().startsWith(rootPath.normalize())) {
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_403_FORBIDDEN, "Access denied");
		}

		LOG.debug("Serving file: {}", actualFile.toAbsolutePath());

		return PrepareResponse.prepareResponse(HttpStatusCode.SUCCESS_200_OK, Files.probeContentType(actualFile),
				Files.readAllBytes(actualFile), actualFile, null);
	}

	public static HttpResponse redirect(String location) {
		HttpResponse response = new HttpResponse();
		LOG.info("Preparing for Redirection: {}", location);
		response.setStatus(301);
		response.setReasonPhrase("Redirect Permanently");
		response.setHeaders("Location", location);
		response.setHeaders("Content-Length", "0");

		return response;
	}

}
