package com.ot.testing.Testing.pattern.Singleton;

import org.openqa.selenium.WebDriver;

public class GlobalConfig {
	
	private static GlobalConfig config;
	private int height;
	private int width;
	private String path;
	private WebDriver driver;
	
	
	private GlobalConfig() {}
	
	public static GlobalConfig getInstance() {
		if(config==null) {
			config=new GlobalConfig();
		}
		return config;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}
	
}
