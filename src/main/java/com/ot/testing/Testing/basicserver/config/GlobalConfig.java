package com.ot.testing.Testing.basicserver.config;

public class GlobalConfig {

	private Configuration configuration;
	private String configFile;
	private static GlobalConfig config;

	private GlobalConfig() {
	}

	public static GlobalConfig getInstance() {
		if (config == null) {
			config = new GlobalConfig();
		}
		return config;
	}

	public Configuration getConfiguration() {
		return configuration;
	}

	public void setConfiguration(Configuration configuration) {
		this.configuration = configuration;
	}

	public String getConfigFile() {
		return configFile;
	}

	public void setConfigFile(String configFile) {
		this.configFile = configFile;
	}

}
