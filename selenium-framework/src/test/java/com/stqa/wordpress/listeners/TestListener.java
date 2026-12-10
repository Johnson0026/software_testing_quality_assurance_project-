package com.stqa.wordpress.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.stqa.wordpress.config.DriverManager;
import com.stqa.wordpress.utils.ExtentReportManager;
import com.stqa.wordpress.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;

/**
 * TestNG listener integrating Log4j2 logging, failure screenshot capture,
 * and Extent Reports test lifecycle reporting.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        LOG.info("=== Test Suite Started: {} ===", context.getName());
        ExtentReportManager.getExtentReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        LOG.info(">>> Starting Test: {} - {}", testName, description);
        ExtentReportManager.createTest(testName, description != null ? description : "");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LOG.info("<<< PASSED: {}", testName);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test execution completed successfully.");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable error = result.getThrowable();
        LOG.error("<<< FAILED: {} | Reason: {}", testName, error != null ? error.getMessage() : "Unknown", error);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.FAIL, error);
            try {
                WebDriver driver = DriverManager.getDriver();
                Path screenshot = ScreenshotUtils.captureScreenshot(driver, "failures", testName + "_FAIL");
                if (screenshot != null) {
                    String relPath = ExtentReportManager.toReportRelativePath(screenshot);
                    test.fail("Failure Screenshot:",
                            MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
                }
            } catch (Exception e) {
                LOG.warn("Could not capture failure screenshot for {}: {}", testName, e.getMessage());
            }
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LOG.warn("<<< SKIPPED: {}", testName);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable());
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("=== Test Suite Finished: {} (Passed={}, Failed={}, Skipped={}) ===",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
        ExtentReportManager.flushReports();
    }
}
