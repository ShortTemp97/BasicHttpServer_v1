package com.ot.testing.Testing.check;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.CheckoutContext;

public class Login {
	public static final String usernameField = "//input[@type='text' and @id='otds_username']";
	public static final String passwordField = "//input[@type='password' and @id='otds_password']";
	public static final String loginButton = "//div/input[@id='loginbutton' or @type='submit'] | //div/button[@id='loginbutton']";
	public static final String homeLogo = "(//a[@href='/cs/cs.exe?func=Enterprise.Home'] | //a[@href='/cs/cs?func=Enterprise.Home'])";

	public static boolean login(String url, String username, String password, CheckoutContext context) {
		Logger LOG=LoggerFactory.getLogger(Login.class);
		 boolean flag = false; // default false. Set true only on success.
		 
	        try {
	            LOG.info("Navigating to URL: {}", url);
	            context.driver().navigate().to(url);

	            // Wait for the username field to be visible and enter the username
	            WebElement usernameElement = context.utils().awaitedWebElement(usernameField, 5, 60);
	            usernameElement.sendKeys(username);

	            // Wait for the password field to be visible and enter the password
	            WebElement passwordElement = context.utils().awaitedWebElement(passwordField, 5, 60);
	            passwordElement.sendKeys(password);

	            // Wait for the login button to be clickable and click it
	            WebElement loginButtonElement = context.utils().waitForElementToBeClickable(loginButton);
	            loginButtonElement.click();

	            // Wait for the home logo to appear, indicating a successful login
	            WebElement logoElement = context.utils().awaitedWebElement(homeLogo, 5, 60);

	            if (logoElement != null && logoElement.isDisplayed()) {
	                LOG.info("Home logo detected for URL: {}", url);
	                flag = true;
	            } else {
	                LOG.warn("Home logo not displayed after login attempt for URL: {}", url);
	                flag = false;
	            }
	        } catch (TimeoutException te) {
	            LOG.warn("Timeout while attempting login at URL {} : {}", url, te.getMessage());
	            flag = false;
	        } catch (Exception e) {
	            // Log unexpected exceptions to help debugging. Return false so caller can attempt fallback.
	            LOG.error("Exception during login attempt at URL {} : {}", url, e.getMessage(), e);
	            return flag = false;
	        }
	        context.screenshot().captureScreenshot("LOGIN-", context.driver());
	        return flag;
	}
}
