package com.laptopstore.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tiện ích chụp ảnh màn hình trình duyệt khi test thất bại.
 */
public final class ScreenshotUtil {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            String sanitized = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = sanitized + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
            Path screenshotDir = Paths.get(ExtentManager.resolveReportDir(), "screenshots");
            Files.createDirectories(screenshotDir);

            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destination = screenshotDir.resolve(fileName);
            Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            System.err.println("Không thể chụp ảnh màn hình: " + e.getMessage());
            return null;
        }
    }
}
