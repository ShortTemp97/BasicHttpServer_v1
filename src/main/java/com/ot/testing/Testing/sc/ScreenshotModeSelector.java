package com.ot.testing.Testing.sc;

public class ScreenshotModeSelector {
	
	public static Screenshot selectMode(String mode) {
		return switch (mode) {
		case "FULL" -> new FullScreenshot();
		case "DEFAULT" -> new DefaultScreenshot();
		default -> new FullScreenshot();
		};
	}
}
