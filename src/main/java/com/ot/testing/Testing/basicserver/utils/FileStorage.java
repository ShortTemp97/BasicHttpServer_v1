package com.ot.testing.Testing.basicserver.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileStorage {
	private static final Logger LOG = LoggerFactory.getLogger(FileStorage.class);

	public Path store(Path directory, String filename, byte[] content) throws IOException {

		LOG.debug("Creating storage directory={}", directory);
		Files.createDirectories(directory);
		Path target = directory.resolve(filename);
		LOG.info("File persisted fileName={} storagePath={} bytes={}", filename, directory, content.length);
		Files.write(target, content, StandardOpenOption.CREATE_NEW);

		return target;
	}

	public void delete(Path file) throws IOException {
		LOG.debug("Failed to save metadata. Deleting actual file: {}", file);
		Files.deleteIfExists(file);
	}

	public Path fetchFile(Path rootPath, String filePath, String filename) {
		LOG.debug("Resolving filePath: {} with root: {} and Filename: {}", filePath, rootPath, filename);
		String resolvedFilePath = filePath.startsWith("\\") || filePath.startsWith("/") ? filePath.substring(1)
				: filePath;
		Path actualPath = rootPath.resolve(resolvedFilePath).resolve(filename);
		LOG.debug("Actual path: {}", actualPath);
		return actualPath;
	}

	/**
	 * <b>ActualFilePath</b> refers to the DB path for already stored file.<br>
	 * <b>RequestPath</b> refers to the new location where the file needs to be
	 * stored.<br>
	 * <b>Filename</b> refers to the name of the file that needs to be stored. And
	 * this cannot be changed.<br>
	 * <b>Content</b> holds the data that needed to be filled in the file.<br>
	 * 
	 * @param rootPath
	 * @param actualFilePath
	 * @param requestPath
	 * @param filename
	 * @param content
	 * @return
	 * @throws IOException
	 */
	public Path updateFile(Path rootPath, String requestPath, String filename, byte[] content) throws IOException {

//		Path targetFilePath = rootPath.resolve(
//				requestPath.startsWith("/") || requestPath.startsWith("\\") ? requestPath.substring(1) : requestPath)
//				.resolve(filename);
		Path targetFilePath = QueryParamsValidator.resolveSubPathWithRoot(rootPath, requestPath, filename);
		LOG.debug("Request Location: {}", requestPath);
		LOG.debug("Fully resolved path: {}", targetFilePath);

		Files.write(targetFilePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

		return targetFilePath;
	}

}
