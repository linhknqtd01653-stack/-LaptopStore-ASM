# Minh chứng Sử dụng AI (Y6) – Viết Page Object & Test Script (Code AI vs Code Cuối)

## 1. Prompt đã sử dụng

```text
Hãy xây dựng kiến trúc Page Object Model (POM) và các kịch bản kiểm thử tự động Selenium WebDriver + JUnit 5 cho dự án LaptopStore-SeleniumTest kiểm thử trực tiếp website Laptop Store (Register, Login, Admin CRUD, Cart).

Yêu cầu:
- Sử dụng PageFactory / WebDriverWait (không lạm dụng Thread.sleep).
- Mỗi trang là một Page Object riêng (LoginPage, RegisterPage, AdminProductPage, HomePage, ProductPage, CartPage).
- Có cơ chế reset trạng thái LocalStorage giữa các test để chạy độc lập.
- Tự động chụp ảnh màn hình khi test thất bại và ghi vào ExtentReports.
```

---

## 2. So sánh Code AI Sinh Ban đầu vs Code Cuối cùng

### Điểm thay đổi 1: Cơ chế chụp ảnh màn hình khi Fail (`TestWatcher` vs `AfterTestExecutionCallback`)
- **Code AI đề xuất ban đầu:** Sử dụng JUnit 5 `TestWatcher.testFailed(ExtensionContext, Throwable)` kết hợp với `@AfterEach` gọi `driver.quit()` trong `BaseTest`.
- **Vấn đề phát hiện khi thiết kế/kiểm thử:** Trong vòng đời thực thi của JUnit 5, `@AfterEach` chạy **trước** `TestWatcher.testFailed()`. Nếu `driver.quit()` đóng trình duyệt ở `@AfterEach`, thì khi `testFailed()` chạy để gọi `((TakesScreenshot) driver).getScreenshotAs(...)`, `WebDriver` đã bị hủy (`Session ID is null`) dẫn tới không chụp được ảnh lỗi!
- **Code cuối cùng (`ExtentTestExtension.java`):**
  - Triển khai `BeforeTestExecutionCallback`, `AfterTestExecutionCallback`, `AfterAllCallback`.
  - Trong `afterTestExecution(ExtensionContext context)` (chạy **trước** `@AfterEach` của `BaseTest`), kiểm tra `context.getExecutionException().isPresent()`. Khi có lỗi, gọi `ScreenshotUtil.captureScreenshot(BaseTest.getActiveDriver(), ...)` và đính kèm ảnh trực tiếp vào ExtentReports rồi mới để `@AfterEach` đóng trình duyệt.

### Điểm thay đổi 2: Đồng bộ nút Đăng xuất chuyển hướng và `PageFactory` (`BasePage.java`)
- **Code AI sinh ban đầu:**
```java
public void logoutIfPresent() {
    driver.findElement(By.id("btn-logout")).click();
}
```
- **Vấn đề tiềm ẩn:** Sau khi click `#btn-logout`, JavaScript gán `window.location.href = "login.html"`. Nếu test (`LOG-07` trong `LoginTest`) lập tức thao tác với `LoginPage` trên trang mới trong khi trình duyệt chưa hoàn tất chuyển trang, có thể gặp lỗi `NoSuchElementException` hoặc `StaleElementReferenceException`.
- **Code cuối cùng (`BasePage.java`):**
```java
public void logoutIfPresent() {
    By logoutBtn = By.id("btn-logout");
    wait.until(ExpectedConditions.elementToBeClickable(logoutBtn)).click();
    wait.until(ExpectedConditions.urlContains("login.html"));
}
```

### Điểm thay đổi 3: Khởi động HTTP Server tĩnh tự động & Thư mục làm việc Surefire (`BaseTest.java` & `pom.xml`)
- **Code AI sinh ban đầu:** Ghi cứng URL `http://localhost:8080`, bắt buộc người chạy phải tự bật HTTP server bằng tay trước khi chạy Maven.
- **Code cuối cùng:**
  - Nếu truyền `-Dbase.url=http://127.0.0.1:8080` (như trong GitHub Actions) thì dùng URL đó.
  - Nếu chạy độc lập từ IDE hoặc Maven local mà chưa truyền `-Dbase.url`, `BaseTest` tự mở `com.sun.net.httpserver.HttpServer` tích hợp sẵn của JDK 17 trên một cổng động rảnh (`port = 0`) trỏ vào `../Website`, giúp bộ test chạy thành công 100% chỉ với lệnh `mvn test`.
  - Bổ sung `<workingDirectory>${project.basedir}</workingDirectory>` và khai báo `<properties>` rỗng cho `base.url`, `website.dir`, `report.dir` trong `pom.xml` để tránh lỗi đường dẫn tương đối khi chạy `mvn -f ...` từ thư mục khác.

### Điểm thay đổi 4: Tắt HTML5 Native Validation trên Website (`register.html`, `login.html`, `admin.html`)
- **Code AI sinh ban đầu:** Dùng `<input type="email" required>` không có `novalidate`.
- **Vấn đề:** Khi test case bỏ trống hoặc nhập email sai định dạng, trình duyệt Chrome chặn submit bằng tooltip nội bộ của HTML5 nên khối `#register-alert` / `#login-alert` không hiển thị cho Selenium kiểm tra.
- **Code cuối cùng:** Thêm thuộc tính `novalidate` vào các `<form>` để toàn bộ quy tắc kiểm tra chạy qua `validation.js` và hiển thị thông báo nhất quán trên DOM (`#register-alert`, `#login-alert`, `#admin-alert`).
