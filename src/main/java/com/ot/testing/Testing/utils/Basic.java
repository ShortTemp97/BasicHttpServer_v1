package com.ot.testing.Testing.utils;

import java.awt.Robot;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

public class Basic {

	private JavascriptExecutor js = null;
	private WebDriver driver = null;

//	public Basic() {
//		driver = GlobalConfig.getInstance().getDriver();
//		js = GlobalConfig.getInstance().getJSExecutor();
//	}

	public Basic(WebDriver driver) {
		this.driver = driver;
		js = (JavascriptExecutor) driver;
	}

	/**
	 * case 0 -> 1500; <br/>
	 * case 1 -> 3000; <br/>
	 * case 2 -> 5000; <br/>
	 * case 3 -> 8000; <br/>
	 * case 4 ->12000; <br/>
	 * 
	 * @param sec
	 */
	public void sleep(int sec) {
		long sleep = switch (sec) {
		case 0 -> 1500;
		case 1 -> 3000;
		case 2 -> 5000;
		case 3 -> 8000;
		case 4 -> 12000;
		default -> throw new IllegalArgumentException("Unexpected value: " + sec);
		};
		try {
			Thread.sleep(sleep);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public void createBorder(String element, boolean isCorrect) {

		if (isCorrect) {
			js.executeScript(
					"arguments[0].style.border='2px solid rgb(34, 255, 0)';" + "arguments[0].style.padding='5px'",
					driver.findElement(By.xpath(element)));
		} else {
			js.executeScript(
					"arguments[0].style.border='2px solid rgb(249, 0, 0)';" + "arguments[0].style.padding='5px'",
					driver.findElement(By.xpath(element)));
		}

	}

	public void createBorderForTD(String element, boolean isCorrect) {
		if (isCorrect) {
			js.executeScript(
					"arguments[0].style.outline = '2px solid rgb(34, 255, 0)';" + "arguments[0].style.padding='5px'",
					driver.findElement(By.xpath(element)));
		} else {
			js.executeScript(
					"arguments[0].style.outline = '2px solid rgb(249, 0, 0)';" + "arguments[0].style.padding='5px'",
					driver.findElement(By.xpath(element)));
		}
	}

	public void scrollIntoView(String element) {
		WebElement webElement = awaitedWebElement(element);
		js.executeScript("arguments[0].scrollIntoView(true);", webElement);
	}

	public void adjustTextareaField(int rowsSize, String path) {
		String jscript = "let el = arguments[0];" + "el.setAttribute('rows', " + rowsSize + ");"
				+ "el.style.setProperty('height', '" + (rowsSize * 10) + "px', 'important');";
		js.executeScript(jscript, driver.findElement(By.xpath(path)));

	}

//  To determine that Validation is headless or not
	public boolean validateExecutionMode() {

		String userAgent = js.executeScript("return navigator.userAgent;").toString();
		return userAgent.toLowerCase().contains("headless") ? true : false;
	}

	/**
	 * It calls explicitWait() to get a FluentWait object.
	 * 
	 * Then it uses that wait to wait until the element located by the XPath is
	 * visible (visibilityOfElementLocated).
	 * 
	 * Once the element becomes visible, it returns the WebElement.
	 * 
	 * @param xPath
	 * @return
	 */
	public WebElement awaitedWebElement(String xPath) {
		FluentWait<WebDriver> wait = explicitWait();
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xPath)));
	}

	public List<WebElement> awaitedWebElements(String xPath) {
		FluentWait<WebDriver> wait = explicitWait();
		return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath(xPath)));
	}

	public WebElement awaitedWebElement(String xPath, int checkEverySec, int maxdurationSec) {
		FluentWait<WebDriver> wait = explicitWait(checkEverySec, maxdurationSec);
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xPath)));
	}

	public WebElement waitForElementToBeClickable(String xPath) {
		FluentWait<WebDriver> wait = explicitWait();
		return wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xPath)));
	}

	/**
	 * Customizable timeout: It waits up to 60 seconds for a condition to be met.
	 * 
	 * Polling interval: It checks for the condition every 500 milliseconds.
	 * 
	 * Exception handling: It ignores ElementNotInteractableException during the
	 * waiting period.
	 * 
	 * Flexible conditions: You can apply any function or ExpectedConditions with
	 * it.
	 * 
	 * @return
	 */
	public FluentWait<WebDriver> explicitWait() {

		return new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(60))
				.pollingEvery(Duration.ofMillis(500)).ignoring(ElementNotInteractableException.class);
	}

	public FluentWait<WebDriver> explicitWait(int checkEverySec, int maxdurationSec) {

		return new FluentWait<WebDriver>(driver).withTimeout(Duration.ofSeconds(maxdurationSec))
				.pollingEvery(Duration.ofSeconds(checkEverySec)).ignoring(ElementNotInteractableException.class);
	}

//	public void manageContents(String section, int status, List<String> messages, List<String> reasons, int sleepVal) {
//		FileOutput file = new FileOutput();
////		messages.forEach(System.out::println);
//		file.appendDataToOutputFile(section, status, messages, reasons);
//		sleep(sleepVal);
//	}

	public void preventScreenSleep() {
		int min = 500; // Minimum value (inclusive)
		int max = 700; // Maximum value (inclusive)

		int xAxis = (int) (Math.random() * (max - min + 1) + min);
		int yAxis = (int) (Math.random() * (max - min + 1) + min);

		preventScreenSleep(xAxis, yAxis);

	}

	public void preventScreenSleep(int x, int y) {
		try {
			Robot robot = new Robot();
			robot.mouseMove(x, y);

			Thread.sleep(10000);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Format: Year-Month-Date</b> <b>2034-03-23</b>
	 * 
	 * @param dateToValidate
	 * @return
	 */
	public String[] compareDateDifference(String dateToValidate) {
		String[] results=new String[2];
		LocalDate targetDate = LocalDate.parse(dateToValidate);
		LocalDate today = LocalDate.now();

		Period period = Period.between(today, targetDate);
		int years = period.getYears();
		int months = period.getMonths();
		int days = period.getDays();
		if(years<1) {
			results[0]="FAIL";
		}else {
			results[0]="SUCCESS";
		}
		results[1]="Difference: " + years + " years, " + months + " months, " + days + " days";
		return results;
	}

}

//TODO
//long currentWindowSize = driver.manage().window().getSize().getHeight();
//long windowHeight = (long) js.executeScript("return document.body.scrollHeight");
//System.out.println(currentWindowSize);
//System.out.println(windowHeight);
