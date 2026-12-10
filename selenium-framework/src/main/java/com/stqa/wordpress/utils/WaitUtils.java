package com.stqa.wordpress.utils;

import com.stqa.wordpress.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Reusable explicit wait helpers for Selenium tests.
 */
public final class WaitUtils {

    private WaitUtils() {
    }

    public static WebDriverWait getWait(WebDriver driver) {
        return getWait(driver, ConfigReader.getInt("explicit.wait.seconds"));
    }

    public static WebDriverWait getWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return getWait(driver).ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(WebDriver driver, By locator, int timeoutSeconds) {
        return getWait(driver, timeoutSeconds).ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return getWait(driver).ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static void waitForFrameAndSwitch(WebDriver driver, By frameLocator, int timeoutSeconds) {
        getWait(driver, timeoutSeconds).until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    public static void waitForDocumentReady(WebDriver driver, int timeoutSeconds) {
        getWait(driver, timeoutSeconds).until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    public static boolean isElementPresent(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            waitForVisible(driver, locator, timeoutSeconds);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
