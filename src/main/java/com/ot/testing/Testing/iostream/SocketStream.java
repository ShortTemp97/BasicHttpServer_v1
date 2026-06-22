package com.ot.testing.Testing.iostream;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.ot.testing.Testing.basicserver.pojo.HttpMethod;
import com.ot.testing.Testing.utils.EnumTest;

public class SocketStream {

	public void initSocket(String urlStr) {
		try {
			System.out.println("Socket Stream starts------------------------------------------");
			URL url = new URI(urlStr).toURL();
			System.out.println(url.getProtocol() + " " + url.getPath() + " " + url.getPort() + " " + url.getFile());
			System.out.println(url.getUserInfo());

			String host = url.getHost();
			int port = url.getPort();
			String file = url.getFile();
			String protocol = url.getProtocol();

			if (port <= 0)
				port = 80;
			Socket soc = new Socket(host, port);

			String request = "GET " + file + " HTTP/1.0\r\n"
					+ "User-Agent: MechaMozilla\r\nAccept: application/*\r\n\r\n";
			System.out.println();
			byte[] b = request.getBytes();
			OutputStream out = soc.getOutputStream();

			out.write(b);
			out.flush();
			System.out.println("-----------Raw Response from the Socket------------");

			InputStream in = soc.getInputStream();
			Copy.copy(in, System.out);
			in.close();
			out.close();
			soc.close();

		} catch (IOException | URISyntaxException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			System.out.println("Socket Stream ends.");
		}
	}

	public void initSockerAndServerSocker(String url, int urlPort) throws IOException {
		int defaultPort = 2345;
		int port = defaultPort;
		try {
			port = urlPort;
		} catch (Exception e) {
			System.out.println(e);
		}

		port = (port <= 0 || port >= 65536) ? port = defaultPort : urlPort;
		ServerSocket ssoc = new ServerSocket(port);
		while (true) {
			try {
				Socket soc = ssoc.accept();
//				String response = "Hello " + soc.getInetAddress() + " on port "  
//				           + soc.getPort() + "\r\n"; 
				System.out.println(soc.getLocalAddress());
				BufferedInputStream bis = new BufferedInputStream(soc.getInputStream());
				bis.mark(8192);

				BufferedReader reader = new BufferedReader(new InputStreamReader(bis, StandardCharsets.US_ASCII));

				System.out.println("Inet Address--> " + soc.getInetAddress() + ":" + soc.getPort());
				System.out.println("Local Address--> " + soc.getLocalAddress() + ":" + soc.getLocalPort());
				String line = reader.readLine();

//				Many HTTP clients (Empty request):
//					test connection behavior
//					reuse sockets
//					open preliminary connections
//					close idle connections
//					Browsers and Postman often create unexpected socket events.
//					This is NORMAL in real server development.
				if (line == null || line.isBlank()) {
					soc.close();
					continue;
				}

				System.out.println(line);
				String[] parts = line.split("\\s+"); // \\s+ represents the whitespaces.
				for (int i = 0; i < parts.length; i++) {
					System.out.println("-parts---> " + parts[i]);
				}
				System.out.println(HttpMethod.fromToken(parts[0]));

				Map<String, String> headers = new HashMap<>();

				String headerLine;

				while (!(headerLine = reader.readLine()).isEmpty()) {
					System.out.println("--HEADER--: " + headerLine);
					int idx = headerLine.indexOf(":");

					if (idx > 0) {

						String key = headerLine.substring(0, idx).trim();

						String value = headerLine.substring(idx + 1).trim();

						headers.put(key, value);
					}
				}
				System.out.println(EnumTest.GET);
//				System.out.println(response);
				System.out.println(soc.getOutputStream());
				System.out.println(soc.getInputStream());
				OutputStream out = soc.getOutputStream();
				String fileName=parts[1];
				if(fileName.equals("/")) {
					fileName="index.html";
				}else {
					fileName=parts[1].substring(1);
				}

				// Just renamed the a favicon.png to favicon.ico to avoid any possible errors.
				File file = new File(fileName);
				if (!file.exists()) {
					// Return 404 for missing files (including favicon.ico)
					String notFound = "HTTP/1.1 404 Not Found\r\n" + "Content-Length: 0\r\n" + "\r\n";
					out.write(notFound.getBytes());
					out.flush();
					soc.close();
					continue;
				} else {
					FileInputStream fins = new FileInputStream(file);
					
					String header = "HTTP/1.1 200 OK\r\n" + "Content-Type: " + getContentType(file) + "\r\n"
							+ "Content-Length: " + file.length() + "\r\n" + "\r\n";
//							+ "\r\n" + "\r\n" + "Hello \r\n";
//				String response = "This is " + soc.getLocalAddress() + " on port "  
//				           + soc.getLocalPort() + "\r\n";

					out.write(header.getBytes());
					byte[] buffer = new byte[1024];
					int b;
					while ((b = fins.read(buffer)) != -1) {
						out.write(buffer, 0, b);
					}

					fins.close();

//				out.write(response.getBytes());
					out.flush();
					soc.close();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	String getContentType(File filename) {
		String contentType = "text/plain";

		String name = filename.getName().toLowerCase();

		if (name.endsWith(".html")) {
			contentType = "text/html";
		} else if (name.endsWith(".css")) {
			contentType = "text/css";
		} else if (name.endsWith(".js")) {
			contentType = "application/javascript";
		} else if (name.endsWith(".png")) {
			contentType = "image/png";
		} else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
			contentType = "image/jpeg";
		} else if (name.endsWith(".ico")) {
			contentType = "image/x-icon";
		}
		return contentType;

	}
}
