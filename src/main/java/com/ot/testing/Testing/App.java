package com.ot.testing.Testing;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.ot.testing.Testing.basicserver.EnumTesting.Behavioural;
import com.ot.testing.Testing.basicserver.EnumTesting.MetaData;
import com.ot.testing.Testing.basicserver.EnumTesting.ReplaceSwitch;
import com.ot.testing.Testing.basicserver.EnumTesting.StaticLookup;
import com.ot.testing.Testing.basicserver.config.ConfigCreator;
import com.ot.testing.Testing.basicserver.config.ConfigLoader;
import com.ot.testing.Testing.basicserver.config.ConfigResolver;
import com.ot.testing.Testing.basicserver.config.ConfigValidator;
import com.ot.testing.Testing.basicserver.config.Configuration;
import com.ot.testing.Testing.basicserver.core.ServerListener;
import com.ot.testing.Testing.basicserver.pojo.HttpMethod;
import com.ot.testing.Testing.basicserver.utils.Json;
import com.ot.testing.Testing.check.Login;
import com.ot.testing.Testing.check.SecurityParams;
import com.ot.testing.Testing.check.SecurityVars;
import com.ot.testing.Testing.dsa.QueueTest;
import com.ot.testing.Testing.iostream.Copy;
import com.ot.testing.Testing.iostream.DataOutputStreamDemo;
import com.ot.testing.Testing.iostream.FileStreams;
import com.ot.testing.Testing.iostream.MultiOutputStream;
import com.ot.testing.Testing.iostream.NetworkStream;
import com.ot.testing.Testing.iostream.PrintFilterStream;
import com.ot.testing.Testing.iostream.SocketStream;
import com.ot.testing.Testing.iostream.StreamPrinter;
import com.ot.testing.Testing.iostream.ToDecHex;
import com.ot.testing.Testing.projects.Downloader;
import com.ot.testing.Testing.sc.Screenshot;
import com.ot.testing.Testing.sc.ScreenshotModeSelector;
import com.ot.testing.Testing.utils.Basic;

public class App {
	private static final Logger LOG = LoggerFactory.getLogger(App.class);
	public static void main(String[] args) throws IOException {
		System.setProperty("LOG_LEVEL", "DEBUG");
		String url = "https://otcs.sw10.opentext.cloud/cs/cs.exe?otdsauth=no-sso";
//    	String username="admin";
//    	String password= "@uaQug]FuBU2pHfkr9*P0xg4aqUk86";
		List<String> s = List.of("Apple", "Ball", "Cat", "Dog", "Elephant");
		System.out.println(s.contains("Apple"));
		System.out.println(s.contains("Banana"));
		System.out.println(s.indexOf("Ball"));

		new Downloader().downloader();

		QueueTest<String> queue = new QueueTest<String>();
		queue.offer("Alpha");
		queue.offer("Beta");
		queue.offer("Gamma");
		queue.offer("Sigma");

		System.out.println("peek - " + queue.peek());
		System.out.println("poll - " + queue.poll());
		System.out.println("peek - " + queue.peek());
		System.out.println("poll - " + queue.poll());
		System.out.println("peek - " + queue.peek());
		System.out.println("poll - " + queue.poll());
		System.out.println("peek - " + queue.peek());

		QueueTest<List<String>> queue1 = new QueueTest<>();
		queue1.offer(List.of("Applie", "Ball"));
		System.out.println(queue1.peek().get(0));

		System.out.println(MetaData.GET.isSafe() + " -- " + MetaData.GET.isRequestBodySupported());
		System.out.println(Behavioural.ZIP.extension());
		ReplaceSwitch.GET.execute();
		System.out.println(StaticLookup.from("put"));

//		System.out.println(new File("config.json").getAbsolutePath());

		try {
			
			Path path = ConfigResolver.resolve();
			if (!Files.exists(path))
				ConfigCreator.create(path);
			Configuration configurations = ConfigLoader.load(path);
			ConfigValidator.validate(configurations);
			
			ServerListener listener=new ServerListener(configurations);
			listener.start();
			
			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                	LOG.info("Shutting down the Server.");
                    listener.stop();
                } catch (Exception e) {
                    LOG.error("Error shutting down", e);
                }
            }));
		} catch (URISyntaxException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		try {
//			mgnr.configure();
//		} catch (URISyntaxException e) {
//			System.out.println("-------------------<><> End of Config File Check");
//			e.printStackTrace();
//		}

		ChromeOptions options = new ChromeOptions();
		options.addArguments("--incognito");
		options.setAcceptInsecureCerts(true);
		options.addArguments("--headless=new");
		options.addArguments("--window-size=1920,1080");
		options.addArguments("--force-device-scale-factor=1");
		options.addArguments("--disable-gpu");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");

		System.out.println("Starting...");

		for (int i = 0; i < 128; i++) {
			System.out.print(i + " : " + (char) i);
		}
		System.out.println();
//			var val=System.in.read();
//			System.out.println(val);
		char a = 90;
		char c = 'a' + 'b';
		System.out.println(c + " -- " + a);

//			BufferedReader br=new BufferedReader(new InputStreamReader(System.in));
//			String s1=br.readLine();
//			System.out.println(s1);
//			
//			BufferedWriter bout=new BufferedWriter(new FileWriter("test.txt"));
//			bout.write(s1);
//			bout.newLine();
//			bout.close();

//			System.setOut(new PrintStream(new FileOutputStream("logs/app.log")));
//			System.setIn(new FileInputStream("logs/app.log"));

//			int ch;
//			FileReader reader=new FileReader("test.txt");
//			while((ch=reader.read())!=-1) {
//				System.out.print(ch +" ----> "+(char) ch +" ,");
//			}

		for (int i = 32; i < 150; i++) {
			System.out.write(i);
			if (i % 8 == 7)
				System.out.write('\n');
			else
				System.out.write('\t');
		}

//			StreamPrinter sr = new StreamPrinter(System.in); 
//		    sr.print(); 

		FileStreams fs = new FileStreams();
		fs.inputFile("test.txt");
		fs.outputFile("abc.txt");

		reverse("abc");
		swap2(8, 12);
		String str1 = "80809805927482203243";
		System.out.println(str1.replaceAll(".(?=.{4})", "#"));
		System.out.println(str1.replaceAll("(?<=^.{4}).", "x"));
//			System.out.println(str1.replaceAll("(?<=^.{3}).", "$"));
		System.out.println("? ->." + str1.replaceAll(".(.=.{4})", "#"));
		System.out.println(". -> " + str1.replaceAll("(?=.{4})", "#"));
		System.out.println(". -> " + str1.replaceAll(".(?={4})", "#"));

		try {
			ToDecHex.toDec("dummy.txt");
		} catch (IOException | InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

//			rodOffcut(List.of(4,1,2,1));
		System.out.println("Network Starts -----------------------");
		NetworkStream nStr = new NetworkStream();
		nStr.initNetworkStream("https://kaido.to/recently-updated");
//					"https://www.youtube.com/watch?v=LwSfyGlaKiY");
//			https://kaido.to/recently-updated?page=2
		nStr.initURLConnection("https://kaido.to/recently-updated");
//			nStr.sendEmail("abrarot43@gmail.com");//Need SMTP server.

		System.out.println("**********************************************************");
		PrintFilterStream pfs = new PrintFilterStream(new FileInputStream("dummy.txt"));
		int b;
		while ((b = pfs.read()) != -1) {
			System.out.print((char) b);
		}
//		Copy.copy(pfs, System.out);
//		Copy.bufferCopy(pfs, System.out);

		pfs.close();
		System.out.println("\n**********************************************************");

		FileWriter writer = new FileWriter("dummy.json");
		DemoMain dm = new DemoMain();
		dm.setName("User1");
		dm.setAge(12);
		dm.setAddress("Hi District, Cal.");

		JsonNode node = Json.toJson(dm);

		writer.write(node.toPrettyString());

		writer.close();

		System.out.println("Socket Starts -----------------------");
		SocketStream soc = new SocketStream();
		soc.initSocket("http://www.oreilly.com/");
//		soc.initSocket("http://metalab.unc.edu/javafaq/course/week12/07.html");
		soc.initSocket("https://www.cafeaulait.org/course/week12/08.html");
//		soc.initSockerAndServerSocker("https://www.cafeaulait.org/course/week12/08.html", 2000);

//		System.out.println("Start of a1.a2.a3.a4 files writing..................");
//		FileInputStream fin1=new FileInputStream("dummy.txt");
//		FileOutputStream fout1=new FileOutputStream("a1.txt");
//		MultiOutputStream mout=new MultiOutputStream(fout1);
//		mout.addOutputStream(new FileOutputStream("a2.txt"));
//		mout.addOutputStream(new FileOutputStream("a3.txt"));
//		mout.addOutputStream(new FileOutputStream("a4.txt"));
//		
//		Copy.copy(fin1, mout);
//		fin1.close();
//		mout.close();
//		System.out.println("End of a1.a2.a3.a4 files writing..................");
		System.out.println(System.getProperty("user.dir"));

//		The binary file internally stores:
//		[int bytes][string length + bytes][double bytes]
//		Then DataInputStream reconstructs them correctly. 
//		Because binary streams have no “field names”.
//		They are purely sequential.

		DataOutputStream dout = new DataOutputStream(new FileOutputStream("emp.dat"));

		dout.writeInt(101);
		dout.writeUTF("Ravi");
		dout.writeDouble(50000);

		dout.close();

		DataInputStream din = new DataInputStream(new FileInputStream("emp.dat"));

		System.out.println(din.readInt());
		System.out.println(din.readUTF());
		System.out.println(din.readDouble());

		din.close();

		DataOutputStreamDemo d1 = new DataOutputStreamDemo();
		d1.test1();
		d1.test2();

//    	WebDriver driver=new ChromeDriver(options);
//    	JavascriptExecutor js=(JavascriptExecutor)driver;
//    	Basic utils=new Basic(driver);
//    	Screenshot sc=ScreenshotModeSelector.selectMode("FULL");
//    	System.out.println("Checkout context is being set.");
//    	CheckoutContext context=new CheckoutContext(driver, utils, js, sc);
//    	
////    			"https://mvnrepository.com/artifact/org.seleniumhq.selenium/selenium-remote-driver/4.41.0";
////    	try {
////    		URL uri=new URI(url).toURL();
////    		HttpsURLConnection con= (HttpsURLConnection) uri.openConnection();
////    		
////    		con.connect();
////    		System.out.println(con.getContentType()+" - "+con.getContentEncoding());
//    	
////    		try {
////				Demo.getServerCertificates(url);
////			} catch (Exception e) {
////				// TODO Auto-generated catch block
////				e.printStackTrace();
////			}
//    	
////    	if (args.length == 0) {
////            System.out.println("Usage: java CertValidatorApp <url>");
////            System.out.println("Example: java CertValidatorApp google.com");
////            return;
////        }
//			try {
//				Demo.validateAndScreenshot(url);
//			} catch (Exception e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//        	System.out.println("Login starts...");
//        	Login.login(url, username, password, context);
//        	System.out.println("Security parameters starts");
//        	SecurityParams.validate(context,"https://otcs.g100-dev.opentext.cloud/cs/cs.exe?func=admin.securityvars");
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//        
//        System.out.println("Automation completed...");
//    	
////    		Certificate[] certs=con.getServerCertificates();
////    		 for (Certificate cert : certs) {
////                 X509Certificate x509 = (X509Certificate) cert;
////
////                 System.out.println("Subject: " + x509.getSubjectX500Principal());
////                 System.out.println("Issuer: " + x509.getIssuerX500Principal());
////                 System.out.println("Expiry: " + x509.getNotAfter());
////                 System.out.println("Valid From: " + x509.getNotBefore());
////                 System.out.println("Validity: "+x509.getExtendedKeyUsage());
////                 System.out.println("Validity: "+x509.getVersion());
////                 System.out.println("Validity: "+x509.getBasicConstraints());
////                 System.out.println("Validity: "+x509.getSigAlgName());
////                 x509.checkValidity();
////                 System.out.println("-------------------------------------------------");
////             }
////
////    	}catch (Exception e) {
////			// TODO: handle exception
////		}
//    	
//        driver.quit();

//		// Get the directory where the JAR is located
//		String jarPath = new File(
//		    MyServer.class.getProtectionDomain()
//		                  .getCodeSource()
//		                  .getLocation()
//		                  .toURI()
//		).getParent();
//
//		File configFile = new File(jarPath, "config.json");
//
//		// Or simpler: just use current working directory
//		File configFile = new File("config.json");  // Looks in directory where `java -jar` was run
	}

	static void reverse(String s) {
		char[] chs = s.toCharArray();
		String out = "";
		for (int i = chs.length - 1; i >= 0; i--) {
			out += chs[i];
		}

		System.out.println(out);
	}

	static void swap2(int a, int b) {
		System.out.println(a + " ---- " + b);
		b = a + b;
		a = b - a;
		b = b - a;
		System.out.println(a + " ---- " + b);
	}

	public static List<Integer> rodOffcut(List<Integer> lengths) {
		Collections.sort(lengths);

		List<Integer> result = new ArrayList<>();
		int n = lengths.size();

		for (int i = 0; i < n; i++) {
			if (i == 0 || !lengths.get(i).equals(lengths.get(i - 1))) {
				result.add(n - i);
			}
		}
		System.out.println(result);
		return result;
	}
}
