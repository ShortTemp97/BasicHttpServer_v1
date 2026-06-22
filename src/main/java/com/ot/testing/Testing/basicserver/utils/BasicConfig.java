package com.ot.testing.Testing.basicserver.utils;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class BasicConfig {
	
	private static final Map<String, String> MIME_TYPES = Map.ofEntries(
	        Map.entry("html", "text/html; charset=utf-8"),
	        Map.entry("htm", "text/html; charset=utf-8"),
	        Map.entry("css", "text/css; charset=utf-8"),
	        Map.entry("js", "application/javascript; charset=utf-8"),
	        Map.entry("json", "application/json; charset=utf-8"),
	        Map.entry("png", "image/png"),
	        Map.entry("jpg", "image/jpeg"),
	        Map.entry("jpeg", "image/jpeg"),
	        Map.entry("gif", "image/gif"),
	        Map.entry("svg", "image/svg+xml"),
	        Map.entry("ico", "image/x-icon"),
	        Map.entry("txt", "text/plain; charset=utf-8"),
	        Map.entry("xml", "application/xml; charset=utf-8"),
	        Map.entry("pdf", "application/pdf"),
	        Map.entry("zip", "application/zip")
	);

	public static Path getJarFileLocation() throws URISyntaxException {

		return Path.of(BasicConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
	}

	public static String getMimeType(Path file) {
		
		String fileName = file.getFileName().toString().toLowerCase();
		int dotIndex=fileName.lastIndexOf('.');
		if(dotIndex==-1) return "application/octet-stream";
		String extension=fileName.substring(dotIndex+1);
		
		return MIME_TYPES.getOrDefault(extension, "application/octet-stream");
	}
	
	public static String getExtension(String contentType) {
		return MIME_TYPES.entrySet().stream()
		.filter(e-> e.getValue().toLowerCase().startsWith(contentType))
		.map(Map.Entry::getKey)
		.findFirst()
		.orElse(null);
		
	}
	
	public static String getZonalDate() {
//		return ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.RFC_1123_DATE_TIME);
//		ZonedDateTime nowInTokyo = ZonedDateTime.now(ZoneId.of("Asia/Tokyo"));
		return ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);
	}
}
