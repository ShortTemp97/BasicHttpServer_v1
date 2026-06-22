package com.ot.testing.Testing.basicserver.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.ot.testing.Testing.basicserver.utils.Json;

public class ConfigCreator {
	private static final Logger LOG = LoggerFactory.getLogger(ConfigCreator.class);

	public static void create(Path configPath) throws JsonProcessingException, IOException {

		LOG.info("Configuration file not found. Creating configuration file...");
		Path webRoot = configPath.getParent().resolve("tmp");

		Configuration configuration = new Configuration.Builder().webRoot(webRoot).build();
		if (!Files.exists(webRoot)) {
			LOG.info("WebRoot directory doesn't exist. Creating WebRoot Directory with name: {}", webRoot.toString());
			Files.createDirectories(webRoot);
		}

		LOG.debug("Configurations: {}", configuration.toString());
		JsonNode jsonData = Json.toJson(configuration);
		Files.writeString(configPath, Json.stringifyPretty(jsonData), StandardCharsets.UTF_8);

		LOG.info("Default config.json file is now created.");
	}
}
