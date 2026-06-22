package com.ot.testing.Testing.utils;

import java.io.File;
import java.net.URISyntaxException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogInitializer {
	private static final Logger LOG=LoggerFactory.getLogger(LogInitializer.class);
	public static void init() {
		try {
			File jarFile=new File(
					LogInitializer.class
					.getProtectionDomain()
					.getCodeSource()
					.getLocation()
					.toURI()
					);
			File jarDir = jarFile.getParentFile();
			String logPath = jarDir.getAbsolutePath() + File.separator + "logs";
			System.setProperty("LOG_PATH", logPath);
			
			LOG.info("Log path set to: {}", logPath);
		} catch (URISyntaxException e) {
			// TODO Auto-generated catch block
			LOG.error(e.getMessage());
			e.printStackTrace();
		}
	}
}
