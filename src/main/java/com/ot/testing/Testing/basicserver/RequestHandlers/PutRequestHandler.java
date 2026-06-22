package com.ot.testing.Testing.basicserver.RequestHandlers;

import java.io.FileNotFoundException;
import java.io.IOException;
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
import com.ot.testing.Testing.basicserver.utils.FileStorage;
import com.ot.testing.Testing.basicserver.utils.FilesHash;
import com.ot.testing.Testing.basicserver.utils.MetadataFactory;
import com.ot.testing.Testing.basicserver.utils.MetadataService;
import com.ot.testing.Testing.basicserver.utils.Validator;

public class PutRequestHandler implements HttpRequestHandler {
	private static final Logger LOG = LoggerFactory.getLogger(PutRequestHandler.class);

	private final Path webRoot;
	private final Path filePath;
	private final MetadataFactory metadataFactory;
	private final MetadataService metadataService;
	private final FileStorage storage;

	public PutRequestHandler(Path webRoot, Path filePath) {
		this.webRoot = webRoot;
		this.filePath = filePath;
		metadataFactory = new MetadataFactory();
		metadataService = new MetadataService();
		storage = new FileStorage();
	}

	@Override
	public HttpResponse handleRequest(HttpRequest request) throws HttpParsingException, IOException {

		Validator.validatePostRequest(request, filePath);
		long start = System.currentTimeMillis();
		byte[] bodyBytes = request.getBody();
		StringBuilder responseBuilder = new StringBuilder();

		String dataHash = null;
		try {
			dataHash = FilesHash.hash(bodyBytes);
		} catch (NoSuchAlgorithmException e) {
			LOG.error("Failed to perform hashing for request body. ", e);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST, "Failed to parse request body");
		}
		String filenameOrId = filePath.getFileName().toString();
		String location = Path.of(request.getPath()).getParent().toString();

		FileMetadata oldMetadata = null;
		try {
			oldMetadata = metadataService.findById(filenameOrId);
			if (oldMetadata == null) {
				LOG.warn("No metadata found for id: {}", filenameOrId);

				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND,
						"Resource not found: " + filenameOrId);
			}
			LOG.info("Filename/Id: {}, request location: {}, DB path: {}", filenameOrId, location, oldMetadata.location());
		} catch (SQLException e) {
			LOG.error("Failed to fetch metadata for Id: {}.", filenameOrId, e);
			throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND,
					"Unable to find the data for Id: " + filenameOrId);
		}
		if (oldMetadata != null) {
			if (dataHash != null && oldMetadata.hash().equals(dataHash)) {
				LOG.info("No content changes detected for id: {}", filenameOrId);
				throw new HttpParsingException(HttpStatusCode.SUCCESS_204_NO_CONTENT, "No changes detected.");
			}
			FileMetadata updatedMetadata = null;
			
			if (Path.of(location).equals(Path.of(oldMetadata.location())))
				updatedMetadata = metadataFactory.updateFileMetadata(request, location, oldMetadata, dataHash,
						bodyBytes.length);
			else {
//				QueryParamsValidator.moveDocument(webRoot, oldMetadata.location(), location, oldMetadata.name());
//				updatedMetadata = metadataFactory.updateFileMetadata(request,Path.of(request.getPath()).getParent().toString(), oldMetadata, dataHash,
//						bodyBytes.length);
				LOG.error("Invalid request path: {}", request.getPath());
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_400_BAD_REQUEST,
						"PUT cannot change resource location.");
			}

			LOG.debug("Old Metadata: {}", oldMetadata);
			LOG.debug("Updated Metadata: {}", updatedMetadata);

			try {
				long rowId = metadataService.findAndUpdateMetadataById(filenameOrId, updatedMetadata);
				LOG.debug("Affected row ID: {}", rowId);
				if (rowId > 0) {
					LOG.info("Updating file with new data: {}", oldMetadata.name());
					Path updatedFileWithPath = storage.updateFile(webRoot, location, oldMetadata.name(), bodyBytes);
					LOG.info("Data updated for file: {}, with reference Id: {}", updatedFileWithPath, filenameOrId);
					responseBuilder.append("Successfully updated the data for Id: " + filenameOrId + ".");
				}
			} catch (SQLException e) {
				LOG.error("Failed update the metadata for Id: {}. ", filenameOrId, e);
				throw new HttpParsingException(HttpStatusCode.SERVER_ERROR_500_INTERNAL_SERVER_ERROR,
						"Failed to update the metadata for Id: " + filenameOrId + ".\nTry again later.");
			} catch (FileNotFoundException e) {
				LOG.error("No such file: '{}' exists at: {}, absolute path: {}", oldMetadata.name(), location,
						filePath);
				throw new HttpParsingException(HttpStatusCode.CLIENT_ERROR_404_NOT_FOUND,
						"Unable to find the data for Id: " + filenameOrId + ".\nInitiate a POST request to add data. ");
			}
		}
		LOG.info("End of PUT Request");

		return null;
	}

}
