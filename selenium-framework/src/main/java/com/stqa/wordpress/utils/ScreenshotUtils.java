package com.stqa.wordpress.utils;

import com.stqa.wordpress.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures and organizes test evidence and failure screenshots.
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    /**
     * Captures a screenshot from the current WebDriver viewport (always switches
     * temporarily to defaultContent so the full page including outer dock is visible
     * if desired, or captures current viewport cleanly).
     */
    public static Path captureScreenshot(WebDriver driver, String subFolder, String testName) {
        if (driver == null) {
            LOG.warn("Cannot capture screenshot because WebDriver is null.");
            return null;
        }

        String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
        String fileName = safeName + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
        Path targetDir = Path.of(ConfigReader.get("screenshots.dir"), subFolder).normalize();

        try {
            Files.createDirectories(targetDir);
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destFile = targetDir.resolve(fileName);
            Files.copy(srcFile.toPath(), destFile, StandardCopyOption.REPLACE_EXISTING);
            LOG.info("Screenshot saved: {}", destFile.toAbsolutePath());
            return destFile.toAbsolutePath();
        } catch (IOException | RuntimeException e) {
            LOG.error("Failed to capture screenshot for {}: {}", testName, e.getMessage());
            return null;
        }
    }
}
