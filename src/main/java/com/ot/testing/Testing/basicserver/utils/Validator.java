package com.ot.testing.Testing.basicserver.utils;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.RequestHandlers.HttpRequestHandler;
import com.ot.testing.Testing.basicserver.pojo.HttpParsingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;
import com.ot.testing.Testing.basicserver.pojo.HttpStatusCode;

public class Validator {
	private static final Logger LOG = LoggerFactory.getLogger(Validator.class);

	public static void validatePostRequest(HttpRequest request, Path filePath) throws HttpParsingException {

		LOG.debug("Validating upload request path={}", request.getPath());
		byte[] bodyBytes = request.getBody();

		if (bodyBytes.length == 0) {
			LOG.error("Empty body found in reqeust. Body Size: {}", bodyBytes.length);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST, "Request body is required");
		}

		String contentLength = request.getHeaders().get("content-length");
		if (contentLength == null) {
			LOG.error("Invalid Content-Length provided. Content-Length: {}", contentLength);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_411_LENGTH_REQUIRED, "Content-Length required");
		}

		if (bodyBytes.length > HttpRequestHandler.MAX_FILE_SIZE) {
			LOG.error("File size: '{}' exceeds the limit. Max file size limit: '{}'", bodyBytes.length,
					HttpRequestHandler.MAX_FILE_SIZE);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_413_PAYLOAD_TOO_LARGE,
					"Request body exceeds max file size. ");
		}

		if (Files.isRegularFile(filePath)) {
			String filename = filePath.getFileName().toString();
			if (!HttpRequestHandler.SUPPORTED_NAME_FORMAT.matcher(filename).matches()) {
				LOG.error("Unsupported file name format. ");
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST, "Invalid filename");
			}

			if (Files.exists(filePath)) {
				LOG.error("Filename: '{}' already exists. Try with different name", filename);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_409_CONFLICT,
						"Filename: '" + filename + "' already exists.");
			}
		}
	}
}
