package com.ot.testing.Testing.basicserver.utils;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;

public class QueryParamsValidator {
	private static final Logger LOG = LoggerFactory.getLogger(QueryParamsValidator.class);

	public static String validateDuplicates(MetadataService metadataService, HttpRequest request, String hash)
			throws SQLException {
		try {
			if (!request.getQueryParams().isEmpty()) {
				Map<String, String> params = request.getQueryParams();
				LOG.info("Validating default Query parameters: {}", request.getQueryParams());
				if (params.containsKey("dup") || params.containsKey("duplicates")) {
					String duplicates = params.get("dup") != null ? params.get("dup") : params.get("duplicates");
					if (!Boolean.parseBoolean(duplicates)) {
						LOG.info("Validating DB for any duplicates in DB");
						try {
							return metadataService.findDuplicates(hash);
						} catch (JsonProcessingException e) {
							LOG.warn("Failed to validate for any duplicate entries", e);
						}
					}
				}
			} else {
				LOG.info("No dup/duplicates found in the request query params: {}", request.getQueryParams());
			}
		} catch (Exception e) {
			LOG.error("Failed to process the Query Parameters", e);
		}
		return null;
	}

//	public static Path moveDocument(Path rootPath, String source, String destination, String filename)
//			throws IOException {
//
////		if (!request.getQueryParams().isEmpty()) {
////			Map<String, String> params = request.getQueryParams();
////			if (params.containsKey("mv") || params.containsKey("move")) {
////				String moveString = params.get("mv") != null ? params.get("mv") : params.get("move");
////				boolean moveDocument = Boolean.parseBoolean(moveString);
////				if (moveDocument) {
//		LOG.info("Moving file: {}, from: {}, to: {}", filename, source, destination);
//
//		Path resolvedSourcePath = resolveSubPathWithRoot(rootPath, source, filename);
//		Path resolvedDestinationPath = resolveSubPathWithRoot(rootPath, destination, filename);
//		LOG.debug("Full Source Path: {}, Full Destination Path: {}", resolvedSourcePath, resolvedDestinationPath);
//		LOG.info("Creating directories for destination: {}", resolvedDestinationPath);
//		Files.createDirectories(resolvedDestinationPath);
//		Files.move(resolvedSourcePath, resolvedDestinationPath, StandardCopyOption.REPLACE_EXISTING);
//		LOG.debug("Document moved to location: {}", resolvedDestinationPath);
//		return Path.of(destination).resolve(filename);
////				}
////			}
////		}
////		return null;
//	}

	public static Path resolveSubPathWithRoot(Path rootPath, String subPath, String filename) {

		return rootPath.resolve(subPath.startsWith("/") || subPath.startsWith("\\") ? subPath.substring(1) : subPath)
				.resolve(filename);
	}
}
