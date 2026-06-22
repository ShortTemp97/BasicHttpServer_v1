package com.ot.testing.Testing.basicserver.config;

import java.nio.file.Path;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

//Using of JsonPojoBuilder and @JsonDeserialize(builder = Configuration.Builder.class)
//helps for using builder pattern as normal pojo class and creates a default constructor
//public class_name{}. Can be seen at ConfigResolver.
@JsonDeserialize(builder = Configuration.Builder.class)
public class Configuration {

	private final String host;
	private final int port;
	private final int threads;
	private final Path webRoot;
	private final int socketTimeout;
	private final long maxRequestSize;
//	private final String defaultContentType;

	private Configuration(Builder builder) {
		this.host = builder.host;
		this.port = builder.port;
		this.threads = builder.threads;
		this.webRoot = builder.webRoot;
		this.socketTimeout = builder.socketTimeout;
		this.maxRequestSize = builder.maxRequestSize;
//		this.defaultContentType = ;
	}

	public Path getWebRoot() {
		return webRoot;
	}

	public int getPort() {
		return port;
	}

	public String getHost() {
		return host;
	}

	public int getThreads() {
		return threads;
	}

	public long getMaxRequestSize() {
		return maxRequestSize;
	}

	public int getSocketTimeout() {
		return socketTimeout;
	}

	@Override
	public String toString() {
		return "Configurations: {" + "Host: " + host + ", Port: " + port + ", Threads: " + threads
				+ ", WebRoot Directory: " + webRoot + ", Socket Timeout: " + socketTimeout + ", Max Request Size: "
				+ maxRequestSize + "}";
	}

	@JsonPOJOBuilder(withPrefix = "")
	public static class Builder {

		private String host = "0.0.0.0";
		private int port = 2000;
		private int threads = 8;
		private Path webRoot;
		private int socketTimeout = 30; // 30Sec
		private int maxRequestSize = 1048576; // 1MB

		public Builder host(String host) {
			this.host = host;
			return this;
		}

		public Builder port(int port) {
			this.port = port;
			return this;
		}

		public Builder threads(int threads) {
			this.threads = threads;
			return this;
		}

		public Builder webRoot(Path webRoot) {
			this.webRoot = webRoot;
			return this;
		}

		public Builder socketTimeout(int socketTimeout) {
			this.socketTimeout = socketTimeout;
			return this;
		}

		public Builder maxRequestSize(int maxRequestSize) {
			this.maxRequestSize = maxRequestSize;
			return this;
		}

		public Configuration build() {
			return new Configuration(this);
		}

	}
}
