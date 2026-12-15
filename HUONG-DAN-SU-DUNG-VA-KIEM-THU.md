# HƯỚNG DẪN SỬ DỤNG VÀ KIỂM THỬ DÀNH CHO NGƯỜI MỚI – LAPTOP STORE ASM

Tài liệu này được kiểm chứng trực tiếp từ mã nguồn dự án `LaptopStore-ASM` (`Website/js/data.js`, `Website/js/storage.js`, `LaptopStore-UnitTest`, `LaptopStore-SeleniumTest`, `Documents/`, `Reports/`, `AI-Evidence/`), giúp người mới dễ dàng mở chạy website, thực hiện kiểm thử tự động và tra cứu đúng tệp cần thiết.

---

## 1. Tài khoản Đăng nhập Mặc định

Qua kiểm tra trực tiếp dữ liệu khởi tạo (`DEFAULT_USERS` trong `Website/js/data.js` và `UserService.seedDefaultUsers()` trong `LaptopStore-UnitTest`), hệ thống có **đúng 2 tài khoản mặc định**:

| Vai trò | Tên đăng nhập (`username`) | Email | Mật khẩu | Họ và tên | Ghi chú |
|---|---|---|---|---|---|
| **Admin** (`ADMIN`) | `admin` | `admin@laptopstore.vn` | `Admin@123` | Quản trị viên Hệ thống | Có quyền vào `admin.html` để Thêm / Sửa / Xóa sản phẩm |
| **User** (`USER`) | `user01` | `user01@laptopstore.vn` | `User@1234` | Nguyễn Văn An | Tài khoản khách hàng (mua sắm, giỏ hàng; bị chặn vào `admin.html`) |

- **Có tài khoản mẫu nào khác không?** **Không.** Ngoài 2 tài khoản trên, không có tài khoản mẫu nào khác được tạo sẵn.
- **Lưu ý khi đăng nhập:** Ô *"Tên đăng nhập hoặc Email"* trên trang `login.html` chấp nhận cả `username` (ví dụ `admin`) lẫn `email` (ví dụ `admin@laptopstore.vn`).
- **Nếu muốn tự tạo thêm tài khoản User mới:**
  1. Mở trang `register.html` (nhấn nút **Đăng ký** trên thanh điều hướng).
  2. Điền đầy đủ:
     - **Họ và tên:** 2–80 ký tự (không để trống).
     - **Email:** đúng định dạng và chưa từng đăng ký.
     - **Tên đăng nhập:** 4–30 ký tự, chỉ gồm chữ cái, số và dấu gạch dưới `_`, không trùng.
     - **Mật khẩu:** từ **8–50 ký tự**, không chứa khoảng trắng, có đủ 4 loại ký tự (**chữ hoa**, **chữ thường**, **chữ số**, và **ký tự đặc biệt** như `@$!%*?&#^()_+-=`). Ví dụ hợp lệ: `Khach@2026`.
     - **Xác nhận mật khẩu:** nhập giống hệt mật khẩu.
  3. Nhấn **Đăng ký ngay**. Tài khoản tạo mới mặc định mang vai trò `USER`.

---

## 2. Hướng dẫn Sử dụng Website

### 2.1. Cách mở Website
Mở PowerShell hoặc Terminal tại thư mục gốc `LaptopStore-ASM` và khởi động máy chủ HTTP tĩnh bằng Python:

```powershell
cd C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM
python -m http.server 8080 --directory Website
```

Sau đó mở trình duyệt (Google Chrome / Edge) truy cập:
- **Trang chủ:** `http://localhost:8080/index.html`
- *(Khuyên dùng qua `http://localhost:8080` thay vì mở trực tiếp `file://` để `LocalStorage` hoạt động ổn định trên mọi trình duyệt).*

### 2.2. Cách Đăng ký, Đăng nhập và Đăng xuất
- **Đăng ký:** Nhấn **Đăng ký** (`register.html`) → điền đủ thông tin theo quy tắc ở mục 1 → nhấn **Đăng ký ngay** → hệ thống báo thành công màu xanh.
- **Đăng nhập:** Nhấn **Đăng nhập** (`login.html`) → nhập `username` hoặc `email` + mật khẩu → nhấn **Đăng nhập**:
  - Tài khoản `ADMIN` tự chuyển sang trang quản trị `admin.html`.
  - Tài khoản `USER` tự chuyển về trang chủ `index.html`.
- **Đăng xuất:** Nhấn nút **Đăng xuất** ở góc phải thanh điều hướng → phiên đăng nhập được xóa và chuyển về `login.html`.

### 2.3. Cách Thêm sản phẩm vào Giỏ hàng
1. Tại `index.html`, `products.html` hoặc `product-detail.html`, nhấn **Thêm vào giỏ** (có thể tìm theo tên, lọc theo 7 hãng hoặc sắp xếp giá tăng/giảm trên `products.html`).
2. Nhấn **Giỏ hàng** trên thanh điều hướng (`cart.html`) để xem danh sách đã chọn:
   - Bấm **`+`** / **`-`** hoặc nhập số để tăng/giảm số lượng (nếu vượt quá tồn kho hiện có, hệ thống sẽ chặn và báo `"Số lượng vượt quá tồn kho hiện có."`; giảm về `0` sẽ tự xóa).
   - Bấm **Xóa** để xóa từng món, **Xóa toàn bộ giỏ** hoặc **Tiến hành thanh toán** (chuyển sang `checkout.html`).

### 2.3b. Quy trình Thanh toán DEMO & Theo dõi Đơn hàng (`checkout.html`, `orders.html`, `order-success.html`)
1. Cả tài khoản **User** và **Admin** đều có thể mua hàng. Tại `checkout.html`, nhập **Họ tên**, **SĐT Việt Nam**, **Địa chỉ nhận hàng** và chọn **VietQR DEMO** hoặc **COD DEMO** → nhấn **Đặt hàng & Chuyển đến thanh toán**.
2. Website chuyển thẳng sang giao diện thanh toán hiển thị **mã đơn `ORD-YYYYMMDD-XXX`**, danh sách sản phẩm, tổng tiền và **mã QR SVG mô phỏng sinh ngẫu nhiên riêng** cho mỗi đơn / mỗi lần nhấn **Tạo mã QR mới (DEMO)** (chế độ **THANH TOÁN DEMO**, không giả tài khoản ngân hàng thật).
3. Nhấn **Đã thanh toán** và xác nhận trong hộp thoại → hệ thống tự động chuyển sang `PAID_DEMO` + `PROCESSING`, sinh mã giao dịch `TXN-DEMO-...`, trừ tồn kho 1 lần, xóa đúng sản phẩm đã mua khỏi giỏ hàng, hiện Toast thành công và mở trang `order-success.html`.
4. Nếu nhấn **Hủy thanh toán** → giỏ hàng và tồn kho vẫn được giữ nguyên.
5. Vào **Đơn hàng** (`orders.html`) để xem riêng các đơn của tài khoản mình; Admin vào `admin.html` → tab **Quản lý đơn hàng** thấy ngay trạng thái `PAID_DEMO` (không cần duyệt thủ công), có thể cập nhật giao hàng, hoàn thành hoặc hủy đơn (tự hoàn tồn kho).

### 2.4. Cách Quản lý sản phẩm bằng Admin (Thêm / Sửa / Xóa)
1. Đăng nhập bằng tài khoản Admin (`admin` / `Admin@123`), trình duyệt tự mở `admin.html` (nếu đang đăng nhập `USER` mà vào `admin.html` sẽ thấy thông báo chặn quyền).
2. Hệ thống khởi tạo sẵn **7 sản phẩm mẫu** (`LP001`–`LP007` thuộc 7 hãng) và giới hạn **tối đa 8 sản phẩm**:
   - **Thêm sản phẩm:** Nhập Mã SP (ví dụ `LP008`), Tên laptop, chọn Thương hiệu, Giá bán (`> 0`), Tồn kho (`>= 0`), Cấu hình, Mô tả → nhấn **Thêm sản phẩm**. Nếu đã đủ `8 / 8`, thêm sản phẩm thứ 9 sẽ bị từ chối.
   - **Sửa sản phẩm:** Ở bảng danh sách bên dưới, nhấn nút **Sửa** trên dòng sản phẩm muốn sửa → chỉnh thông tin trên form phía trên (Mã SP được khóa cố định) → nhấn **Lưu thay đổi**.
   - **Xóa sản phẩm:** Nhấn nút **Xóa** trên dòng sản phẩm → nhấn **Xác nhận xóa** trong hộp thoại hiện ra.
   - **Khôi phục dữ liệu mẫu:** Nhấn nút **Khôi phục dữ liệu mẫu** ở góc trên bên phải để đưa danh sách về lại 7 sản phẩm mặc định ban đầu.

### 2.5. Dữ liệu Website được lưu ở đâu?
Website không dùng cơ sở dữ liệu ngoài mà lưu trực tiếp trên **LocalStorage của trình duyệt** (có thể xem bằng `F12` → tab **Application** → **Local Storage** → `http://localhost:8080`) với 6 khóa:
- `laptopstore_products`: Danh sách sản phẩm (tối đa 8 sản phẩm).
- `laptopstore_users`: Danh sách tài khoản người dùng.
- `laptopstore_current_user`: Thông tin phiên đang đăng nhập (`null` nếu đã đăng xuất).
- `laptopstore_cart`: Danh sách sản phẩm và số lượng trong giỏ hàng.
- `laptopstore_orders`: Lịch sử đơn hàng độc lập với giỏ hàng (không bị xóa khi F5, đăng xuất hay reset sản phẩm mẫu).
- `laptopstore_theme`: Chế độ giao diện người dùng đã chọn (`"light"` hoặc `"dark"`).

### 2.6. Cách bật / tắt Light Mode & Dark Mode
- Trên thanh điều hướng của **toàn bộ 10 trang** (7 trang chính và các trang đặt hàng/đơn hàng mới), nhấn nút **Tối** (icon mặt trăng) để chuyển sang giao diện tối xanh đen hiện đại, hoặc nhấn **Sáng** (icon mặt trời) để quay lại giao diện sáng.
- Lựa chọn được lưu tự động trong `localStorage` (`laptopstore_theme`) và áp dụng ngay trước khi trang hiển thị (`js/theme.js`), giúp giữ nguyên chế độ khi tải lại trang hoặc chuyển trang mà không bị chớp trắng.

---

## 3. Hướng dẫn Kiểm thử (Unit Test, Selenium Test, Smoke Test)

> **Chuẩn bị Terminal (trên máy hiện tại):** Nếu mở cửa sổ PowerShell mới mà chưa thấy `java` / `mvn` trong PATH hệ thống, hãy chạy 3 dòng sau trước khi chạy các lệnh Maven:
> ```powershell
> $env:JAVA_HOME = 'C:\Users\ENDLESS\.tools\jdk-17-dist\jdk-17.0.21.1+2'
> $env:MAVEN_HOME = 'C:\Users\ENDLESS\.tools\maven-dist\apache-maven-3.9.9'
> $env:PATH = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:PATH"
> ```

### 3.1. Unit Test (`LaptopStore-UnitTest`)
- **Là gì?** Kiểm thử từng hàm/lớp nghiệp vụ Java riêng lẻ (`ProductValidator`, `ProductService`, `UserService`, `AuthService`, `CartService`, `OrderService`) ở mức code bằng JUnit 5, không cần mở trình duyệt.
- **Chạy ở đâu?** Tại thư mục `LaptopStore-ASM\LaptopStore-UnitTest`:
  ```powershell
  cd C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM\LaptopStore-UnitTest
  mvn clean test
  ```
  *(Thực tế hiện tại: **61/61 Passed**, 0 Failed, 0 Skipped).*

### 3.2. Selenium Test (`LaptopStore-SeleniumTest`)
- **Là gì?** Kiểm thử tự động giao diện người dùng (UI Automation) trực tiếp trên Google Chrome thật (đăng ký, đăng nhập, phân quyền, CRUD sản phẩm, giỏ hàng, Light/Dark Mode, ảnh thực tế, responsive Desktop/Tablet/Mobile) theo mô hình Page Object Model. `BaseTest` tự mở sẵn HTTP Server nội bộ phục vụ thư mục `Website/` nên bạn không cần bật server thủ công trước.
- **Chạy ở đâu?** Tại thư mục `LaptopStore-ASM\LaptopStore-SeleniumTest`:
  ```powershell
  cd C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM\LaptopStore-SeleniumTest

  # Chạy ngầm không hiện cửa sổ trình duyệt (nhanh, dùng cho CI)
  mvn clean test -Dheadless=true

  # Chạy hiện cửa sổ Chrome trực tiếp để quan sát / demo bảo vệ
  mvn test -Dheadless=false
  ```
  *(Thực tế hiện tại sau nâng cấp Checkout, Đơn hàng & Toast: **37/37 Passed**, 0 Failed, 0 Skipped).*

### 3.3. Smoke Test
- **Là gì?** Tập con các bài test cốt lõi nhất (được gắn nhãn `@Tag("smoke")`) để kiểm tra nhanh các luồng sống còn (đăng ký hợp lệ, đăng nhập/đăng xuất, thêm/sửa/xóa sản phẩm, giỏ hàng, thanh toán DEMO & Toast).
- **Cách chạy:**
  ```powershell
  # Smoke Test tầng Unit Test (9 tests)
  cd C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM\LaptopStore-UnitTest
  mvn test -Dgroups=smoke

  # Smoke Test tầng Selenium UI (11 tests)
  cd C:\Users\ENDLESS\.gemini\antigravity\scratch\LaptopStore-ASM\LaptopStore-SeleniumTest
  mvn test -Dgroups=smoke -Dheadless=true
  ```

### 3.4. Kết quả Pass / Fail nằm ở đâu?
- **Trên màn hình Terminal:** Mục `Results:` in tổng `Tests run`, `Failures`, `Errors`, `Skipped` và `BUILD SUCCESS` hoặc `BUILD FAILURE`.
- **File chi tiết Surefire:**
  - `LaptopStore-UnitTest\target\surefire-reports\` (`*.txt` và `TEST-*.xml`)
  - `LaptopStore-SeleniumTest\target\surefire-reports\` (`*.txt` và `TEST-*.xml`)
- **Báo cáo trực quan HTML:**
  - `Reports\Selenium-ExtentReport.html` (báo cáo ExtentReports cho Selenium)
  - `Reports\jacoco\index.html` (báo cáo độ bao phủ mã nguồn JaCoCo cho Unit Test)
  - `Reports\screenshots\` (lưu ảnh chụp màn hình tự động nếu có test Selenium bị Fail).

---

## 4. Giải thích Các File Tài liệu & Báo cáo

| Tên tệp / Thư mục | Công dụng chính |
|---|---|
| `Documents/Test-Plan.docx` | **Kế hoạch kiểm thử (Test Plan):** Tài liệu Word trình bày mục tiêu, phạm vi (In/Out-of-Scope), chiến lược, công cụ, môi trường, nhân sự, tiến độ 8 giai đoạn, tiêu chí vào/ra và quản lý rủi ro. |
| `Documents/Test-Cases.xlsx` | **Bảng Test Case Excel:** Gồm **81 Test Case** chi tiết (11 cột: ID, Tên, Chức năng, Mục tiêu, Điều kiện tiên quyết, Đầu vào, Các bước, Mong đợi, Thực tế, Trạng thái Pass/Fail, Kỹ thuật kiểm thử) dùng để theo dõi và lọc dữ liệu dễ dàng. |
| `Documents/Test-Cases.pdf` | **Bản PDF của bộ Test Case:** Xuất từ bảng Excel/HTML ở khổ ngang A3 để in ấn, nộp LMS và trình chiếu nhanh khi bảo vệ mà không sợ lệch định dạng. |
| `Reports/jacoco/index.html` | **JaCoCo Coverage Report:** Báo cáo thống kê bao nhiêu phần trăm câu lệnh (`Instructions`), nhánh (`Branches`), dòng (`Lines`) và phương thức (`Methods`) trong mã Java đã được bộ Unit Test kiểm thử qua. |
| `Reports/Selenium-ExtentReport.html` | **Selenium ExtentReport:** Báo cáo HTML tương tác liệt kê từng kịch bản kiểm thử UI Selenium (`@Tag`, thời gian chạy, trạng thái Pass/Fail, stack trace và ảnh chụp màn hình nếu lỗi). |
| `AI-Evidence/` | **Thư mục minh chứng sử dụng AI (Y6):** Gồm 7 tệp tài liệu + 1 ảnh chụp lỗi thật ghi lại đầy đủ quá trình dùng AI + RAG: `RAG-Context-Log.md` (log truy xuất từ `Business-Rules.md`), `Prompt-TestPlan.md`, `Prompt-TestCase.md`, `AI-Code-vs-Final-Code.md` (so sánh code AI sinh vs code cuối), `Debug-Logs.md` + `debug_loginRedirectByRole_fail.png` (lỗi thật + cách sửa), `GitHub-Actions-AI.md` (giải thích YAML), và `Code-Review.md` (đề xuất tối ưu & quyết định chọn/từ chối). |

---

## 5. Nên mở File nào theo Từng Nhu cầu?

| Bạn muốn làm gì? | Hãy mở file này |
|---|---|
| **Mở xem tổng quan dự án & lệnh chạy** | `README.md` |
| **Người mới học cách dùng web & chạy test từ đầu** | `HUONG-DAN-SU-DUNG-VA-KIEM-THU.md` *(file này)* |
| **Chạy thử Website trên trình duyệt** | Bật HTTP server vào `Website/index.html` |
| **Xem tài khoản mẫu & quy tắc nghiệp vụ chuẩn** | `Documents/Business-Rules.md` hoặc `Website/js/data.js` |
| **Xem Kế hoạch kiểm thử (Word)** | `Documents/Test-Plan.docx` |
| **Xem / lọc 81 Test Case chi tiết** | `Documents/Test-Cases.xlsx` hoặc `Documents/Test-Cases.pdf` |
| **Xem báo cáo chạy Selenium đẹp nhất** | `Reports/Selenium-ExtentReport.html` *(mở bằng Chrome/Edge)* |
| **Xem tỷ lệ độ bao phủ Unit Test** | `Reports/jacoco/index.html` *(mở bằng Chrome/Edge)* |
| **Xem code Unit Test (JUnit 5)** | `LaptopStore-UnitTest/src/test/java/com/laptopstore/...` |
| **Xem code Selenium (POM & Test)** | `LaptopStore-SeleniumTest/src/test/java/com/laptopstore/...` |
| **Xem cấu hình CI/CD GitHub Actions** | `.github/workflows/maven-tests.yml` |
| **Xem minh chứng sử dụng AI (Y6)** | Thư mục `AI-Evidence/` |
| **Ôn tập câu hỏi vấn đáp khi bảo vệ ASM** | `HUONG-DAN-BAO-VE.md` |
| **Đối chiếu tiến độ hoàn thành Y1–Y6** | `CHECKLIST-ASM.md` |
