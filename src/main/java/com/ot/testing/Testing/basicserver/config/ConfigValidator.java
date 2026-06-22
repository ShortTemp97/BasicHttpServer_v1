package com.ot.testing.Testing.basicserver.config;

public class ConfigValidator {

	public static void validate(Configuration configurations) {
		if (configurations.getPort() < 0 || configurations.getPort() > 65535) {
			throw new ConfigurationException("Invalid port used. ");
		}

		if (configurations.getThreads() <= 0) {
			throw new ConfigurationException("Threads must be more than 0. ");
		}

		if (configurations.getSocketTimeout() <= 0) {
			throw new ConfigurationException("Socket Timeout must be greater than 0, and 1000ms = 1sec. ");
		}
	}
}
