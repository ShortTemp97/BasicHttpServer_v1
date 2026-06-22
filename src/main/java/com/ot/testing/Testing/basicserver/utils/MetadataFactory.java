package com.ot.testing.Testing.basicserver.utils;

import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.pojo.FileMetadata;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;

public class MetadataFactory {
	private static final Logger LOG = LoggerFactory.getLogger(MetadataFactory.class);

	public FileMetadata fileMetadata(HttpRequest request, String hash, long bodyLength)
			throws NoSuchAlgorithmException, SQLException {
		LOG.debug("Generating metadata for upload path={}", request.getPath());
		String uuid = UUID.randomUUID().toString();
		FileMetadata metadata = new FileMetadata(-1, uuid, "upload-" + uuid, request.getPath(),
				request.getHeaders().getOrDefault("content-type", "application/octet-stream"), hash, bodyLength, null,
				null);

		LOG.debug("Metadata generated uuid={}.", metadata.docUUID());
		return metadata;
	}

	public FileMetadata updateFileMetadata(HttpRequest request, String location, FileMetadata metadata, String hash, long bodyLength) {
		// Not gonna update the docId, name, docUUID and created date.
		return new FileMetadata(metadata.docId(), metadata.docUUID(), metadata.name(), location,
				request.getHeaders().getOrDefault("content-type", "application/octet-stream"), hash, bodyLength, null,
				null);
	}
}
