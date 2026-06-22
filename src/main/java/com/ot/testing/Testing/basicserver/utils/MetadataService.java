package com.ot.testing.Testing.basicserver.utils;

import java.sql.SQLException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.ot.testing.Testing.basicserver.db.DocsDB;
import com.ot.testing.Testing.basicserver.pojo.FileMetadata;
import com.ot.testing.Testing.basicserver.dto.FileMetadataDTO;
import com.ot.testing.Testing.basicserver.dto.FileMetadataResponse;

public class MetadataService {
	private static final Logger LOG = LoggerFactory.getLogger(MetadataService.class);

	public long save(FileMetadata metadata) throws SQLException {
		LOG.info("Storing metadata persistently in DB. UUID: {}", metadata.docUUID());
		String savedUUID = DocsDB.insertDocMeta(metadata);
		LOG.info("Successfully stored the document with UUID: {}", savedUUID);
		return DocsDB.fetchDocId(metadata.docUUID());
	}

	public String findDuplicates(String hash) throws SQLException, JsonProcessingException {
		FileMetadataResponse response = null;
		LOG.debug("Executing duplicate query hash={}", hash);
		List<FileMetadataDTO> fileMetadata = DocsDB.isDuplicateDoc(hash);
		LOG.debug("Validation of Duplicates completed. Records found={}",
				fileMetadata == null ? 0 : fileMetadata.size());
		if (fileMetadata != null && fileMetadata.size() > 0) {
			LOG.info("Found duplicate entries: {}", fileMetadata.size());
			response = new FileMetadataResponse("Duplicate Entries exists. ", fileMetadata.size(), fileMetadata);
			JsonNode node = Json.toJson(response);
			LOG.debug("Duplicate entries details: {}", Json.stringify(node));
			return Json.stringifyPretty(node);
		}
		LOG.info("No duplicate entries exists in DB.");
		return null;
	}

	public FileMetadata findById(String id) throws SQLException {
		long docId = Long.parseLong(id);
		return findById(docId);
	}
	
	public FileMetadata findById(long id) throws SQLException {
		return DocsDB.fetchRecord(id);
	}

	public long findAndUpdateMetadataById(String id, FileMetadata metadata) throws SQLException {

		int rows = DocsDB.updateFile(metadata.docId(), metadata);
		if (rows > 0) {
			LOG.info("Row is updated. Number of rows effected: {}", rows);
			return DocsDB.fetchDocId(metadata.docUUID());
		}

		LOG.warn("Row with ID: '{}' doesn't exists", id);
		return -1;
	}
}
