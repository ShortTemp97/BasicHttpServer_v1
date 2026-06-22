package com.ot.testing.Testing.sc;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class DefaultScreenshot implements Screenshot {

	@Override
	public File captureScreenshot(String screenshotName, WebDriver driver) {
		String filePath = "C:\\Users\\mabrar\\Documents\\abc";

		File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
		File destination = new File(filePath + "\\" + screenshotName + "" + System.currentTimeMillis() + ".jpeg");

		try {
//			we need io.commons utility in pom.xml
			FileUtils.copyFile(screenshot, destination);
			screenshot.delete();
//			WordFileCreator wd=new WordFileCreator();
//			wd.addDataToWord(destination);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return destination;
	}

}
