package com.ot.testing.Testing.basicserver.dto;

import java.util.List;

public record FileMetadataResponse (
		String message, 
		int records,
		List<FileMetadataDTO> fileMetadata
		) {}
