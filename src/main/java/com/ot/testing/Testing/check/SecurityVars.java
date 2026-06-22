package com.ot.testing.Testing.check;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.CheckoutContext;

public class SecurityVars {

		private static Logger LOG = LoggerFactory.getLogger(SecurityVars.class);

		private static final String unorderList = "//ul[@id= 'available_tests']";
		private static final String allItemsList = "//ul[@id= 'available_tests']/li";
		private static final String addAllButton = "//button[@id= 'available_tests-addAll']";
		private static final String performHealthCheckButton = "//button[@id= 'PerformSystemHealthTest']";
		
		private static final String messageContainers="(//div[contains(@class,'cs-form-container cs-form-message-container')])";
		private static final String healthCheckStart = "//div[@id='liveTestStatus']/div";
		private static final String healthCheckSteps = "(//div[@id= 'liveTestStatus']/div/div/div/div[@class='cardMessage']/p)";
//		private static final String inValidFunctionPage = "//p[contains(text(),'Invalid function') and contains(text(),'syshealthtest.RunTest')]";

		public static void validate(CheckoutContext context, String... urls) {

			Map<String, List<File>> msgs = new HashMap<String, List<File>>();
			List<String> reasons = new ArrayList<String>();

			int status = -1;
			try {
				status = runhc(context, urls[0], reasons, msgs);
			} catch (Exception e) {

				if (e.getMessage().contains("ERR_NAME_NOT_RESOLVED")) {
					reasons.add("DNS resolution failed for: \"" + urls[0] + "\"");
				} else {
					reasons.add("Unknown error for URL: \"" + urls[0] + "\"");
				}
			}
			reasons.forEach(System.out::println);
			msgs.forEach((key, files) -> {
			    System.out.println("Key: " + key);
			    files.forEach(file -> System.out.println("  File: " + file.getName()));
			});
			
//			return new CheckResults("System Health Checks", status, reasons, msgs);
		}

		static int runhc(CheckoutContext context, String url, List<String> reasons, Map<String, List<File>> msgs) {

			String message = "";
			List<File> screenshots = new LinkedList<File>();
			int countOfHc = 0;
			int status = -1;
			long fullHeight = context.driver().manage().window().getSize().getHeight();

			try {
				context.driver().navigate().to(url);

				WebElement unorderListEle = context.utils().awaitedWebElement(unorderList);

				if (unorderListEle.isDisplayed()) {
					List<WebElement> itemsList = unorderListEle.findElements(By.xpath(allItemsList));

					WebElement addAllButtonEle = context.driver().findElement(By.xpath(addAllButton));

					// Start the performance test by clicking on its button
					WebElement performHealthCheckButtonEle = context.driver()
							.findElement(By.xpath(performHealthCheckButton));

					if (itemsList.size() <= 0) {
						performHealthCheckButtonEle.click();

					} else {
						addAllButtonEle.click();
						performHealthCheckButtonEle.click();

					}

					WebElement healthCheckStartEle = context.utils().awaitedWebElement(healthCheckStart);
					List<WebElement> healthCheckStepsCountElements = healthCheckStartEle
							.findElements(By.xpath(messageContainers));

					if (fullHeight < 1200) {
						screenshots.add(context.screenshot().captureScreenshot("HealthCheck-1-",context.driver()));
						context.js().executeScript("window.scrollBy(0,520)");
					}
					countOfHc = healthCheckStepsCountElements.size();
					LOG.info("Number of health checks to validate: " + countOfHc);
					for (int i = 1; i <= countOfHc; i++) {
						check(context, i, reasons, msgs);
					}

				}

			} catch (Exception e) {
				LOG.error(e.getMessage());
				e.printStackTrace();
			} finally {
				screenshots.add(context.screenshot().captureScreenshot("health-check-2-",context.driver()));
				if (reasons.isEmpty()) {
					status = 1;
					message += "No errors at System Health Check";
				} else {
					message += "System health check failed";
				}
				msgs.put(message, screenshots);
			}
			return status;

		}



		static void check(CheckoutContext context,int index, List<String> reasons, Map<String, List<File>> msgs) {
//			String statusMessage = "(//div[@id= 'liveTestStatus']/div/div/div[contains(@class,'message-success')])["
//					+ index + "]";
			String healthCheckStep = messageContainers+"[" + index + "]";
			String hcStatus = "(//div[contains(@class,'cs-form-message') and contains(@class, 'success') or contains(@class,'error')])["
					+ index + "]";
			
			try {
				WebElement healthCheckStepEle = context.driver().findElement(By.xpath(healthCheckStep));

				WebElement hcStatusEle = context.utils().awaitedWebElement(hcStatus);

				if (hcStatusEle.getDomAttribute("class").contains("success")) {
					LOG.info("----> Passed : " + healthCheckStepEle.getText());

				} else if (hcStatusEle.getDomAttribute("class").contains("error")) {
					LOG.warn("----> Failed : " + healthCheckStepEle.getText());
					reasons.add("Check failed at "+healthCheckStepEle.getText());

				}
			}catch (StaleElementReferenceException e) {
				LOG.warn("Stale element detected at index {}. Retrying once...", index);
				check(context, index, reasons, msgs); // single retry
			}
			catch (Exception e) {
				LOG.error(e.getMessage());
				e.printStackTrace();
			}
		}
	}

