package com.ot.testing.Testing;

import javax.net.ssl.*;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.sc.FullScreenshot;

import io.github.bonigarcia.wdm.WebDriverManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.*;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Date;

public class Demo {

	private final static Logger log = LoggerFactory.getLogger(Demo.class);

//	public static X509Certificate[] getServerCertificates(String hostname, int port) throws Exception {
//	    SSLContext context = SSLContext.getInstance("TLS");
//	    context.init(null, new TrustManager[]{new X509TrustManager() {
//	        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
//	        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
//	        public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
//	    }}, null);
//
//	    SSLSocketFactory factory = context.getSocketFactory();
//	    SSLSocket socket = (SSLSocket) factory.createSocket(hostname, port);
//	    socket.startHandshake();
//	    return (X509Certificate[]) socket.getSession().getPeerCertificates();
//	}

	public static final String usernameField = "//input[@type='text' and @id='otds_username']";
	public static final String passwordField = "//input[@type='password' and @id='otds_password']";
	public static final String loginButton = "//div/input[@id='loginbutton' or @type='submit'] | //div/button[@id='loginbutton']";
	public static final String homeLogo = "(//a[@href='/cs/cs.exe?func=Enterprise.Home'] | //a[@href='/cs/cs?func=Enterprise.Home'])";

	public static X509Certificate[] getServerCertificates(String hostname, int port) throws Exception {
		SSLContext context = SSLContext.getInstance("TLS");
		context.init(null, new TrustManager[] { new X509TrustManager() {
			public void checkClientTrusted(X509Certificate[] chain, String authType) {
				System.out.println(" ---> " + chain);
				System.out.println(" ---> " + authType);
			}

			public void checkServerTrusted(X509Certificate[] chain, String authType) {
				System.out.println(" ::---> " + chain.toString());
				System.out.println(" ::---> " + authType);
			}

			public X509Certificate[] getAcceptedIssuers() {
				return new X509Certificate[0];
			}
		} }, null);
		SSLSocketFactory factory = context.getSocketFactory();
		SSLSocket socket = (SSLSocket) factory.createSocket(hostname, port);
		socket.startHandshake();
		return (X509Certificate[]) socket.getSession().getPeerCertificates();
	}

	public static void validateAndScreenshot(String url) throws Exception {
		URL fullUrl = new URI(url).toURL();
		String hostname = fullUrl.getHost();
		System.out.println(fullUrl.getPort());
		System.out.println(fullUrl.getAuthority());
		System.out.println(fullUrl.getPath());
		System.out.println(fullUrl.getProtocol());
		System.out.println(fullUrl.getRef());
		System.out.println(fullUrl.getUserInfo());

		log.info("Hostname: {}", hostname);
		int port = fullUrl.getPort() > 0 ? fullUrl.getPort() : 443;
		log.info("FullUrl: {},Port: {}", fullUrl, port);
		// Real-time cert extraction
		X509Certificate[] certs = getServerCertificates(hostname, port);
		X509Certificate cert = (X509Certificate) certs[0];
//		log.info("Certificate: {}", cert);

		System.out.println("Domain: " + hostname);
		System.out.println("Subject: " + cert.getSubjectX500Principal());
		System.out.println("Issuer: " + cert.getIssuerX500Principal());
		System.out.println("Expiry: " + cert.getNotAfter());
		System.out.println("Valid From: " + cert.getNotBefore());
		System.out.println("Valid until: " + cert.getNotAfter());

//        System.out.println("Valid: " + cert.checkValidity() + " (expiry check)");
		Date startDate = cert.getNotBefore();
		Date endDate = cert.getNotAfter();

		long diffInMillis = endDate.getTime() - startDate.getTime();
		long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);

		log.info("Validity (in days): {}", diffInDays);

		cert.checkValidity();
		// Selenium screenshot
		WebDriverManager.chromedriver().setup();

		ChromeOptions options = new ChromeOptions();
		options.setAcceptInsecureCerts(true);
		options.addArguments("--headless=new");
		options.addArguments("--window-size=1280,1100");
		options.addArguments("--force-device-scale-factor=1");
		options.addArguments("--disable-gpu");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");

		WebDriver driver = new ChromeDriver(options);
//		driver.get(fullUrl.toString());
		driver.navigate().to(fullUrl.toString());
		System.out.println("------------------>>" + driver.getCurrentUrl());
//		Thread.sleep(2000); // Brief wait for load
//		File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
//		File output = new File("screenshot_" + hostname + ".png");
//		FileUtils.copyFile(screenshot, output);
//		System.out.println("Screenshot saved: " + output.getAbsolutePath());
		

		com.ot.testing.Testing.sc.Screenshot scn = new FullScreenshot();
		scn.captureScreenshot("DemoSCN", driver);

		driver.quit();
	}

//	static void manageScreenshot(WebDriver driver, String name) throws IOException {
//		
//		String faviconDataUri = getFaviconDataUri(driver);
//		
//		byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
//		
//		String bStr=Base64.getEncoder().encodeToString(screenshot);
//		System.out.println(bStr);
//		
//		String html=getHtml(bStr, faviconDataUri);
//		
//		String dataUrl = "data:text/html;base64," + Base64.getEncoder().encodeToString(html.getBytes());
////		File output = new File("screenshot_" + name + ".png");
////		FileUtils.copyFile(screenshot, output);
////		System.out.println("Screenshot saved: " + output.getAbsolutePath());
//		driver.get(dataUrl);
//		byte[] framePng = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
//		
//		File out = new File("framed_abc.png");
//		try (FileOutputStream fos = new FileOutputStream(out)) {
//			fos.write(framePng);
//		}
//		System.out.println("[+] Saved: " + out.getAbsolutePath() + " (" + framePng.length + " bytes)");
//	}
//	
//	static String getHtml(String pageB64,String faviconHtml) {
//		int pageWidth = 1280; int pageHeight=900;
//		String html = "<!DOCTYPE html>\n"
//				+ "<html>\n<head><meta charset='utf-8'>\n<style> /* trimmed for brevity - include same CSS as python version if you want */\n"
//				+ "html, body { overflow: hidden; } *{box-sizing:border-box;margin:0;padding:0;font-family:'Segoe UI', Arial, sans-serif;} body{background:#e8eaed;display:inline-flex;flex-direction:column;} .window{display:flex;flex-direction:column;width:"
////				+ (pageWidth + 2)
//				+ "px;box-shadow:0 4px 24px rgba(0,0,0,.4);border:1px solid #999;} .tabbar{background:#dee1e6;display:flex;align-items:flex-end;height:38px;padding-left:8px;flex-shrink:0} .tab{background:#fff;height:32px;padding:0 8px;min-width:160px;max-width:220px;display:flex;align-items:center;gap:5px;border-radius:8px 8px 0 0;border:1px solid #ccc;border-bottom:none;font-size:12.5px;color:#3c4043;flex-shrink:0} .tab-title{flex:1;overflow:hidden;white-space:nowrap;text-overflow:ellipsis} .tab-x{color:#80868b;font-size:11px;flex-shrink:0;padding:2px 4px;border-radius:3px;} .newtab{background:none;border:none;width:28px;height:28px;margin:0 4px;font-size:18px;color:#5f6368;align-self:center;cursor:pointer;} .wc{margin-left:auto;display:flex;height:38px;align-self:flex-start;flex-shrink:0} .wb{width:46px;border:none;background:none;color:#3c4043;cursor:pointer;font-size:12px;display:flex;align-items:center;justify-content:center} .wb:hover{background:rgba(0,0,0,.1)} .wb.x:hover{background:#c42b1c;color:#fff} .toolbar{background:#f1f3f4;height:46px;display:flex;align-items:center;padding:0 12px;gap:8px;border-bottom:1px solid #dadce0;flex-shrink:0} .nb{width:28px;height:28px;border-radius:50%;border:none;background:none;cursor:pointer;color:#5f6368;font-size:15px;display:flex;align-items:center;justify-content:center} .nb.off{color:#bdc1c6;cursor:default} .omni{flex:1;height:32px;background:#fff;border-radius:16px;display:flex;align-items:center;gap:7px;padding:0 14px;border:1px solid #dadce0} .lock{font-size:13px;color:"
////				+ lockCol
//				+ ";flex-shrink:0} .addr{font-size:13px;color:#202124;flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis} .scheme{color:#5f6368} .page img{display:block} .status{background:#f8f9fa;height:20px;display:flex;align-items:center;padding:0 10px;font-size:11px;color:#80868b;border-top:1px solid #e8eaed;flex-shrink:0;justify-content:space-between}</style>\n</head>\n<body>\n<div class='window'>\n  <div class='tabbar'>\n    <div class='tab'>\n      "
//				+ faviconHtml + "\n      "
////						+ "<span class='tab-title'>" + escapeHtml(tabTitle)
//				+ "</span>\n      <span class='tab-x'>✕</span>\n    </div>\n    <button class='newtab'>+</button>\n    <div class='wc'><button class='wb'>&#x2500;</button><button class='wb'>&#x25A1;</button><button class='wb x'>&#x2715;</button></div>\n  </div>\n  <div class='toolbar'>\n    <button class='nb off'>&#8592;</button>\n    <button class='nb'>&#8635;</button>\n    <div class='omni'><span class='lock'>"
////				+ lockIcon + "</span><div class='addr'><span class='scheme'>"
////				+ (url.startsWith("http") ? url.split("://")[0] + "://" : "") + "</span>" + escapeHtml(hostname)
////				+ escapeHtml(pathPart)
//				+ "</div></div>\n    <button class='nb'>&#8942;</button>\n  </div>\n  <div class='page'><img src='data:image/png;base64,"
//				+ pageB64 + "' width='" + pageWidth + "' height='" + pageHeight
////				+ "'></div>\n  <div class='status'><span>" + escapeHtml(url) + "</span><span>Captured " + tsLabel
//				+ "</span></div>\n</div>\n</body>\n</html>";
//				return html;
//	}
//	
//	private static String getFaviconDataUri(WebDriver driver) {
//		try {
//			// First try to read href from link[rel*='icon']
//			Object href = ((JavascriptExecutor) driver).executeScript(
//					"const el = document.querySelector(\"link[rel='icon'], link[rel='shortcut icon'], link[rel='apple-touch-icon']\"); return el ? el.href : null;");
//			String faviconUrl = href != null ? href.toString() : null;
//			if (faviconUrl == null || faviconUrl.isEmpty()) {
//				// fallback to /favicon.ico
//				String current = driver.getCurrentUrl();
//				System.out.println("Currnet driver URL: "+current);
//				URI u = new URI(current);
//				faviconUrl = u.getScheme() + "://" + u.getHost() + "/favicon.ico";
//			}
//
//			// Use executeAsyncScript to fetch favicon bytes inside browser and return data
//			// URI
//			String script = "var callback = arguments[arguments.length-1];"
//					+ "fetch(arguments[0]).then(r => { if(!r.ok) { callback(null); return; } return r.arrayBuffer(); })"
//					+ ".then(buf => { if(!buf) { callback(null); return; } var bytes = new Uint8Array(buf);"
//					+ "var bin=''; bytes.forEach(b=> bin += String.fromCharCode(b)); callback('data:image/png;base64,'+ btoa(bin)); })"
//					+ ".catch(e => { callback(null); });";
//			Object result = ((JavascriptExecutor) driver).executeAsyncScript(script, faviconUrl);
//			if (result != null)
//				return result.toString();
//		} catch (Exception e) {
//			// ignore and return empty
//		}
//		return ""; // fallback to globe in HTML
//	}

}
