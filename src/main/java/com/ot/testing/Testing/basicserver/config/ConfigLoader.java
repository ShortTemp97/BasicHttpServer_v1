package com.ot.testing.Testing.basicserver.config;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.utils.Json;

public class ConfigLoader {
	private static final Logger LOG = LoggerFactory.getLogger(ConfigLoader.class);

	public static Configuration load(Path configPath) throws FileNotFoundException, IOException {

		LOG.info("Loading configuration file: {}", configPath);
		try (BufferedReader reader = new BufferedReader(new FileReader(configPath.toFile()))) {
			LOG.debug("Reading config.json file. ");
			int b;
			StringBuilder buffer = new StringBuilder();
			while ((b = reader.read()) != -1) {
				buffer.append((char) b);
			}
			LOG.debug("Configurations: {}",buffer.toString());
			return Json.fromJson(Json.parse(buffer.toString()), Configuration.class);
		}
	}
}
