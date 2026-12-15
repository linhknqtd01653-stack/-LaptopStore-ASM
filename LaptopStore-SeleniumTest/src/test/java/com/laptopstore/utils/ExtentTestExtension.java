package com.laptopstore.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.laptopstore.base.BaseTest;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.WebDriver;

import java.util.Optional;

/**
 * JUnit 5 Extension ghi log kết quả từng test vào ExtentReports và chụp màn hình khi có lỗi
 * trước khi @AfterEach đóng trình duyệt.
 */
public class ExtentTestExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback, AfterAllCallback {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        String className = context.getRequiredTestClass().getSimpleName();
        String testName = context.getDisplayName();
        ExtentTest extentTest = ExtentManager.getInstance().createTest(className + " :: " + testName);
        context.getTags().forEach(extentTest::assignCategory);
        CURRENT_TEST.set(extentTest);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }
        Optional<Throwable> exception = context.getExecutionException();
        if (exception.isPresent()) {
            Throwable err = exception.get();
            WebDriver driver = BaseTest.getActiveDriver();
            String relativeImg = ScreenshotUtil.captureScreenshot(driver, context.getRequiredTestMethod().getName());
            if (relativeImg != null) {
                extentTest.log(Status.FAIL, err,
                        MediaEntityBuilder.createScreenCaptureFromPath(relativeImg).build());
            } else {
                extentTest.fail(err);
            }
        } else {
            extentTest.pass("Test case đã thực thi thành công.");
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void afterAll(ExtensionContext context) {
        ExtentManager.flushReports();
    }
}
