package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Base Page Object containing shared Selenium interactions, explicit waits,
 * and nested iframe switching helpers for WordPress Playground.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log = LogManager.getLogger(getClass());

    protected static final By PLAYGROUND_VIEWPORT_FRAME = By.cssSelector("iframe.playground-viewport");
    protected static final By WORDPRESS_SITE_FRAME = By.cssSelector("iframe#wp");
    protected static final By DOCK_URL_INPUT = By.cssSelector("input[name='url'][role='combobox']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected WebElement waitForVisible(By locator) {
        return WaitUtils.waitForVisible(driver, locator);
    }

    protected WebElement waitForClickable(By locator) {
        return WaitUtils.waitForClickable(driver, locator);
    }

    protected void click(By locator) {
        WebElement el = waitForClickable(locator);
        scrollIntoView(el);
        el.click();
    }

    protected void jsClick(By locator) {
        WebElement el = waitForVisible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void clearAndType(By locator, String text) {
        WebElement el = waitForVisible(locator);
        scrollIntoView(el);
        el.click();
        Keys modifier = isMac() ? Keys.COMMAND : Keys.CONTROL;
        el.sendKeys(Keys.chord(modifier, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected String getValue(By locator) {
        String val = waitForVisible(locator).getAttribute("value");
        return val == null ? "" : val.trim();
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    protected boolean isMac() {
        String os = System.getProperty("os.name", "").toLowerCase();
        return os.contains("mac") || Platform.getCurrent().is(Platform.MAC);
    }

    /**
     * Switches from any nested iframe back to the top-level Playground shell document,
     * then into iframe.playground-viewport -> iframe#wp.
     */
    public void switchToWordPressFrame() {
        int timeout = ConfigReader.getInt("explicit.wait.seconds");
        driver.switchTo().defaultContent();
        WaitUtils.waitForFrameAndSwitch(driver, PLAYGROUND_VIEWPORT_FRAME, timeout);
        WaitUtils.waitForFrameAndSwitch(driver, WORDPRESS_SITE_FRAME, timeout);
    }

    /**
     * Switches back to the outer Playground shell (top-level document).
     */
    public void switchToShell() {
        driver.switchTo().defaultContent();
    }
}
