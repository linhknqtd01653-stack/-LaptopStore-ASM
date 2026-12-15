# HƯỚNG DẪN BẢO VỆ ASSIGNMENT – KIỂM THỬ NÂNG CAO CÙNG AI (JAVA)

Tài liệu này giúp sinh viên nắm vững lý thuyết, kiến trúc dự án **Laptop Store** và trả lời trôi chảy các câu hỏi vấn đáp trước giảng viên FPT Polytechnic.

---

## 1. Mục tiêu của Assignment (Y1 – Y6)
Assignment không chỉ đánh giá khả năng lập trình web, mà trọng tâm là khả năng **thiết kế chiến lược kiểm thử, xây dựng bộ kiểm thử tự động (Unit Test + UI Automation Test), thiết lập CI/CD trên GitHub Actions và ứng dụng Gen AI + RAG một cách có kiểm chứng** vào dự án thực tế:
- **Y1:** Ứng dụng Laptop Store hoạt động thực tế đầy đủ chức năng (7 trang gốc + `checkout.html`, `order-success.html`, `orders.html`, LocalStorage, tối đa 8 sản phẩm, Light/Dark Mode + Gradient + Responsive, ảnh studio laptop thực tế, thanh toán VietQR/COD DEMO & quản lý đơn hàng Admin, hệ thống Toast Notification dùng chung).
- **Y2:** Thiết kế Test Plan, Test Case áp dụng các kỹ thuật kiểm thử chuẩn, kết hợp Gen AI + RAG từ Business Rules.
- **Y3:** Kiểm thử đơn vị (Unit Testing) bằng JUnit 5 + đo độ bao phủ code bằng JaCoCo.
- **Y4:** Kiểm thử tự động giao diện (UI Automation) bằng Selenium WebDriver + Page Object Model + ExtentReports.
- **Y5:** Tự động hóa quy trình kiểm thử trên GitHub Actions (chạy khi push/PR, hỗ trợ Smoke Test, xuất & upload Artifacts).
- **Y6:** Lưu minh chứng sử dụng AI qua 5 công đoạn (có so sánh code AI sinh vs bản chỉnh sửa, log debug thật, đánh giá review).

---

## 2. Giải thích các Khái niệm Cốt lõi

### 2.1. JUnit 5 là gì?
**JUnit 5** là framework kiểm thử đơn vị (Unit Testing) phổ biến nhất cho Java, gồm 3 thành phần (`JUnit Platform`, `JUnit Jupiter`, `JUnit Vintage`).
- Trong dự án `LaptopStore-UnitTest`, ta dùng các annotation chuẩn của JUnit Jupiter:
  - `@Test`: đánh dấu phương thức kiểm thử.
  - `@BeforeEach`: khởi tạo lại dữ liệu sạch (`ProductService`, `AuthService`, `CartService`, `OrderService`) trước mỗi test để các test không ảnh hưởng lẫn nhau.
  - `@ParameterizedTest` (`@ValueSource`, `@NullAndEmptySource`): chạy một logic test với nhiều bộ dữ liệu đầu vào khác nhau (ví dụ test giá `0`, `-1`, `-500000` hoặc các mật khẩu yếu).
  - `@Tag("smoke")`: gắn nhãn để có thể lọc chạy riêng nhóm Smoke Test bằng Maven (`-Dgroups=smoke`).
  - `Assertions`: `assertEquals`, `assertTrue`, `assertThrows`, `assertAll`.

### 2.2. JaCoCo là gì?
**JaCoCo (Java Code Coverage)** là công cụ đo tỷ lệ mã nguồn Java (`line coverage`, `branch coverage`, `method coverage`) đã được bộ Unit Test thực thi qua, giúp phát hiện các nhánh `if/else` hoặc ngoại lệ chưa được kiểm thử.

### 2.3. Selenium WebDriver là gì?
**Selenium WebDriver** là bộ công cụ tự động hóa trình duyệt thật (Chrome, Edge, Firefox) thông qua giao thức W3C WebDriver. Selenium mô phỏng thao tác của người dùng thật (mở URL, gõ vào ô input, bấm nút, chọn dropdown, đọc thông báo trên DOM, chụp ảnh màn hình).

### 2.4. Phân biệt Unit Test và UI Automation Test (Selenium)
| Tiêu chí | Unit Test (`LaptopStore-UnitTest`) | UI Automation Test (`LaptopStore-SeleniumTest`) |
|---|---|---|
| **Mục tiêu** | Kiểm thử từng phương thức / lớp nghiệp vụ riêng lẻ (`ProductService`, `AuthService`, `CartService`, `OrderService`) | Kiểm thử luồng tương tác End-to-End trên giao diện trình duyệt thật |
| **Tốc độ** | Rất nhanh (vài mili-giây mỗi test) | Chậm hơn (phải khởi động Chrome, tải trang, chờ DOM) |
| **Độ phụ thuộc** | Độc lập, không cần trình duyệt hay HTTP server | Cần trình duyệt (Chrome) + Website đang chạy qua HTTP |
| **Phát hiện lỗi** | Sai logic tính toán, validate biên, xử lý ngoại lệ | Lỗi hiển thị UI, sai locator, chuyển hướng trang, lưu LocalStorage, phân quyền trên web |

### 2.5. Page Object Model (POM) là gì?
**Page Object Model (POM)** là mẫu thiết kế trong Selenium tách mỗi trang web thành một lớp Java riêng (`LoginPage`, `RegisterPage`, `AdminProductPage`, `ProductPage`, `CartPage`, `CheckoutPage`, `OrdersPage`, `OrderSuccessPage`, `HomePage`).
- **Lợi ích:**
  1. Tách biệt code định vị phần tử (`@FindBy` / `By`) và thao tác trang khỏi kịch bản kiểm thử (`*Test.java`).
  2. Khi giao diện HTML đổi ID/CSS của một nút bấm, chỉ cần sửa ở **1 file Page Object**, không phải sửa hàng chục file Test.
  3. Code Test dễ đọc như ngôn ngữ tự nhiên (ví dụ `loginPage.login("admin", "Admin@123")`).

### 2.6. Test Plan và Test Case là gì?
- **Test Plan (Kế hoạch kiểm thử):** Tài liệu tổng quan mô tả phạm vi, mục tiêu, chiến lược, công cụ, môi trường, lịch trình, tiêu chí bắt đầu/kết thúc và rủi ro của đợt kiểm thử.
- **Test Case (Kịch bản kiểm thử):** Tập hợp chi tiết điều kiện tiên quyết, dữ liệu đầu vào, các bước thực hiện, kết quả mong đợi và kết quả thực tế cho từng tình huống cụ thể (hợp lệ, không hợp lệ, giá trị biên).

### 2.7. RAG (Retrieval-Augmented Generation) là gì?
**RAG** là kỹ thuật kết hợp **Truy xuất thông tin (Retrieval)** từ kho tri thức đáng tin cậy (trong dự án này là file `Documents/Business-Rules.md` chứa `BR-01`..`BR-17`) trước khi đưa vào **Mô hình AI tạo sinh (Generation)**.
- Thay vì để AI tự suy đoán luật nghiệp vụ ("bịa" mật khẩu tối thiểu 6 ký tự hay cho phép 20 sản phẩm), quy trình RAG truy xuất đúng đoạn quy tắc thật (`BR-01` tối đa 8 sản phẩm, `BR-10` mật khẩu 8 ký tự gồm 4 nhóm ký tự...) ghép vào ngữ cảnh prompt -> giúp Test Case sinh ra chính xác tuyệt đối với ứng dụng!

### 2.8. GitHub Actions là gì?
**GitHub Actions** là nền tảng CI/CD tích hợp sẵn trên GitHub, định nghĩa quy trình tự động bằng file YAML trong `.github/workflows/`. Mỗi khi có sự kiện `push` hoặc `pull_request`, GitHub tự cấp máy ảo Ubuntu, cài Java 17, chạy Unit Test, bật HTTP Server phục vụ Website, chạy Selenium Headless trên Chrome, và lưu báo cáo lên mục **Artifacts**.

---

## 3. Bộ Câu hỏi Phản biện Thường gặp & Gợi ý Trả lời Ngắn gọn

1. **Hỏi:** *Tại sao em lại tách riêng `LaptopStore-UnitTest` và `LaptopStore-SeleniumTest`, và website lại dùng JS + LocalStorage?*
   - **Trả lời:** Website dùng HTML5/CSS3/JS + LocalStorage để chạy nhẹ, độc lập không cần cài database bên ngoài. Dự án `LaptopStore-UnitTest` cài đặt lại chính xác cùng bộ quy tắc nghiệp vụ `BR-01`–`BR-17` bằng Java để kiểm thử tầng Service/Validator với JUnit 5 & JaCoCo; còn `LaptopStore-SeleniumTest` trực tiếp mở Chrome kiểm thử E2E website thật qua HTTP.

2. **Hỏi:** *Tại sao không dùng `Thread.sleep()` trong Selenium mà phải dùng `WebDriverWait`?*
   - **Trả lời:** `Thread.sleep()` chờ cứng một khoảng thời gian cố định gây chậm bộ test khi trang tải nhanh, hoặc vẫn lỗi nếu trang tải chậm hơn thời gian sleep. `WebDriverWait` (Explicit Wait) chỉ chờ tối đa tới ngưỡng timeout (10 giây) và tiếp tục ngay khi phần tử thỏa điều kiện (`visibilityOf`, `elementToBeClickable`, `urlContains`).

3. **Hỏi:** *Làm sao em đảm bảo các Selenium Test Case chạy độc lập không làm hỏng dữ liệu của nhau?*
   - **Trả lời:** Trong `@BeforeEach` của `BaseTest`, trước mỗi test em điều hướng về trang chủ và chạy `localStorage.clear(); window.LaptopStoreStorage.initSeedData();` qua `JavascriptExecutor` để khôi phục đúng 7 sản phẩm và 2 tài khoản ban đầu.

4. **Hỏi:** *Tại sao dữ liệu mẫu ban đầu chỉ có 7 sản phẩm dù giới hạn tối đa là 8?*
   - **Trả lời:** 7 sản phẩm đại diện đủ cả 7 thương hiệu bắt buộc (`ASUS`, `Dell`, `HP`, `Lenovo`, `Acer`, `MSI`, `MacBook`) và nằm trong giới hạn tối đa 8 sản phẩm. Nhờ còn 1 slot trống, test case *Thêm sản phẩm mới thành công* có thể chạy trực tiếp ở trạng thái mặc định để nâng lên 8/8, ngay sau đó test case *Vượt quá giới hạn 8 sản phẩm* thử thêm sản phẩm thứ 9 và xác nhận hệ thống chặn đúng quy tắc `BR-01`.

5. **Hỏi:** *Smoke Test là gì? Em chạy Smoke Test trong dự án này bằng cách nào?*
   - **Trả lời:** Smoke Test là tập hợp các test case cốt lõi nhất ("đường dẫn sống còn": đăng ký hợp lệ, đăng nhập/đăng xuất, thêm/xóa sản phẩm, thêm vào giỏ) để kiểm tra nhanh hệ thống có ổn định trước khi chạy toàn bộ hồi quy. Em gắn `@Tag("smoke")` của JUnit 5 trên các test quan trọng và chạy bằng lệnh `mvn test -Dgroups=smoke`, đồng thời hỗ trợ chọn chạy Smoke Test trên GitHub Actions.

6. **Hỏi:** *Nếu một Selenium Test bị Fail trong lúc chạy tự động trên GitHub Actions (headless) thì làm sao biết lỗi ở đâu?*
   - **Trả lời:** Em viết `ExtentTestExtension` triển khai `AfterTestExecutionCallback` của JUnit 5. Ngay khi có lỗi trước khi `@AfterEach` đóng trình duyệt, hệ thống tự chụp ảnh màn hình lưu vào `Reports/screenshots/` và đính kèm thẳng vào báo cáo `ExtentReports` kèm Stack Trace, sau đó GitHub Actions upload thư mục `Reports/` lên Artifacts với điều kiện `if: always()`.

7. **Hỏi:** *Em hãy chỉ ra 1 chỗ em đã phải sửa lại kết quả do AI tạo ra?*
   - **Trả lời:** Sinh viên trình bày trực tiếp từ các tệp trong `AI-Evidence/` (ví dụ: ở `Debug-Logs.md` về lỗi chụp ảnh màn hình JUnit 5 `TestWatcher` chạy sau `@AfterEach` khi `driver` đã đóng; lỗi chờ Toast animation trong `OrderCheckoutAndToastTest`; và trong `AI-Code-vs-Final-Code.md` về việc bổ sung `novalidate` trên form HTML để thông báo lỗi JS hiển thị đồng nhất cho Selenium).

8. **Hỏi:** *Website xử lý thanh toán VietQR DEMO như thế nào để vừa tự động cập nhật đơn hàng, vừa bảo đảm tính trung thực?*
   - **Trả lời:** Sau khi đặt đơn, website tạo riêng một mã QR SVG ngẫu nhiên theo mã đơn hàng và phiên thanh toán (không dùng ảnh QR tĩnh và không bịa số tài khoản ngân hàng thật), ghi rõ **THANH TOÁN DEMO**. Khi người mua bấm **Đã thanh toán** và xác nhận hộp thoại, hệ thống tự động chuyển đơn sang `PAID_DEMO` / `PROCESSING`, sinh mã giao dịch `TXN-DEMO-...`, trừ tồn kho đúng 1 lần và xóa đúng sản phẩm đã mua khỏi giỏ. Admin thấy ngay trạng thái mới mà không cần duyệt thủ công, và chỉ các đơn `PAID_DEMO` chưa bị hủy mới tính vào thống kê doanh thu.
