package com.laptopstore.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.nio.file.Paths;

/**
 * Quản lý khởi tạo và xuất báo cáo ExtentReports HTML.
 */
public final class ExtentManager {

    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String reportDir = resolveReportDir();
            File dir = new File(reportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String reportPath = Paths.get(reportDir, "Selenium-ExtentReport.html").toString();
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Laptop Store - Selenium Test Report");
            spark.config().setReportName("Kết quả Kiểm thử Tự động UI (Selenium + JUnit 5)");
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Dự án", "Laptop Store ASM");
            extent.setSystemInfo("Framework", "Selenium WebDriver 4 + JUnit 5 + POM");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    public static String resolveReportDir() {
        String custom = System.getProperty("report.dir");
        if (custom != null && !custom.isBlank()) {
            return custom;
        }
        return Paths.get("..", "Reports").toAbsolutePath().normalize().toString();
    }

    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }
}
