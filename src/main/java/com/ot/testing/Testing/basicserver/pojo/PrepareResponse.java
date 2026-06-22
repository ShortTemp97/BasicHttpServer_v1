package com.ot.testing.Testing.basicserver.pojo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.utils.BasicConfig;
import com.ot.testing.Testing.basicserver.utils.FilesHash;

public class PrepareResponse {
	private static final Logger LOG=LoggerFactory.getLogger(PrepareResponse.class);
	
	public static HttpResponse prepareResponse(HttpStatusCode status, String contentType, byte[] responseBody,
			Path staticFile, FileMetadata metadata) throws IOException {
		HttpResponse response = new HttpResponse();
		byte[] body = responseBody;

		response.setStatus(status.getStatusCode());
		response.setReasonPhrase(status.getStatusMessage());

		response.setHeaders("Date", BasicConfig.getZonalDate());
		response.setHeaders("Server", "SimpleJavaServer/1.0");
		response.setHeaders("Accept-Ranges", "bytes");

		if (metadata != null && staticFile == null) {
			response.setHeaders("Content-Type", metadata.contentType());
			response.setHeaders("Content-Length", String.valueOf(metadata.fileSize()));
			response.setHeaders("ETag", metadata.hash());
			if (metadata.lastUpdated() != null)
				response.setHeaders("Last-Modified", String.valueOf(metadata.lastUpdated().toLocalDateTime()));
			response.setHeaders("Cache-Control", "no-cache");
			response.setHeaders("Location", metadata.location());
			// for force downlaod,
			// Content-Disposition: attachment; filename="report.pdf"
			response.setHeaders("Content-Disposition", "inline");
//			response.setHeaders("Keep-Alive", "timeout=5, max=100");
		} else if (staticFile != null) {
			String etag = null;
			try {
				etag = FilesHash.hash(Files.readAllBytes(staticFile));
			} catch (NoSuchAlgorithmException | IOException e) {
				LOG.error("Failed to prepare the Response. ", e);
			}
			if (etag != null)
				response.setHeaders("ETag", etag);
			response.setHeaders("Content-Type", BasicConfig.getMimeType(staticFile));
			response.setHeaders("Last-Modified", Files.getLastModifiedTime(staticFile).toInstant().toString());
			body = Files.readAllBytes(staticFile);
			response.setHeaders("Content-Length", String.valueOf(body.length));
			response.setHeaders("Cache-Control", "public,max-age=86400");

		} else {
			response.setHeaders("Content-Type", contentType);
			response.setHeaders("Content-Length", String.valueOf(body.length));
		}
		response.setHeaders("Connection", "close");
		response.setBody(body);

		return response;
	}
}
