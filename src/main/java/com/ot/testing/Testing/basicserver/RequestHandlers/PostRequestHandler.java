package com.ot.testing.Testing.basicserver.RequestHandlers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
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
import com.ot.testing.Testing.basicserver.utils.FilesHash;
import com.ot.testing.Testing.basicserver.utils.MetadataFactory;
import com.ot.testing.Testing.basicserver.utils.MetadataService;
import com.ot.testing.Testing.basicserver.utils.QueryParamsValidator;
import com.ot.testing.Testing.basicserver.utils.Validator;

public class PostRequestHandler implements HttpRequestHandler {
	private static final Logger LOG = LoggerFactory.getLogger(PostRequestHandler.class);
	
	private final MetadataFactory metadataFactory;
	private final FileStorage storage;
	private final MetadataService metadataService;

	private Path rootPath;
	private Path filePath;

	public PostRequestHandler(Path rootPath, Path filePath) {
		this.rootPath = rootPath;
		this.filePath = filePath;
		this.storage = new FileStorage();
		this.metadataService = new MetadataService();
		this.metadataFactory = new MetadataFactory();
	}

	@Override
	public HttpResponse handleRequest(HttpRequest request) throws HttpParsingException, IOException {

		LOG.info("Received POST request path={} contentLength={}", request.getPath(),
				request.getHeaders().get("content-length"));

		Validator.validatePostRequest(request, filePath);
		long start = System.currentTimeMillis();
		StringBuilder responseStr = new StringBuilder();
		byte[] bodyBytes = request.getBody();

		FileMetadata metadata = null;
		try {
			String hash = FilesHash.hash(bodyBytes);
			String duplicateEntries = QueryParamsValidator.validateDuplicates(metadataService, request, hash);
			
			if (duplicateEntries == null || duplicateEntries.isBlank()) {
				LOG.info("No duplicate entries found.");
				metadata = metadataFactory.fileMetadata(request, hash, bodyBytes.length);
			} else {
				responseStr.append("Duplicate entries found.\n" + duplicateEntries);
				LOG.warn("DUPLICATES DETECTED. Returning 409 response.");
				return PrepareResponse.prepareResponse(HttpStatusCode.CLIENT_ERROR_409_CONFLICT, "application/json",
						responseStr.toString().getBytes(StandardCharsets.UTF_8), null, null);
			}
		} catch (NoSuchAlgorithmException e) {
			LOG.error("Failed to perform hashing. Invalid file.");
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_409_CONFLICT, "Invalid File uploaded. ");
		} catch (SQLException e) {
			LOG.error("Failed to perform the DB Action", e);
		}

		Path fileStoredLocation = storage.store(filePath, metadata.name(), bodyBytes);

		LOG.info("File stored fileName={} location={} size={}", metadata.name(), request.getPath(), bodyBytes.length);

		long uploadDocId = -1;
		try {
			LOG.debug("Persisting metadata uuid={}", metadata.docUUID());
			uploadDocId = metadataService.save(metadata);
			LOG.info("Metadata persisted docId={} uuid={}", uploadDocId, metadata.docUUID());
			responseStr.append("Document created successfully. To Access the following document use: "
					+ (request.getPath() + "/" + uploadDocId).replace("//", "/").replace("\\", "/"));
			
		} catch (SQLException e) {
			LOG.error("Failed to upload the document metadata in DB. ", e);
			LOG.warn("Database persistence failed, rolling back file storage path={}", fileStoredLocation);
			try {
				storage.delete(fileStoredLocation);
				LOG.info("Rollback successful deletedFile={}", fileStoredLocation);
			} catch (IOException cleanupEx) {
				LOG.error("Rollback failed file={}", fileStoredLocation, cleanupEx);
			}
			throw new HttpParsingException(HttpStatusCode.SERVER_ERROR_500_INTERNAL_SERVER_ERROR,
					"Failed to upload documents");
		}

		LOG.info("Upload completed docId={} bytes={} location={} durationMs={}", uploadDocId, bodyBytes.length,
				fileStoredLocation, System.currentTimeMillis() - start);

		return PrepareResponse.prepareResponse(HttpStatusCode.SUCCESS_201_CREATED, "text/plain; charset=utf-8",
				responseStr.toString().getBytes(StandardCharsets.UTF_8), null, null);
	}

}
