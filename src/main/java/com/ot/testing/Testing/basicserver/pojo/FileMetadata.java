package com.ot.testing.Testing.basicserver.pojo;

import java.sql.Timestamp;
import java.util.UUID;

public record FileMetadata (
		long docId,
		String docUUID,
		String name, 
		String location, 
		String contentType,
		String hash,
		long fileSize,
		Timestamp created,
		Timestamp lastUpdated
		) {}
