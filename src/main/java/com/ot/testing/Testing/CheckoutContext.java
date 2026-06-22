package com.ot.testing.Testing;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import com.ot.testing.Testing.sc.Screenshot;
import com.ot.testing.Testing.utils.Basic;

public record CheckoutContext(
        WebDriver driver,
        Basic utils,
        JavascriptExecutor js,
        Screenshot screenshot
) {}
