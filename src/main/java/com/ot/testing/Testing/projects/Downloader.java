package com.ot.testing.Testing.projects;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.channels.Channel;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Downloader {
	private static final Logger LOG = LoggerFactory.getLogger(Downloader.class);

//		https://nbg1-speed.hetzner.com
//		https://fsn1-speed.hetzner.com
//		https://hel1-speed.hetzner.com
//		https://ash-speed.hetzner.com
//		https://hil-speed.hetzner.com
//		https://sin-speed.hetzner.com
	public void downloader() {
//		String url="https://nbg1-speed.hetzner.com/100MB.bin";
		String url = "https://www.examplefile.com/file-download/27";
//		String url = "https://youtu.be/bV85_gIrHTc?si=2NfmaW64Qceu7J4D";
		String fileName = "downloaded_file.pdf";

		try {
//				HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build();
//				HttpRequest headRequest = HttpRequest.newBuilder()
//				        .uri(URI.create(url))
//				        .method("HEAD", HttpRequest.BodyPublishers.noBody())
//				        .build();
//
//				HttpResponse<Void> headResponse = client.send(
//				        headRequest,
//				        HttpResponse.BodyHandlers.discarding()
//				);
//
//				String disposition = headResponse.headers()
//				        .firstValue("Content-Disposition")
//				        .orElse("");
//
//				String fileName = "default_file";
//
//				if (disposition.contains("filename=")) {
//				    fileName = disposition.replaceAll(".*filename=\"?([^\"]+)\"?.*", "$1");
//				}
//
//				System.out.println("Resolved filename: " + fileName);
//			downloadFile(url, fileName);

//			downloadPRADoc();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	void downloadFile(String url, String fileName) throws IOException, InterruptedException, URISyntaxException {

		HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build();

		String tempFileName = fileName + ".part";
		File tempFile = new File(tempFileName);
		long existingBytes = tempFile.exists() ? tempFile.length() : 0;

//		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
//				.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
//				.header("Accept",
//						"application/pdf, application/octet-stream, application/json, text/html,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/zip")
//				.header("Referer", "https://www.examplefile.com/").GET()
//				.build();

		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder().uri(URI.create(url))
				.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
				.header("Accept",
						"application/pdf, application/octet-stream, application/json, text/html,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/zip")
				.header("Referer", "https://www.examplefile.com/").GET();

		if (existingBytes > 0) {
			requestBuilder.header("Range", "bytes=" + existingBytes + "-");
			System.out.println("Resuming the download from " + existingBytes + " bytes.");
		}

		HttpResponse<InputStream> response = client.send(requestBuilder.build(),
				HttpResponse.BodyHandlers.ofInputStream());
		// Content-Disposition: attachment; filename=1mb.pdf

		int status = response.statusCode();

		String disposition = response.headers().firstValue("Content-Disposition").orElse("");

		if (disposition.contains("filename=")) {
			tempFileName = disposition.replaceAll(".*filename=\"?([^\"]+)\"?.*", "$1");
			System.out.println("New File name: " + tempFileName + " .File object name: " + tempFile.getName());
		}

		System.out.println("Filename: " + fileName);
		System.out.println("Temp filename: " + tempFileName);
		System.out.println("Status: " + response.statusCode());
		System.out.println("Content-Type: " + response.headers().firstValue("Content-Type"));
		System.out.println("Content-Length: " + response.headers().firstValue("Content-Length"));
		System.out.println("Response Code: " + response.statusCode());
		System.out.println("Accept-Ranges: " + response.headers().firstValue("Accept-Ranges"));

		if (existingBytes > 0 && status != 206) {
			System.out.println("Status is not 206. Restarting the download.");
			existingBytes = 0;
			tempFile.delete();

			HttpRequest freshRequest = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

			response = client.send(freshRequest, HttpResponse.BodyHandlers.ofInputStream());
		}

		long downloaded = existingBytes;
		long startTime = System.nanoTime();
		Optional<String> contentLengthHeader = response.headers().firstValue("Content-Length");
		long totalSize = contentLengthHeader.map(Long::parseLong).orElse(1L);
		System.out.println("Total Size: " + totalSize);
		try (InputStream is = response.body(); FileOutputStream fout = new FileOutputStream(tempFileName, true)) {
			byte[] buffer = new byte[8192];
			int read;
			int chunks = 0;

			while ((read = is.read(buffer)) != -1) {
				fout.write(buffer, 0, read);
				downloaded += read;
				chunks++;

				long elapsedTimeNs = System.nanoTime() - startTime;
				double elapsedSeconds = elapsedTimeNs / 1_000_000_000.0;

				double speed = downloaded / 1024.0 / elapsedSeconds; // KB/s

				if (totalSize > 0) {
					double percent = (downloaded * 100.0) / totalSize;
					System.out.printf("\rProgress: %.2f%% | Speed: %.2f KB/s | Downloaded: %d/%d bytes", percent, speed,
							downloaded, totalSize);
				} else {
					System.out.printf("\rDownloaded: %d bytes | Speed: %.2f KB/s", downloaded, speed);
				}

//				System.out.print("\rDownloaded: " + downloaded + " bytes");
			}
			System.out.println("\rDownload completed. Chunks: " + chunks);
		}

//		ReadableByteChannel rbc= Channels.newChannel(new URI(url).toURL().openStream());
//		out.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);

		System.out.println("----->" + tempFileName + " ------>" + tempFile.getName());
		Files.move(new File(tempFileName).toPath(), new File(fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
		System.out.println(fileName);
//		out.close();
	}

	void downloadPRADoc() throws IOException, URISyntaxException, InterruptedException {
		String docUrl = "https://confluence.opentext.com/download/attachments/634496260/Production%20Readiness%20Assessment%20-%20Word%20template.docx";
//				+ "?version=27&modificationDate=1776318004823&api=v2";
		String fileName = "xECM Production Readiness Environment Validation.docx";

		Path path = Path.of(System.getProperty("user.home"), "Documents", "abc");
		Files.createDirectories(path);
		Path filePath = path.resolve(fileName);

		System.out.println(path.toString());

		HttpClient client = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).build();

		int chunkSize = 65536;
		long start = 0;
		boolean done = false;
		try (OutputStream out = new FileOutputStream(filePath.toFile())) {

			while (!done) {
				long end = start + chunkSize - 1;

				HttpRequest request = HttpRequest.newBuilder().uri(URI.create(docUrl))
						.header("Range", "bytes=" + start + "-" + end).header("User-Agent", "Mozilla/5.0")
//		                .header("Referer", "https://confluence.opentext.com/display/EMS/xECM+Production+Readiness+Assessment+Template?preview=/634496260/679695951/Production%20Readiness%20Assessment%20-%20Word%20template.docx")
//		                .header("Cookie", "JSESSIONID=F16EC7A12E9DB662F3164C8868710744")
						.GET().build();

				HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
				System.out.println(response.statusCode());
				if (response.statusCode() == 206) {
					out.write(response.body());
					start += chunkSize;
					System.out.println("Chunks downloaded...");
				} else {
					done = true;
				}

				// stop if last chunk smaller
				if (response.body().length < chunkSize) {
					done = true;
				}

				System.out.println("Body: " + response.body().length);
				System.out.println("Status: " + response.statusCode());
				System.out.println(response.body().toString());
				System.out.println(filePath);
			}
		}
	}

//	void downloadFile(String url, String fileName) throws Exception {
//
//		HttpClient client = HttpClient.newHttpClient();
//
//		String tempFileName = fileName + ".part";
//		File tempFile = new File(tempFileName);
//
//		long existingBytes = tempFile.exists() ? tempFile.length() : 0;
//
//		HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url))
//				.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
//				.header("Accept",
//				"application/pdf, application/octet-stream, application/json, text/html,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/zip")
//		.header("Referer", "https://www.examplefile.com/")
//				.GET();
//
//		if (existingBytes > 0) {
//			builder.header("Range", "bytes=" + existingBytes + "-");
//			System.out.println("Resuming from: " + existingBytes);
//		}
//
//		HttpResponse<InputStream> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream());
//
//		int status = response.statusCode();
//
//		// 🔥 Handle resume support
//		if (existingBytes > 0 && status != 206) {
//			System.out.println("Server ignored resume. Restarting...");
//
//			existingBytes = 0;
//			tempFile.delete();
//
//			HttpRequest freshRequest = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
//
//			response = client.send(freshRequest, HttpResponse.BodyHandlers.ofInputStream());
//		}
//
//		// 🔥 Write ALWAYS to .part
//		try (InputStream in = response.body(); FileOutputStream out = new FileOutputStream(tempFileName, true)) {
//
//			byte[] buffer = new byte[8192];
//			int read;
//			long downloaded = existingBytes;
//
//			while ((read = in.read(buffer)) != -1) {
//				out.write(buffer, 0, read);
//				downloaded += read;
//
//				System.out.print("\rDownloaded: " + downloaded + " bytes");
//			}
//		}
//
//		System.out.println("\nDownload complete.");
//
//		// 🔥 Rename ONLY if .part exists
//		Files.move(tempFile.toPath(), new File(fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
//
//		System.out.println("Renamed to: " + fileName);
//	}

//	public void renameFile(String tempFileName, String finalFileName) {
//	    File tempFile = new File(tempFileName);
//	    File finalFile = new File(finalFileName);
//
//	    try {
//	        Files.move(
//	                tempFile.toPath(),
//	                finalFile.toPath(),
//	                StandardCopyOption.REPLACE_EXISTING
//	        );
//
//	        System.out.println("Renamed successfully: " + finalFileName);
//
//	    } catch (IOException e) {
//	        throw new RuntimeException("Rename failed", e);
//	    }
//	}
}
