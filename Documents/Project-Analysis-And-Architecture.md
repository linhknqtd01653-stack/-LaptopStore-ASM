# Phân tích Yêu cầu Assignment & Thiết kế Kiến trúc – Laptop Store ASM

## 1. Phân tích Đề Assignment (FPT Polytechnic – Kiểm thử nâng cao cùng AI (JAVA))

### 1.1. Đối chiếu yêu cầu Y1 – Y6 từ đề PDF và đặc tả dự án

| Mã yêu cầu | Yêu cầu trong đề PDF FPT Polytechnic | Yêu cầu chi tiết triển khai trong dự án | Thành phần đầu ra |
|---|---|---|---|
| **Y1** | Xây dựng lại ứng dụng web chạy hoàn chỉnh các chức năng | Website bán laptop **Laptop Store** (HTML5, CSS3, JS, LocalStorage) gồm 7 trang hoạt động thực tế, tối đa 8 sản phẩm, 7 thương hiệu | `Website/` (7 trang HTML, CSS, JS, SVG assets) |
| **Y2** | Thiết kế Test Case & Tài liệu; dùng **Gen AI + RAG** (từ Business Rules) sinh Test Plan ngắn + Test Case; lưu Prompt + bản AI sinh + bản chỉnh sửa | Tài liệu Business Rules (`BR-01`..`BR-13`), script truy xuất RAG từ `Business-Rules.md`, `Test-Plan.docx`, `Test-Cases.xlsx`, `Test-Cases.pdf` | `Documents/`, `AI-Evidence/` |
| **Y3** | Cài đặt & cấu hình **JUnit**, viết test script tích hợp vào project dựa trên Test Case của Y2, thực thi & cập nhật Test Case | Dự án Maven độc lập `LaptopStore-UnitTest` (Java 17 + JUnit 5 + JaCoCo), kiểm thử các lớp nghiệp vụ (`ProductService`, `UserService`, `AuthService`, `CartService`, `ProductValidator`) | `LaptopStore-UnitTest/`, `Reports/` |
| **Y4** | Cài đặt & cấu hình **Selenium** tự động kiểm thử Đăng ký, Đăng nhập và CRUD trang web tự chọn | Dự án Maven độc lập `LaptopStore-SeleniumTest` (Java 17 + Selenium WebDriver + JUnit 5 + POM + ExtentReports + Screenshot khi Fail), hỗ trợ tag `@Tag("smoke")` | `LaptopStore-SeleniumTest/`, `Reports/` |
| **Y5** | Đưa source code lên GitHub; viết GitHub Actions workflow chạy khi push/PR, hỗ trợ chạy group `smoke`, upload report lên Artifacts | File `.github/workflows/maven-tests.yml` tự động chạy Unit Test + khởi chạy HTTP server cho Website + chạy Selenium (Chrome Headless) + hỗ trợ chạy Smoke Test + upload báo cáo JaCoCo, Surefire & ExtentReports | `.github/workflows/maven-tests.yml` |
| **Y6** | Lưu đầy đủ minh chứng AI ở 5 công đoạn (Test Plan/Case, POM/Script, Debug stack trace, GitHub Actions, Code Review) | Lưu trung thực prompt, output gốc của AI, bản chỉnh sửa cuối, stack trace thật khi debug, phân tích đề xuất Review | `AI-Evidence/`, `HUONG-DAN-BAO-VE.md`, `README.md` |

### 1.2. Các điểm lưu ý khi đối chiếu Đề PDF và Yêu cầu triển khai
1. **Framework kiểm thử:** Đề PDF nhắc *JUnit/TestNG* ở phần mục tiêu chung và *JUnit* ở Y3; đặc tả chi tiết dự án chọn thống nhất **JUnit 5** (sử dụng `@Test`, `@BeforeEach`, `@ParameterizedTest`, `@Tag("smoke")`, `Assertions`) kết hợp **ExtentReports** cho báo cáo Selenium HTML và **JaCoCo** cho báo cáo độ bao phủ Unit Test.
2. **Giới hạn 8 sản phẩm và kịch bản CRUD Create:** Để thỏa mãn đồng thời yêu cầu *"tạo tối đa 8 sản phẩm mẫu thuộc 7 thương hiệu ASUS, Dell, HP, Lenovo, Acer, MSI, MacBook"* và thực hiện được Test Case *"Thêm laptop thành công"* trước khi kiểm tra *"Vượt quá giới hạn 8 sản phẩm"*, dữ liệu seed mặc định khởi tạo **7 sản phẩm** (`LP001`–`LP007`, mỗi thương hiệu 1 mẫu). Khi thêm sản phẩm thứ 8 (`LP008`) thành công -> đạt ngưỡng 8/8; thêm sản phẩm thứ 9 -> bị chặn bởi `BR-01`.
3. **Cách chạy Website cho Selenium & GitHub Actions:** Website sử dụng `LocalStorage`, nếu mở bằng `file://` có thể gặp khác biệt xử lý origin giữa các phiên bản trình duyệt. Do đó Website sẽ được phục vụ qua HTTP tĩnh tại `http://localhost:8080` (bằng `python -m http.server 8080` cả ở máy local lẫn trong GitHub Actions).
4. **Quy cách nộp bài LMS (theo PDF trang 3):** Khi hoàn tất dự án, sinh viên nén toàn bộ thư mục theo định dạng `<Tên>_<MãMôn>_Assignment.zip` (ví dụ `NguyenVanA_SOF3041_Assignment.zip`).

---

## 2. Kiến trúc Tổng thể Hệ thống

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    NGUỒN CHÂN LÝ: Documents/Business-Rules.md           │
│                            (BR-01 đến BR-13)                            │
└───────────────┬───────────────────────────────┬─────────────────────────┘
                │                               │
                ▼                               ▼
┌───────────────────────────────┐ ┌───────────────────────────────────────┐
│   1. Website/ (Ứng dụng Web)  │ │ 2. LaptopStore-UnitTest/ (Maven/Java) │
│   HTML5 + CSS3 + JS +         │ │ - Model: Product, User, CartItem      │
│   LocalStorage                │ │ - Validator: ProductValidator         │
│   - index.html                │ │ - Service: ProductService, UserService│
│   - products.html             │ │   AuthService, CartService            │
│   - product-detail.html       │ │ - Test: JUnit 5 (@ParameterizedTest,  │
│   - login.html / register.html│ │   EP, BVA, Exception) + JaCoCo        │
│   - admin.html / cart.html    │ └───────────────────────────────────────┘
└───────────────┬───────────────┘
                │ Kiểm thử E2E qua HTTP (http://localhost:8080)
                ▼
┌─────────────────────────────────────────────────────────────────────────┐
│             3. LaptopStore-SeleniumTest/ (Maven/Java/POM)               │
│   BaseTest (WebDriver, WebDriverWait, Screenshot on fail, ExtentReports)│
│   Pages: HomePage, ProductPage, LoginPage, RegisterPage,                │
│          AdminProductPage, CartPage                                     │
│   Tests: RegisterTest, LoginTest, AdminProductCrudTest (+ @Tag("smoke"))│
└─────────────────────────────────────────────────────────────────────────┘
                │ Tự động hóa CI/CD
                ▼
┌─────────────────────────────────────────────────────────────────────────┐
│             4. .github/workflows/maven-tests.yml                        │
│   - Trigger: push, pull_request, workflow_dispatch (chọn all / smoke)   │
│   - Jobs: Unit Test + JaCoCo | Start Static Server + Selenium Headless  │
│   - Artifacts: Surefire, JaCoCo HTML, ExtentReports HTML, Screenshots   │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.1. Thiết kế Website (`Website/`)
- **Giao diện & CSS (`Website/css/style.css`):** Phong cách thương mại điện tử công nghệ hiện đại (dark slate/indigo accent, card grid responsive, badge thương hiệu, toast/inline alert rõ ràng có thuộc tính `id` và `data-testid` ổn định giúp Selenium định vị chính xác không phụ thuộc CSS dễ vỡ).
- **Tầng dữ liệu & Nghiệp vụ JS (`Website/js/`):**
  - `data.js`: Hằng số `MAX_PRODUCTS = 8`, `SUPPORTED_BRANDS`, dữ liệu seed 7 sản phẩm & 2 tài khoản (`admin`, `user01`), hàm `initSeedData()`, `resetDemoData()`.
  - `storage.js`: Wrapper thao tác `localStorage` cho `laptopstore_products`, `laptopstore_users`, `laptopstore_current_user`, `laptopstore_cart`.
  - `validation.js`: Triển khai đúng các hàm validate khớp 100% `BR-01`..`BR-13` (trả về `{ valid, message }`).
  - `auth.js`: Xử lý `registerUser()`, `loginUser()`, `logoutUser()`, `requireAdmin()`, cập nhật Header Navbar theo trạng thái đăng nhập và badge số lượng giỏ hàng.
  - `products.js`: Xử lý tìm kiếm, lọc theo hãng, sắp xếp giá, xem chi tiết, CRUD sản phẩm cho Admin.
  - `cart.js`: Xử lý thêm vào giỏ, tăng/giảm/cập nhật số lượng, xóa sản phẩm, tính tổng tiền, chặn vượt tồn kho.
- **Hình ảnh (`Website/assets/`):** Tạo ảnh SVG minh họa chuyên nghiệp cho 7 mẫu laptop + logo + banner (không phụ thuộc link ảnh ngoài bị chết/chậm khi chạy CI offline!).

### 2.2. Thiết kế `LaptopStore-UnitTest/` (Java 17 + JUnit 5 + JaCoCo)
- **Package `com.laptopstore.model`:** `Product`, `User`, `Role` (`ADMIN`, `USER`), `CartItem`.
- **Package `com.laptopstore.validation`:** `ProductValidator`, `AuthValidator`.
- **Package `com.laptopstore.service`:**
  - `ProductService` (in-memory repository với giới hạn `MAX_PRODUCTS = 8`, CRUD, tìm kiếm, lọc theo hãng, sắp xếp giá).
  - `UserService` (quản lý danh sách user, tìm theo username/email, kiểm tra tồn tại).
  - `AuthService` (đăng ký, đăng nhập, phân quyền, kiểm tra mật khẩu & email).
  - `CartService` (thêm, tăng, giảm, cập nhật, xóa, tính tổng tiền, kiểm tra tồn kho).
- **Package `com.laptopstore.service` (Test):**
  - `ProductValidatorTest`, `ProductServiceTest`, `UserServiceTest`, `AuthServiceTest`, `CartServiceTest`.
  - Sử dụng `@BeforeEach`, `@DisplayName`, `@Tag("smoke")`, `@ParameterizedTest` (`@CsvSource`, `@ValueSource`, `@NullAndEmptySource`), `assertThrows` cho Exception Testing, áp dụng đầy đủ Equivalence Partitioning & Boundary Value Analysis (ví dụ giới hạn 7/8/9 sản phẩm, giá 0 / -1 / 1, tồn kho -1 / 0 / max, mật khẩu 7 / 8 ký tự).
- **Báo cáo:** `jacoco-maven-plugin` tạo báo cáo coverage tại `target/site/jacoco/index.html`.

### 2.3. Thiết kế `LaptopStore-SeleniumTest/` (Java 17 + Selenium 4 + JUnit 5 + ExtentReports)
- **Utilities & Base:**
  - `ExtentManager.java`: Cấu hình ExtentSparkReporter xuất báo cáo vào `Reports/Selenium-ExtentReport.html` (hoặc cấu hình theo tham số Maven `-Dreport.dir=...`).
  - `TestExecutionWatcher.java`: Triển khai `TestWatcher` của JUnit 5 để tự động chụp ảnh màn hình vào `Reports/screenshots/` khi test Fail và gắn vào ExtentReport.
  - `BaseTest.java`: Khởi tạo `ChromeDriver` (hỗ trợ `-Dheadless=true` cho CI và mặc định hiển thị hoặc headless qua system property), cấu hình `WebDriverWait`, tự động dọn/reset `localStorage` trước mỗi test qua JS `localStorage.clear()` + điều hướng lại để đảm bảo từng test chạy độc lập 100%.
- **Page Objects (`com.laptopstore.pages`):**
  - `BasePage.java` (chứa `WebDriver`, `WebDriverWait`, các helper `waitForVisible`, `type`, `click`, `getText`, `selectByValue`).
  - `HomePage.java`, `ProductPage.java`, `RegisterPage.java`, `LoginPage.java`, `AdminProductPage.java`, `CartPage.java`.
- **Test Suites (`com.laptopstore.tests`):**
  - `RegisterTest.java` (8 kịch bản đăng ký + `@Tag("smoke")` cho luồng chính).
  - `LoginTest.java` (8 kịch bản đăng nhập/phân quyền/đăng xuất + `@Tag("smoke")`).
  - `AdminProductCrudTest.java` (10 kịch bản CRUD & giới hạn 8 sản phẩm + tìm kiếm + `@Tag("smoke")`).
  - `CartFlowTest.java` (luồng giỏ hàng E2E trên UI: thêm, tăng/giảm, chặn vượt tồn kho, xóa).

---

## 3. Kế hoạch Triển khai Theo 8 Giai đoạn

| Giai đoạn | Nội dung thực hiện | Tiêu chí hoàn thành (Gate) |
|---|---|---|
| **Giai đoạn 1** | Phân tích yêu cầu ASM, thiết kế kiến trúc, chốt `Business-Rules.md`, kiểm tra môi trường | Đầy đủ cấu trúc thư mục, `Business-Rules.md`, `Project-Analysis-And-Architecture.md` *(Đang hoàn thành)* |
| **Giai đoạn 2** | Xây dựng hoàn chỉnh Website Laptop Store (7 trang HTML, CSS3 responsive, JS + LocalStorage, SVG assets) | Mở thực tế trên Chrome qua HTTP local server; kiểm tra thủ công/script hoạt động đủ 7 trang & toàn bộ BR |
| **Giai đoạn 3** | Xây dựng `LaptopStore-UnitTest` (Maven, Java 17, JUnit 5, JaCoCo) | `mvn test jacoco:report` chạy thành công 100% Pass, xuất báo cáo JaCoCo |
| **Giai đoạn 4** | Xây dựng `LaptopStore-SeleniumTest` (POM, WebDriverWait, ExtentReports, Screenshot on Fail, Smoke Tag) | Khởi chạy local HTTP server cho Website, `mvn test` chạy thật trên Chrome Pass 100%, sinh ExtentReport HTML |
| **Giai đoạn 5** | Xây dựng quy trình Gen AI + RAG (`rag_retriever.py`), thiết kế `Test-Plan.docx`, `Test-Cases.xlsx`, `Test-Cases.pdf` | Sinh đầy đủ tài liệu thực tế, đối chiếu khớp 100% với Unit Test & Selenium Test đã chạy |
| **Giai đoạn 6** | Tạo `.github/workflows/maven-tests.yml`, kiểm chứng cú pháp YAML & giả lập lệnh CI cục bộ | Workflow hợp lệ, chạy lệnh tương đương CI trên local thành công, sinh đủ báo cáo |
| **Giai đoạn 7** | Hoàn thiện toàn bộ `AI-Evidence/` (6 file minh chứng trung thực), `README.md`, `HUONG-DAN-BAO-VE.md` | Mọi minh chứng dựa trên log/code thật từ các giai đoạn trước |
| **Giai đoạn 8** | Kiểm tra chéo toàn bộ dự án, chạy lại toàn bộ Unit Test + Selenium + Smoke Test, cập nhật `CHECKLIST-ASM.md` | Toàn bộ test Pass thật, không còn lỗi nghiêm trọng |

---

## 4. Kết quả Kiểm tra Môi trường Hiện tại (Ngày kiểm tra: 2026-12-14)

| Công cụ | Trạng thái trên máy | Ghi chú phục vụ các giai đoạn sau |
|---|---|---|
| Python | **Đã có** (`Python 3.14.2`, `pip 25.3`) | Dùng chạy local HTTP server (`http.server`) và script RAG / tạo tài liệu |
| Google Chrome | **Đã có** (`C:\Program Files\Google\Chrome\Application\chrome.exe`) | Trình duyệt chạy thử Website & Selenium WebDriver |
| Microsoft Edge | **Đã có** (`C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe`) | Trình duyệt dự phòng |
| Java JDK (`java`) | **Chưa cài đặt** | Cần cài JDK 17 (ví dụ Eclipse Temurin 17 via `winget`) trước Giai đoạn 3 |
| Apache Maven (`mvn`) | **Chưa cài đặt** | Cần cài Maven 3.9.x (hoặc Maven Wrapper `mvnw`) trước Giai đoạn 3 |
| Git (`git`) | **Chưa cài đặt** | Khuyến nghị cài nếu muốn push trực tiếp từ CLI lên GitHub ở Giai đoạn 6 |
| Thư viện Python (`openpyxl`, `python-docx`) | **Chưa cài đặt** | Cần cài qua `pip` ở Giai đoạn 5 để xuất `Test-Cases.xlsx` và `Test-Plan.docx` |
