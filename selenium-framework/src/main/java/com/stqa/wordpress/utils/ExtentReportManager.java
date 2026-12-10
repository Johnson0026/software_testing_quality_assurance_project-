package com.stqa.wordpress.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.stqa.wordpress.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Manages the Extent Reports singleton lifecycle and per-test ExtentTest instances.
 */
public final class ExtentReportManager {

    private static final Logger LOG = LogManager.getLogger(ExtentReportManager.class);
    private static final ThreadLocal<ExtentTest> TEST_THREAD = new ThreadLocal<>();
    private static ExtentReports extentReports;
    private static Path reportPath;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtentReports() {
        if (extentReports == null) {
            Path reportDir = Path.of(ConfigReader.get("extent.report.dir")).normalize();
            try {
                Files.createDirectories(reportDir);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot create Extent report directory: " + reportDir, e);
            }

            reportPath = reportDir.resolve("WordPress_Playground_ExtentReport.html").toAbsolutePath();
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toFile());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("WordPress Playground - STQA Test Report");
            spark.config().setReportName("WordPress Playground CMS Automation Execution Report");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("Project", "WordPress Playground - CMS Testing Automation");
            extentReports.setSystemInfo("AUT URL", ConfigReader.get("base.url"));
            extentReports.setSystemInfo("Browser", ConfigReader.get("browser"));
            extentReports.setSystemInfo("Headless", ConfigReader.get("headless"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));

            LOG.info("Extent Reports configured at {}", reportPath);
        }
        return extentReports;
    }

    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getExtentReports().createTest(testName, description);
        TEST_THREAD.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST_THREAD.get();
    }

    public static void removeTest() {
        TEST_THREAD.remove();
    }

    public static String toReportRelativePath(Path screenshotAbsPath) {
        if (screenshotAbsPath == null || reportPath == null) {
            return null;
        }
        return reportPath.getParent().relativize(screenshotAbsPath).toString().replace("\\", "/");
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            LOG.info("Extent Report flushed to {}", reportPath);
        }
    }
}
