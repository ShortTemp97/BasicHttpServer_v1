package com.ot.testing.Testing.iostream;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;

public class NetworkStream {

	public void initNetworkStream(String url) {
		System.out.println("Basic URL Stream starts.");
		try {
			InetAddress me = InetAddress.getLocalHost();
			System.out.println("My name is " + me.getHostName());
			System.out.println("My address is " + me.getHostAddress());
			System.out.println("Canonical address " + me.getCanonicalHostName());
			byte[] address = me.getAddress();
			System.out.println("Address Length: " + address.length);
			for (int i = 0; i < address.length; i++) {
				System.out.print("Address " + i + " --> " + address[i] + " ");
			}
			System.out.println();
		} catch (UnknownHostException e) {
			System.err.println("Could not determine local address.");
			System.err.println("Perhaps the network is down?");
		}
		try {
			URL uri = new URI(url).toURL();
			InputStream in = uri.openStream();
			int b;
			while ((b = in.read()) != -1) {
				System.out.write(b);
			}

			in.close();
		} catch (IOException | URISyntaxException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			System.out.println("Basic URL Stream ends.");
		}
	}

	public void initURLConnection(String url) {
		System.out.println("URL Stream starts.");
		URI u1, u2 = null;
		try {
			System.out.println("07.html -------------------------------><");
			u1 = new URI("http://metalab.unc.edu/javafaq/course/week12/07.html");
//		  u2 = new URL(u1, "08.html"); 
			URI resolved = u1.resolve("08.html");
			URL url2 = resolved.toURL();
			System.out.println(url2.getFile() + " -----------------------><");

			FileOutputStream fout = new FileOutputStream("08.html", true);
			url2.openConnection();
			InputStream istm = url2.openStream();
			int b;
			while ((b = istm.read()) != -1) {
				System.out.print((char) b);
				fout.write(b);
			}

			System.out.println(u1);
			System.out.println(u2);
			fout.close();
			System.out.println("End of initURLConnection ----------------------><");
		} catch (URISyntaxException | IOException e) {
			System.out.println(e);
		} finally {

		}
		try {
			URL u = new URI(url).toURL();
			URLConnection con = u.openConnection();
			// Using URL Input.
//			con.connect();
//			InputStream is=con.getInputStream();
//			int b;
//			while((b=is.read())!=-1) {
//				System.out.write(b);
//			}

			/*
			 * For more presice, we can also use the HttpURLConnection class, this can
			 * accept the HTTP methods, headers and more
			 */

			con.setDoOutput(true);
			String data = "page=2";
//			String data = "username=john&password=1234";
//			Required header:
//			con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			OutputStream out = con.getOutputStream();
			out.write(data.getBytes());
			out.flush();
			out.close();

//			is.close();
		} catch (IOException | URISyntaxException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			System.out.println("URL Stream ends.");
		}
	}

	/*
	 * This one fails as there is no MailServer setup is not done for now.
	 */
	public void sendEmail(String email) throws IOException {
		URL u = new URL("mailto:" + email);
		URLConnection uc = u.openConnection();
		uc.setDoOutput(true);
		try {
			uc.connect();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		OutputStream out = uc.getOutputStream();
		try {
			Copy.copy(System.in, out);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		out.close();
	}
}
