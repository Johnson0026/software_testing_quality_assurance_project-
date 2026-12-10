package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the outer WordPress Playground shell and bottom tools dock,
 * responsible for booting the WASM sandbox and switching into the nested WordPress iframe.
 */
public class PlaygroundShellPage extends BasePage {

    private static final By DOCK_NAV = By.cssSelector("nav[aria-label='Playground tools']");
    private static final By ADMIN_BAR = By.id("wpadminbar");
    private static final By ADMIN_BAR_SITE_NAME = By.cssSelector("#wp-admin-bar-site-name > a");
    private static final By ADMIN_BAR_ACCOUNT = By.id("wp-admin-bar-my-account");
    private static final By WELCOME_SITE_TITLE = By.cssSelector(".wp-block-site-title, h1");

    public PlaygroundShellPage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        log.info("Opening WordPress Playground URL: {}", url);
        driver.get(url);
        waitForSandboxBoot();
    }

    /**
     * Waits for the outer Playground dock URL input to become enabled (signaling
     * PHP/WASM boot completion), then switches into the nested WordPress iframe
     * and waits for the WordPress toolbar/DOM to settle.
     */
    public void waitForSandboxBoot() {
        int bootTimeout = ConfigReader.getInt("boot.timeout.seconds");
        driver.switchTo().defaultContent();
        WaitUtils.waitForVisible(driver, PLAYGROUND_VIEWPORT_FRAME, bootTimeout);

        log.info("Waiting for WordPress Playground WASM boot to complete (timeout={}s)...", bootTimeout);
        WaitUtils.getWait(driver, bootTimeout).until(d -> {
            try {
                WebElement urlInput = d.findElement(DOCK_URL_INPUT);
                return urlInput.isDisplayed() && urlInput.isEnabled();
            } catch (Exception e) {
                return false;
            }
        });

        driver.switchTo().defaultContent();
        WaitUtils.waitForFrameAndSwitch(driver, PLAYGROUND_VIEWPORT_FRAME, bootTimeout);
        WaitUtils.getWait(driver, bootTimeout).until(d -> {
            try {
                String src = d.findElement(WORDPRESS_SITE_FRAME).getAttribute("src");
                return src != null && src.contains("wpsandbox.wordpress.net");
            } catch (Exception e) {
                return false;
            }
        });

        WaitUtils.waitForFrameAndSwitch(driver, WORDPRESS_SITE_FRAME, bootTimeout);
        WaitUtils.waitForDocumentReady(driver, bootTimeout);
        WaitUtils.waitForVisible(driver, ADMIN_BAR, bootTimeout);
        log.info("WordPress Playground booted and inner WordPress iframe is ready.");
    }

    public boolean isDockVisible() {
        switchToShell();
        boolean visible = WaitUtils.isElementPresent(driver, DOCK_NAV, 10);
        switchToWordPressFrame();
        return visible;
    }

    public String getDockUrlPath() {
        switchToShell();
        String path = getValue(DOCK_URL_INPUT);
        switchToWordPressFrame();
        return path;
    }

    public String getSandboxIframeSrc() {
        switchToShell();
        WaitUtils.waitForFrameAndSwitch(driver, PLAYGROUND_VIEWPORT_FRAME, 15);
        String src = WaitUtils.waitForPresence(driver, WORDPRESS_SITE_FRAME).getAttribute("src");
        switchToWordPressFrame();
        return src == null ? "" : src;
    }

    /**
     * Uses the Playground dock URL combobox to navigate directly inside the WordPress sandbox.
     */
    public void navigateToWordPressPath(String wpPath) {
        log.info("Navigating inside WordPress Playground via dock URL bar to: {}", wpPath);
        switchToShell();
        WebElement urlInput = waitForClickable(DOCK_URL_INPUT);
        urlInput.click();
        Keys modifier = isMac() ? Keys.COMMAND : Keys.CONTROL;
        urlInput.sendKeys(Keys.chord(modifier, "a"));
        urlInput.sendKeys(Keys.BACK_SPACE);
        urlInput.sendKeys(wpPath);
        urlInput.sendKeys(Keys.ENTER);

        int waitSec = ConfigReader.getInt("explicit.wait.seconds");
        String expectedFragment = wpPath.contains("?") ? wpPath.substring(0, wpPath.indexOf('?')) : wpPath;
        WaitUtils.getWait(driver, waitSec).until(d -> {
            String current = d.findElement(DOCK_URL_INPUT).getAttribute("value");
            return current != null && current.contains(expectedFragment);
        });

        switchToWordPressFrame();
        WaitUtils.waitForDocumentReady(driver, waitSec);
        WaitUtils.waitForVisible(driver, ADMIN_BAR, waitSec);
    }

    public String getAdminBarUserGreeting() {
        switchToWordPressFrame();
        return getText(ADMIN_BAR_ACCOUNT);
    }

    public String getFrontendContentSummary() {
        switchToWordPressFrame();
        return getText(WELCOME_SITE_TITLE);
    }

    public DashboardPage clickAdminSiteLink() {
        switchToWordPressFrame();
        log.info("Clicking WordPress Admin bar site link to enter wp-admin...");
        click(ADMIN_BAR_SITE_NAME);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new DashboardPage(driver);
    }
}
