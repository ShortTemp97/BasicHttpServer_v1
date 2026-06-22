package com.ot.testing.Testing.sc;

import java.io.File;

import org.openqa.selenium.WebDriver;

@FunctionalInterface
public interface Screenshot {
	File captureScreenshot(String screenshotName, WebDriver driver);
}
