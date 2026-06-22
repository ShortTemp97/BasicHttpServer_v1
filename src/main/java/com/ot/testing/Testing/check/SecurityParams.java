package com.ot.testing.Testing.check;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.CheckoutContext;

public class SecurityParams {
private static Logger LOG=LoggerFactory.getLogger(SecurityParams.class);
	
	public static final String section = "Trusted Websites";
	public int status = -999;
//	public List<String> messages;
	

	
	/**
	 * Currently I kept the OTDS Trusted Sites to Pause.  <--- TO-DO.
	 * 
	 * I need to revalidate to which section does the Cookie and IFrame belongs too,
	 * As per Confluence page, currently its the part of Powerdocs but not the Trusted Sites. 
	 * @param url
	 * @param tail
	 */
	public static void validate(CheckoutContext context, String url) {
		boolean otcsTrustedSites=false, otdsTrustedSites=false;
		List<String> reasons=new ArrayList<String>();
		Map<String, List<File>> msgs=new HashMap<String, List<File>>();
		try {
			context.driver().navigate().to(url);
			LOG.info("Validating OTCS Trusted Sites.");
			otcsTrustedSites=trustedSites(context, reasons,msgs,url);
			LOG.info("Validating Cookies.");
			validateCookieAndIframe(context,reasons,msgs);
		}catch (Exception e) {
			System.out.println(e);
		}
//		if(otcsTrustedSites) {
//			status=1;
//		}else {
//			status=0;
//		}
//		WordFileCreator.documentWriter(section, status, reasons, msgs);
//		utils.sleep(1);
	}
	
	static List<String> parseList(String sites){
		return Arrays.stream(sites.split("\n"))
				.map(String::trim)
				.sorted()
				.collect(Collectors.toList());
	}
	
	boolean compareList(List<String> presentSites, List<String> allSites) {
		return presentSites.equals(allSites);
	}
	
	static boolean trustedSites(CheckoutContext context, List<String> reasons, Map<String, List<File>> msgs,String url) {
		boolean flag=true;
		String message="";
		List<File> screenshots=new LinkedList<File>();
		
		List<String> allTrustedSites = Arrays.asList("*.ak.ms", "*.azure.com", "*.azureedge.net", "*.cloud.microsoft",
				"*.live.com", "*.lync.com", "*.microsoft365.com", "*.microsoft.com", "*.microsofto365.com",
				"*.microsoftonline.com", "*.microsoftstream.com", "*.msauth.net", "*.msftauth.net",
				"*.msftauthimages.net", "*.office365.com", "*.office.com", "*.office.net", "*.onenote.com",
				"*.onmicrosoft.com", "*.outlook.com", "*.sharepoint.com", "*.sharepointonline.com", "*.skype.com",
				"*.trafficmanager.net", "*.windows.com", "*.windows.net", "*.windowsazure.com", "*.yammer.com",
				"*.sap.com", "*.sapsf.com", "*.successfactors.com", "*.sapsf.eu", "*.successfactors.eu", "*.sapsf.cn",
				"*.successfactors.cn", "*.sap.cloud", "*.opentext.cloud", "*.opentext.com.au", "*.opentext.ca",
				"*.opentext.eu", "*.opentext.com", "*.opentext.net"
		);
		try {
			
//			Scroll to view the Trusted Sites textarea box
			context.utils().scrollIntoView("//h2[contains(text(),'Trusted Relationships') and contains(@class,'titlebar')]");
			WebElement trustedSitesField = context.utils().awaitedWebElement("//textarea[@id='validHttpReferers']");
			context.utils().adjustTextareaField(90, "//textarea[@id='validHttpReferers']");

//			get all the sites available from trusted sites from the textarea at xECM.
			List<String> sitesList = parseList(trustedSitesField.getText());
//			sorting of default list
			List<String> allSortedTrustedSites = allTrustedSites.stream().sorted().toList();
			
			Set<String> unmatched = allSortedTrustedSites.stream()
					.filter(site -> !sitesList.contains(site))
					.collect(Collectors.toSet());
			
			Set<String> extraSites= sitesList.stream()
					.filter(site-> !allSortedTrustedSites.contains(site))
					.collect(Collectors.toSet());
			
			Set<String> commonSites=sitesList.stream()
					.filter(allSortedTrustedSites::contains)
					.collect(Collectors.toSet());
			System.out.println("Extra sites in customer environment :");
			extraSites.forEach(System.out::println);
			System.out.println("Common sites in OTCS and the following confluence page :");
			commonSites.forEach(System.out::println);
			if (!unmatched.isEmpty()) {
				System.out.println("Missing sites under Trusted sites :");
				unmatched.forEach(System.out::println);
//				unmatched.forEach(messages::add);
				reasons.add("Some trusted sites URLS are missing in OTDS and OTCS which has mentioned in the confluence\r\n"
						+ "https://confluence.opentext.com/display/CPSH/Current+list+of+Trusted+Website+Domains\r\n"
						+ "");
				
//				messages.add("Additional Trusted Sites configured in Customer Environment:");
//				extraSites.forEach(messages::add);
//				messages.add("Common sites across best practises and environment: ");
//				commonSites.forEach(messages::add);
				flag=false;
			}
			else {
				message+="All the Trusted Sites are added as per the best practises. "
				+"\nList of Trusted Sites: \"https://confluence.opentext.com/display/CPSH/Current+list+of+Trusted+Website+Domains\"";
			}
		}catch (Exception e) {
			System.out.println(e);
		}finally {
			context.utils().sleep(1);
			System.out.println("Current URL: "+context.driver().getCurrentUrl());
			screenshots.add(context.screenshot().captureScreenshot("SP-1-TRUSTEDSITES-",context.driver()));
			msgs.put(message, screenshots);
			context.utils().sleep(0);
		}
		
		return flag;
	}
	
	static public boolean validateCookieAndIframe(CheckoutContext context, List<String> reasons, Map<String, List<File>> msgs) {
		boolean flag=true;
		String message="";
		List<File> screenshots=new LinkedList<File>();
		
		String sameSiteCookie = "//input[@id= 'allowSameSite' and @type='checkbox']";
		String sameSiteAttribute = "//select[@id='sameSite']";
		String cookiesSection="//h2[contains(text(),'Cookies') and contains(@class,'titlebar')]";
		context.utils().scrollIntoView(cookiesSection);

		WebElement sameSiteCookieEle = context.utils().awaitedWebElement(sameSiteCookie);
		WebElement sameSiteAttibuteEle = context.utils().awaitedWebElement(sameSiteAttribute);

//		js.executeScript("arguments[0].scrollIntoView(true);", sameSiteCookieEle);
//		js.executeScript("arguments[0].style.border='10px solid green';", cookiesHeader);

		Select select = new Select(sameSiteAttibuteEle);

//		utils.createBorder("//label[input[@id= 'allowSameSite' and @type='checkbox']]");

		LOG.info("Cookies Validation ");
		if (sameSiteCookieEle.isSelected()) {
			message+="'SameSite attribute on all cookies' is selected/checked. ";
			context.utils().createBorder("//label[input[@id= 'allowSameSite' and @type='checkbox']]", true);
		} else {
			reasons.add("'SameSite attribute on all cookies' must be selected ");
			context.utils().createBorder("//label[input[@id= 'allowSameSite' and @type='checkbox']]", false);
			flag=false;
		}
		WebElement selectedOption = select.getFirstSelectedOption();
		if (selectedOption.getText().equals("None")) {
			message+="'SameSite attribute value' is set to None. ";
			context.utils().createBorder("//div/div[select[@id='sameSite']]", true);
		} else {
			reasons.add("'SameSite attribute value' should be None");
			context.utils().createBorder("//div/div[select[@id='sameSite']]", false);
			flag=false;
		}

		screenshots.add(context.screenshot().captureScreenshot("SP-2-COOKIES-",context.driver()));
//		msgs.put(message, screenshots);
		context.utils().sleep(1);
//		message="";
		
//		IFrame checking
		context.utils().scrollIntoView("//h2[contains(text(),'Connection Policies') and contains(@class,'titlebar')]");

//		utils.createBorder("//label[input[@name='frameEmbedding' and contains(@title, 'Allow iFrame Embedding for these domains')]]");
		LOG.info("iFrame attibutes validation ");
		WebElement iframeOption = context.utils().awaitedWebElement(
				"//input[@name='frameEmbedding' and contains(@title, 'Allow iFrame Embedding for these domains')]");
		context.utils().adjustTextareaField(30, "//textarea[@id='allowedDomains']");
		if (iframeOption.isSelected()) {
			message+="'Allow iFrame Embedding for these domains' is enabled";
			context.utils().createBorder(
					"//label[input[@name='frameEmbedding' and contains(@title, 'Allow iFrame Embedding for these domains')]]",
					true);
		} else {
			reasons.add("'Allow iFrame Embedding for these domains' is unchecked but should be enable");
			context.utils().createBorder(
					"//label[input[@name='frameEmbedding' and contains(@title, 'Allow iFrame Embedding for these domains')]]",
					false);
//			status = 0;
		}
		context.utils().sleep(1);
		screenshots.add(context.screenshot().captureScreenshot("SP-3-IFRAME-",context.driver()));
		msgs.put(message, screenshots);
		
//		appendDataToFile(section, status, message, reason);
//		utils.manageContents(section, status, messages, reasons, 1);
		return flag;
	}
}
