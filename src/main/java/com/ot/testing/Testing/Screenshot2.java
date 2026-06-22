package com.ot.testing.Testing;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class Screenshot2 {
	public static void demo(String[] args) throws Exception {
		// args could be a list of URLs; fallback if empty
		List<String> urls = args.length > 0 ? List.of(args)
				: List.of("https://en.wikipedia.org", "https://chatgpt.com/");

		// Auto-download compatible chromedriver binary
		WebDriverManager.chromedriver().setup();

		ChromeOptions options = new ChromeOptions();
		// comment out the next line if you want visible browser
		options.addArguments("--headless=new");
		options.addArguments("--window-size=1280,1100");
		options.addArguments("--force-device-scale-factor=1");
		options.addArguments("--disable-gpu");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");

//     System.out.println("[*] Launching Chrome (" + (options.getArguments().contains("--headless=new") ? "headless" : "visible") + ")...");
		WebDriver driver = new ChromeDriver(options);
		try {
			File outDir = new File("screenshots");
			outDir.mkdirs();

			for (String url : urls) {
				captureWithChromeFrame(driver, url, outDir);
			}
		} finally {
			driver.quit();
		}

		System.out.println("[+] Done.");
	}

	private static void captureWithChromeFrame(WebDriver driver, String url, File outDir) throws Exception {
		System.out.println("\n[*] -> " + url);
//		driver.get(url);
		driver.navigate().to(url);
		System.out.println(driver.getCurrentUrl());
		Thread.sleep(2000); // naive wait; replace with WebDriverWait for production

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Current URL: " + currentUrl);
		String pageTitle = driver.getTitle();
		System.out.println("Page Title: " + pageTitle);
		if (pageTitle == null || pageTitle.isEmpty())
			pageTitle = currentUrl;
		boolean isSecure = currentUrl.startsWith("https://");

		int targetW = 1280, targetH = 900;
		driver.manage().window().setSize(new Dimension(targetW, targetH + 150));
		Thread.sleep(300);

		String faviconDataUri = getFaviconDataUri(driver);
		System.out.println("Favicon Data URI: " + faviconDataUri);
		byte[] pagePng = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		System.out.println("Screenshort is taken here");
		String pageB64 = Base64.getEncoder().encodeToString(pagePng);

		String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		String html = buildChromeFrameHtml(pageB64, currentUrl, pageTitle, faviconDataUri, isSecure, targetW, targetH,
				ts);

		// navigate to data URL
		String dataUrl = "data:text/html;base64," + Base64.getEncoder().encodeToString(html.getBytes());
		driver.get(dataUrl);

		// widen so layout wraps correctly
		driver.manage().window().setSize(new Dimension(targetW + 40, 2000));
		Thread.sleep(600);

		// get the .window element height via JS
		Long frameH = ((Number) ((JavascriptExecutor) driver).executeScript(
				"const el = document.querySelector('.window'); if (!el) return document.documentElement.scrollHeight; return Math.ceil(el.getBoundingClientRect().height) + 4;"))
				.longValue();

		driver.manage().window().setSize(new Dimension(targetW + 4, Math.toIntExact(frameH) + 4));
		Thread.sleep(300);

		byte[] framePng = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		framePng = addTimestamp(framePng);

		String slug = currentUrl.replaceAll("https?://", "").split("/")[0].replace(".", "_");
		String tsFile = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		File out = new File(outDir, "framed_" + slug + "_" + tsFile + ".png");
		try (FileOutputStream fos = new FileOutputStream(out)) {
			fos.write(framePng);
		}
		System.out.println("[+] Saved: " + out.getAbsolutePath() + " (" + framePng.length + " bytes)");
	}

	private static String getFaviconDataUri(WebDriver driver) {
		try {
			// First try to read href from link[rel*='icon']
			Object href = ((JavascriptExecutor) driver).executeScript(
					"const el = document.querySelector(\"link[rel='icon'], link[rel='shortcut icon'], link[rel='apple-touch-icon']\"); return el ? el.href : null;");
			String faviconUrl = href != null ? href.toString() : null;
			if (faviconUrl == null || faviconUrl.isEmpty()) {
				// fallback to /favicon.ico
				String current = driver.getCurrentUrl();
				System.out.println("Currnet driver URL: "+current);
				URI u = new URI(current);
				faviconUrl = u.getScheme() + "://" + u.getHost() + "/favicon.ico";
			}

			// Use executeAsyncScript to fetch favicon bytes inside browser and return data
			// URI
			String script = "var callback = arguments[arguments.length-1];"
					+ "fetch(arguments[0]).then(r => { if(!r.ok) { callback(null); return; } return r.arrayBuffer(); })"
					+ ".then(buf => { if(!buf) { callback(null); return; } var bytes = new Uint8Array(buf);"
					+ "var bin=''; bytes.forEach(b=> bin += String.fromCharCode(b)); callback('data:image/png;base64,'+ btoa(bin)); })"
					+ ".catch(e => { callback(null); });";
			Object result = ((JavascriptExecutor) driver).executeAsyncScript(script, faviconUrl);
			if (result != null)
				return result.toString();
		} catch (Exception e) {
			// ignore and return empty
		}
		return ""; // fallback to globe in HTML
	}

	private static String buildChromeFrameHtml(String pageB64, String url, String title, String faviconDataUri,
			boolean isSecure, int pageWidth, int pageHeight, String timestamp) {
		String hostname;
		try {
			hostname = new URI(url).getHost();
		} catch (Exception e) {
			hostname = url;
		}
		String lockCol = isSecure ? "#1a6e2e" : "#b31412";
		String lockIcon = isSecure ? "🔒" : "🔓";
		String tsLabel = (timestamp != null && !timestamp.isEmpty()) ? timestamp
				: java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		String tabTitle = (title.length() > 32) ? title.substring(0, 30) + "…" : title;
		String pathPart;
		try {
			pathPart = new URI(url).getPath();
			System.out.println("Path Part: "+pathPart);
			if (pathPart == null || pathPart.isEmpty())
				pathPart = "/";
		} catch (Exception e) {
			pathPart = "/";
		}

		String faviconHtml = (faviconDataUri != null && !faviconDataUri.isBlank())
				? "<img src=\"" + faviconDataUri
						+ "\" width=\"14\" height=\"14\" style=\"flex-shrink:0\" onerror=\"this.replaceWith('🌐')\">"
				: "🌐";

		String html = "<!DOCTYPE html>\n"
				+ "<html>\n<head><meta charset='utf-8'>\n<style> /* trimmed for brevity - include same CSS as python version if you want */\n"
				+ "html, body { overflow: hidden; } *{box-sizing:border-box;margin:0;padding:0;font-family:'Segoe UI', Arial, sans-serif;} body{background:#e8eaed;display:inline-flex;flex-direction:column;} .window{display:flex;flex-direction:column;width:"
				+ (pageWidth + 2)
				+ "px;box-shadow:0 4px 24px rgba(0,0,0,.4);border:1px solid #999;} .tabbar{background:#dee1e6;display:flex;align-items:flex-end;height:38px;padding-left:8px;flex-shrink:0} .tab{background:#fff;height:32px;padding:0 8px;min-width:160px;max-width:220px;display:flex;align-items:center;gap:5px;border-radius:8px 8px 0 0;border:1px solid #ccc;border-bottom:none;font-size:12.5px;color:#3c4043;flex-shrink:0} .tab-title{flex:1;overflow:hidden;white-space:nowrap;text-overflow:ellipsis} .tab-x{color:#80868b;font-size:11px;flex-shrink:0;padding:2px 4px;border-radius:3px;} .newtab{background:none;border:none;width:28px;height:28px;margin:0 4px;font-size:18px;color:#5f6368;align-self:center;cursor:pointer;} .wc{margin-left:auto;display:flex;height:38px;align-self:flex-start;flex-shrink:0} .wb{width:46px;border:none;background:none;color:#3c4043;cursor:pointer;font-size:12px;display:flex;align-items:center;justify-content:center} .wb:hover{background:rgba(0,0,0,.1)} .wb.x:hover{background:#c42b1c;color:#fff} .toolbar{background:#f1f3f4;height:46px;display:flex;align-items:center;padding:0 12px;gap:8px;border-bottom:1px solid #dadce0;flex-shrink:0} .nb{width:28px;height:28px;border-radius:50%;border:none;background:none;cursor:pointer;color:#5f6368;font-size:15px;display:flex;align-items:center;justify-content:center} .nb.off{color:#bdc1c6;cursor:default} .omni{flex:1;height:32px;background:#fff;border-radius:16px;display:flex;align-items:center;gap:7px;padding:0 14px;border:1px solid #dadce0} .lock{font-size:13px;color:"
				+ lockCol
				+ ";flex-shrink:0} .addr{font-size:13px;color:#202124;flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis} .scheme{color:#5f6368} .page img{display:block} .status{background:#f8f9fa;height:20px;display:flex;align-items:center;padding:0 10px;font-size:11px;color:#80868b;border-top:1px solid #e8eaed;flex-shrink:0;justify-content:space-between}</style>\n</head>\n<body>\n<div class='window'>\n  <div class='tabbar'>\n    <div class='tab'>\n      "
				+ faviconHtml + "\n      <span class='tab-title'>" + escapeHtml(tabTitle)
				+ "</span>\n      <span class='tab-x'>✕</span>\n    </div>\n    <button class='newtab'>+</button>\n    <div class='wc'><button class='wb'>&#x2500;</button><button class='wb'>&#x25A1;</button><button class='wb x'>&#x2715;</button></div>\n  </div>\n  <div class='toolbar'>\n    <button class='nb off'>&#8592;</button>\n    <button class='nb'>&#8635;</button>\n    <div class='omni'><span class='lock'>"
				+ lockIcon + "</span><div class='addr'><span class='scheme'>"
				+ (url.startsWith("http") ? url.split("://")[0] + "://" : "") + "</span>" + escapeHtml(hostname)
				+ escapeHtml(pathPart)
				+ "</div></div>\n    <button class='nb'>&#8942;</button>\n  </div>\n  <div class='page'><img src='data:image/png;base64,"
				+ pageB64 + "' width='" + pageWidth + "' height='" + pageHeight
				+ "'></div>\n  <div class='status'><span>" + escapeHtml(url) + "</span><span>Captured " + tsLabel
				+ "</span></div>\n</div>\n</body>\n</html>";
		return html;
	}

	private static byte[] addTimestamp(byte[] imgBytes) {
		try {
			ByteArrayInputStream bais = new ByteArrayInputStream(imgBytes);
			BufferedImage img = ImageIO.read(bais);
			int BAR_H = 28;
			BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight() + BAR_H, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = out.createGraphics();
			g.setPaint(Color.BLACK);
			g.fillRect(0, 0, out.getWidth(), out.getHeight());
			g.drawImage(img, 0, 0, null);
			// draw dark bar
			g.setPaint(new Color(20, 21, 24));
			g.fillRect(0, img.getHeight(), img.getWidth(), BAR_H);
			g.setPaint(new Color(180, 180, 180));
			g.setFont(new Font("Arial", Font.PLAIN, 13));
			String tsStr = "Captured: "
					+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss"));
			FontMetrics fm = g.getFontMetrics();
			g.drawString(tsStr, 10, img.getHeight() + 6 + fm.getAscent());
			g.dispose();

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(out, "PNG", baos);
			return baos.toByteArray();
		} catch (Exception e) {
			System.err.println("[!] Timestamp overlay failed: " + e.getMessage());
			return imgBytes;
		}
	}

	private static String escapeHtml(String s) {
		if (s == null)
			return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
}
