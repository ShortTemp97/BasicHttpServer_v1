package com.ot.testing.Testing.basicserver.config;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.utils.BasicConfig;

public class ConfigResolver {
	private static final Logger LOG = LoggerFactory.getLogger(ConfigResolver.class);

	private static final String CONFIG_PROPERTY = "config.file";
	private static final String CONFIG_ENV = "APP_CONFIG";
	private static final String DEFAULT_CONFIG = "config.json";

	public static Path resolve() throws URISyntaxException {
		LOG.info("Validating configuration file. ");

		/**
		 * When using System property ${CONFIG_PROPERTY}.<br>
		 * <i>java <b>-Dconfig.file=config.json</b> -jar demo.jar</i><br>
		 * NOTE: We can add multiple system properties as below:<br>
		 * <b>-Dkey1=value1 -Dkey2=value2 -Dkey3=value3</b>
		 */
		String systemProperty = System.getProperty(CONFIG_PROPERTY);
		if (systemProperty != null && !systemProperty.isBlank()) {
			LOG.info("System Property available. ");
			LOG.debug("Absolute Path for system property: {}", Path.of(systemProperty).toAbsolutePath());
			return Path.of(systemProperty);
		}

		/**
		 * Useful when using with docker/k8s <br>
		 * <b>ENV APP_CONFIG=/config/config.json</b>
		 */
		String envProperty = System.getenv(CONFIG_ENV);
		if (envProperty != null && !envProperty.isBlank()) {
			LOG.info("Environment Property available. ");
			LOG.debug("Absolute Path for environment property: {}", Path.of(envProperty).toAbsolutePath());
			return Path.of(envProperty);
		}
		
		Path defaultProgramLocation=Path.of(DEFAULT_CONFIG).toAbsolutePath();
		if(Files.exists(defaultProgramLocation)) {
			LOG.debug("Checking for config.json at default program location: {}", defaultProgramLocation);
			LOG.warn("If config.json ever deleted from this location will never be created automatically. You need to manually added it.");
			return defaultProgramLocation;
		}

		/**
		 * Checks whether the specified file already exists at the jar file location.
		 */
		Path jarDirectory = BasicConfig.getJarFileLocation().getParent();
		Path externalConfig = jarDirectory.resolve(DEFAULT_CONFIG);

		LOG.debug("Absolute Path for the environment property: {}", externalConfig.toAbsolutePath());

		return externalConfig;

	}
}
