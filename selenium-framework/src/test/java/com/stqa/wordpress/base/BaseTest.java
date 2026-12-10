package com.stqa.wordpress.base;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.config.DriverManager;
import com.stqa.wordpress.pages.PlaygroundShellPage;
import com.stqa.wordpress.utils.ExtentReportManager;
import com.stqa.wordpress.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Path;

/**
 * Base TestNG test class managing WebDriver setup/teardown and shared test helpers.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected WebDriver driver;
    protected PlaygroundShellPage shellPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        shellPage = new PlaygroundShellPage(driver);
    }

    protected void logStep(String message) {
        log.info(message);
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().info(message);
        }
    }

    protected void captureEvidence(String label) {
        Path path = ScreenshotUtils.captureScreenshot(driver, "evidence", label);
        if (path != null && ExtentReportManager.getTest() != null) {
            String relPath = ExtentReportManager.toReportRelativePath(path);
            ExtentReportManager.getTest().info(
                    "Evidence screenshot: " + label,
                    MediaEntityBuilder.createScreenCaptureFromPath(relPath).build()
            );
        }
    }

    protected String getBaseUrl() {
        return ConfigReader.get("base.url");
    }

    protected String getAdminUrl() {
        return ConfigReader.get("admin.url");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
