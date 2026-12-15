# Minh chứng Sử dụng AI (Y6) – Xử lý Lỗi & Debug Thực tế

Tài liệu này ghi nhận trung thực các lỗi thực tế phát sinh trong quá trình xây dựng và chạy kiểm thử tự động dự án `LaptopStore-ASM`, cùng stack trace gốc, quá trình phân tích cùng AI, cách khắc phục và kết quả xác minh sau khi sửa.

---

## Lỗi 1: `ModelParseException` khi chạy Maven `LaptopStore-SeleniumTest`

### 1.1. Log lỗi gốc
```text
[FATAL] Non-parseable POM C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM\LaptopStore-SeleniumTest\pom.xml:
duplicated attributes xmlns and xmlns (position: START_DOCUMENT seen ...apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">... @4:109)
[ERROR] Non-parseable POM ... duplicated attributes xmlns and xmlns
```

### 1.2. Prompt yêu cầu AI phân tích
```text
Khi chạy `mvn clean test` cho LaptopStore-SeleniumTest, Maven báo lỗi `ModelParseException: duplicated attributes xmlns and xmlns` ở dòng 4 của pom.xml. Hãy chỉ ra nguyên nhân và cách sửa chính xác.
```

### 1.3. Nguyên nhân & Cách khắc phục
- **Nguyên nhân:** Dòng 2 trong `LaptopStore-SeleniumTest/pom.xml` khai báo nhầm `xmlns="http://www.w3.org/4001/XMLSchema-instance"` (thiếu tiền tố `:xsi` và sai năm `4001` thay vì `2001`), dẫn tới thẻ `<project>` có hai thuộc tính `xmlns` trùng tên.
- **Cách khắc phục:** Sửa thành `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"`, đồng thời bổ sung khai báo `<properties>` rỗng cho `base.url`, `website.dir`, `report.dir` và `<workingDirectory>${project.basedir}</workingDirectory>` trong `maven-surefire-plugin`.
- **Kết quả sau sửa:** Maven đọc `pom.xml`, tải dependencies Selenium 4.27.0 + ExtentReports 5.1.2 và biên dịch 15 file Java thành công.

---

## Lỗi 2: `TimeoutException` ở `LoginTest.loginRedirectByRole` (Chrome 159 Headless)

### 2.1. Log lỗi & Stack Trace gốc
```text
[ERROR] com.laptopstore.tests.LoginTest.loginRedirectByRole -- Time elapsed: 11.92 s <<< ERROR!
org.openqa.selenium.TimeoutException:
Expected condition failed: waiting for url to contain "admin.html". Current url: "http://127.0.0.1:53958/login.html" (tried for 10 second(s) with 500 milliseconds interval)
Build info: version: '4.27.0', revision: 'd6e718d134'
Driver info: org.openqa.selenium.chrome.ChromeDriver
Capabilities {acceptInsecureCerts: false, browserName: chrome, browserVersion: 159.0.8154.59, ...}
Session ID: 2eacca8d4c52a75f8d4580f3b9601a11
	at org.openqa.selenium.support.ui.WebDriverWait.timeoutException(WebDriverWait.java:84)
	at org.openqa.selenium.support.ui.FluentWait.until(FluentWait.java:228)
	at com.laptopstore.pages.LoginPage.loginExpectingRedirect(LoginPage.java:37)
	at com.laptopstore.tests.LoginTest.loginRedirectByRole(LoginTest.java:107)
```

### 2.2. Minh chứng ảnh chụp màn hình tự động khi lỗi
Hệ thống `ExtentTestExtension` đã tự động chụp lại trạng thái màn hình trình duyệt ngay tại thời điểm lỗi (lưu trữ tại [debug_loginRedirectByRole_fail.png](file:///C:/Users/ENDLESS/.gemini/antigravity/scratch/LaptopStore-ASM/AI-Evidence/debug_loginRedirectByRole_fail.png)):
- Quan sát ảnh cho thấy ô **Tên đăng nhập hoặc Email** đã nhập `admin`, nhưng ô **Mật khẩu** lại đang có tiêu điểm (focus) và hoàn toàn trống rỗng, đồng thời không hiển thị banner lỗi `#login-alert`.

### 2.3. Quá trình chẩn đoán & Prompt phân tích cùng AI
```text
Test case `LoginTest.loginRedirectByRole` thất bại ở lần đăng nhập thứ 2 (đăng nhập Admin sau khi vừa đăng xuất tài khoản User trong cùng một phiên ChromeDriver). Ảnh chụp cho thấy ô mật khẩu bị trống dù đã gọi `type(passwordInput, "Admin@123")`. Hãy phân tích nguyên nhân và đề xuất hướng xử lý dứt điểm.
```

Khi bổ sung log kiểm tra giá trị input ngay trước khi click nút Đăng nhập trong `LoginPage.login()`, kết quả thu được:
```text
[DEBUG LoginPage] BEFORE CLICK URL=http://127.0.0.1:57777/login.html | idVal=user01@laptopstore.vn | pwdLen=9 | readyState=complete
[DEBUG LoginPage] AFTER CLICK URL=http://127.0.0.1:57777/index.html | idValNow=0
[DEBUG LoginPage] BEFORE CLICK URL=http://127.0.0.1:57777/login.html | idVal=admin | pwdLen=0 | readyState=complete
[DEBUG LoginPage] AFTER CLICK URL=http://127.0.0.1:57777/login.html | idValNow=1
```

### 2.4. Nguyên nhân gốc rễ
1. Ở lần đăng nhập đầu tiên (`user01@laptopstore.vn` / `User@1234`), trình duyệt Chrome 159 ghi nhận biểu mẫu mật khẩu trong profile phiên làm việc và kích hoạt **Chrome Password Manager / Autofill**. Khi quay lại `login.html` lần thứ hai trong cùng phiên `ChromeDriver`, cơ chế quản lý mật khẩu của Chrome can thiệp vào trường `<input type="password">`, khiến `pwdLen` trở về `0`.
2. Bên cạnh đó, `BasePage.logoutIfPresent()` trước khi sửa mới chỉ chờ `urlContains("login.html")` mà chưa đợi `document.readyState === "complete"` và `#login-form` sẵn sàng, đồng thời `LoginTest` dùng lại tham chiếu `LoginPage` cũ sau khi đã chuyển trang.

### 2.5. Cách khắc phục
1. Trong `BaseTest.java` (`ChromeOptions`), bật chế độ ẩn danh `--incognito` và vô hiệu hóa Password Manager qua `prefs`:
   - `"credentials_enable_service": false`
   - `"profile.password_manager_enabled": false`
   - `"profile.password_manager_leak_detection": false`
2. Trong `BasePage.logoutIfPresent()`, bổ sung chờ `document.readyState === "complete"` và `waitForVisible(By.id("login-form"))`.
3. Trong `LoginTest.loginRedirectByRole()`, khởi tạo `LoginPage reloginPage = new LoginPage(driver)` sau khi đăng xuất.

### 2.6. Kết quả sau khi sửa
- Chạy lại riêng `LoginTest#loginRedirectByRole`:
  ```text
  [DEBUG LoginPage] BEFORE CLICK URL=http://127.0.0.1:56975/login.html | idVal=admin | pwdLen=9 | readyState=complete
  [DEBUG LoginPage] AFTER CLICK URL=http://127.0.0.1:56975/admin.html | idValNow=0
  Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS
  ```
- Chạy lại toàn bộ suite `LaptopStore-SeleniumTest` (sau khi gỡ bỏ dòng log debug tạm):
  **27/27 tests Passed, 0 Failures, 0 Errors, 0 Skipped.**

---

## Lỗi 3: `OrderCheckoutAndToastTest.toastNotificationsAppearAcrossKeyUserActions` thất bại ở bước chờ Toast vượt tồn kho (Nâng cấp Checkout & Toast)

### 1. Stack Trace thực tế khi chạy `mvn test -Dtest=OrderCheckoutAndToastTest`
```text
[ERROR] com.laptopstore.tests.OrderCheckoutAndToastTest.toastNotificationsAppearAcrossKeyUserActions -- Time elapsed: 3.085 s <<< FAILURE!
org.opentest4j.AssertionFailedError: expected: <true> but was: <false>
	at org.junit.jupiter.api.Assertions.assertTrue(Assertions.java:183)
	at com.laptopstore.tests.OrderCheckoutAndToastTest.toastNotificationsAppearAcrossKeyUserActions(OrderCheckoutAndToastTest.java:53)
```

### 2. Nguyên nhân gốc (kiểm chứng qua ảnh chụp màn hình lỗi tự động)
- Khi xem ảnh chụp màn hình do `ExtentTestExtension` lưu lại (`toastNotificationsAppearAcrossKeyUserActions_20261215_101744_835.png`), trên trang `cart.html` đang có sẵn 1 Toast màu xanh dương `"Cập nhật số lượng thành công."` và 1 Toast màu đỏ `"Số lượng vượt quá tồn kho hiện có."` vừa được `appendChild` và đang chạy animation `requestAnimationFrame` (`opacity` chuyển từ `0 -> 1`).
- Hàm `BasePage.hasToastContaining()` ban đầu chỉ chờ `!d.findElements(...).isEmpty()`, nên điều kiện thỏa mãn ngay lập tức trên Toast xanh dương cũ trước khi Toast đỏ kịp nhận chuỗi text/class `.show`, dẫn đến trả về `false`.

### 3. Cách khắc phục
1. Trong `Website/js/toast.js`: dùng `void toast.offsetWidth; toast.classList.add("show");` để kích hoạt reflow ngay thay vì trễ qua `requestAnimationFrame`.
2. Trong `BasePage.java`: sửa `hasToastContaining(expectedSubstring)` sử dụng `wait.until(...)` kiểm tra trực tiếp `textContent` của toàn bộ `.toast .toast-message` chứa chuỗi mong đợi (tối đa timeout 10s của `WebDriverWait`).

### 4. Kết quả sau khi sửa
- Chạy lại toàn bộ suite `LaptopStore-SeleniumTest`: **37/37 tests Passed, 0 Failures, 0 Errors, 0 Skipped.**
- Chạy lại Smoke Test (`-Dgroups=smoke`): Unit Test **9/9 Passed**, Selenium Test **11/11 Passed**.
