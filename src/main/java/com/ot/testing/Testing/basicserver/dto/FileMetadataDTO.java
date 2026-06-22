package com.ot.testing.Testing.basicserver.dto;

import java.sql.Timestamp;

public record FileMetadataDTO(
		long docId,
		String name, 
		String location, 
		String contentType,
		long fileSize,
		Timestamp created
		) {}
