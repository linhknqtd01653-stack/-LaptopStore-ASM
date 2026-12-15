# Laptop Store – Assignment Kiểm thử Nâng cao cùng AI (Java)

## 1. Giới thiệu dự án
**Laptop Store** là dự án hoàn chỉnh phục vụ môn **Kiểm thử nâng cao cùng AI (Java)** tại FPT Polytechnic (đáp ứng đầy đủ các yêu cầu **Y1 – Y6**), bao gồm:
- Website bán laptop trực tuyến chạy thực tế trên trình duyệt bằng HTML5, CSS3, JavaScript và LocalStorage (tối đa **8 sản phẩm** thuộc **7 thương hiệu**: ASUS, Dell, HP, Lenovo, Acer, MSI, MacBook).
- Dự án kiểm thử đơn vị độc lập `LaptopStore-UnitTest` (Java 17 + Maven + JUnit 5 + JaCoCo).
- Dự án kiểm thử tự động giao diện `LaptopStore-SeleniumTest` (Java 17 + Maven + Selenium WebDriver 4 + Page Object Model + ExtentReports + Screenshot on Fail).
- Bộ tài liệu thiết kế kiểm thử (`Business-Rules.md`, `Test-Plan.docx`, `Test-Cases.xlsx`, `Test-Cases.pdf`), quy trình **Gen AI + RAG** (`rag_retriever.py`), CI/CD GitHub Actions (`.github/workflows/maven-tests.yml`), minh chứng AI (`AI-Evidence/`) và hướng dẫn bảo vệ (`HUONG-DAN-BAO-VE.md`).

---

## 2. Công nghệ sử dụng
- **Website:** HTML5, CSS3 (Light Mode / Dark Mode với CSS Variables & Gradient, Responsive Desktop/Tablet/Mobile), JavaScript (ES6), LocalStorage, hình ảnh studio laptop thực tế (`assets/*.jpg`).
- **Ngôn ngữ & Build Tool:** Java OpenJDK 17 (Temurin), Apache Maven 3.9.9.
- **Unit Testing:** JUnit 5 (`5.11.4`), JaCoCo (`0.8.12`), Maven Surefire Plugin (`3.5.2`).
- **UI Automation:** Selenium WebDriver (`4.27.0`), Selenium Manager, Page Object Model (POM), `WebDriverWait`, ExtentReports (`5.1.2`).
- **CI/CD & RAG / Tài liệu:** GitHub Actions, Python 3.14 (`http.server`, `rag_retriever.py`, `openpyxl`, `python-docx`), Google Chrome.

---

## 3. Cách chạy Website Laptop Store
Website nên được chạy qua HTTP local server để `LocalStorage` hoạt động đồng nhất:

```powershell
cd LaptopStore-ASM
python -m http.server 8080 --directory Website
```

Sau đó mở trình duyệt truy cập:
- Trang chủ: `http://localhost:8080/index.html`
- Danh sách sản phẩm: `http://localhost:8080/products.html`
- Đăng nhập / Đăng ký: `http://localhost:8080/login.html` / `http://localhost:8080/register.html`
- Giỏ hàng & Thanh toán DEMO: `http://localhost:8080/cart.html` / `http://localhost:8080/checkout.html`
- Đơn hàng của tôi: `http://localhost:8080/orders.html`
- Quản trị SP & Đơn hàng (Admin): `http://localhost:8080/admin.html`

**Tài khoản mẫu mặc định:**
- **Admin:** `admin` (hoặc `admin@laptopstore.vn`) / `Admin@123`
- **User:** `user01` (hoặc `user01@laptopstore.vn`) / `User@1234`

---

## 4. Cách chạy Unit Test bằng JUnit 5

```powershell
cd LaptopStore-ASM\LaptopStore-UnitTest
mvn clean test
```
Lệnh trên tự động biên dịch, thực thi toàn bộ Unit Test và sinh báo cáo code coverage **JaCoCo** tại `target/site/jacoco/index.html`.

---

## 5. Cách chạy Selenium Automation Test
`BaseTest.java` đã tích hợp sẵn HTTP Server tĩnh từ JDK 17 nếu bạn không truyền `-Dbase.url`. Bạn chỉ cần chạy trực tiếp:

- **Chạy chế độ Headless (mặc định, nhanh và dùng cho CI):**
```powershell
cd LaptopStore-ASM\LaptopStore-SeleniumTest
mvn clean test -Dheadless=true
```

- **Chạy có giao diện trình duyệt Chrome (dùng khi demo bảo vệ trước giảng viên):**
```powershell
cd LaptopStore-ASM\LaptopStore-SeleniumTest
mvn test -Dheadless=false
```

- **Hoặc chạy trỏ tới server đang bật thủ công ở cổng 8080:**
```powershell
mvn test -Dheadless=false -Dbase.url=http://127.0.0.1:8080
```

---

## 6. Cách chạy nhóm Smoke Test
Dự án gắn `@Tag("smoke")` cho các kịch bản trọng yếu của cả Unit Test và Selenium Test.

```powershell
# Chạy Smoke Test ở tầng Unit Test
cd LaptopStore-ASM\LaptopStore-UnitTest
mvn test -Dgroups=smoke

# Chạy Smoke Test ở tầng Selenium UI
cd LaptopStore-ASM\LaptopStore-SeleniumTest
mvn test -Dgroups=smoke -Dheadless=true
```

---

## 7. Cách xem Báo cáo Kiểm thử
- **ExtentReport (Selenium HTML):** mở file `Reports/Selenium-ExtentReport.html` bằng trình duyệt.
- **Ảnh chụp màn hình khi lỗi (nếu có):** nằm trong thư mục `Reports/screenshots/`.
- **JaCoCo Coverage Report (Unit Test):** mở `Reports/jacoco/index.html` hoặc `LaptopStore-UnitTest/target/site/jacoco/index.html`.
- **Surefire XML/TXT Reports:** trong `LaptopStore-UnitTest/target/surefire-reports/` và `LaptopStore-SeleniumTest/target/surefire-reports/`.
- **Bộ Test Case tổng hợp:** `Documents/Test-Cases.xlsx` và `Documents/Test-Cases.pdf`.

---

## 8. Cách cấu hình GitHub & Chạy GitHub Actions
1. Tạo repository mới trên GitHub (ví dụ `LaptopStore-ASM`).
2. Khởi tạo Git ở thư mục gốc `LaptopStore-ASM` và đẩy mã nguồn lên nhánh `main`:
   ```bash
   git init
   git add .
   git commit -m "Complete LaptopStore-ASM project (Y1-Y6)"
   git branch -M main
   git remote add origin https://github.com/<username>/LaptopStore-ASM.git
   git push -u origin main
   ```
3. Mở tab **Actions** trên GitHub Repository:
   - Workflow **Laptop Store - Maven Unit & Selenium Tests** (`.github/workflows/maven-tests.yml`) sẽ tự động chạy khi có `push` hoặc `pull_request`.
   - Có thể bấm **Run workflow** (nhờ `workflow_dispatch`) để chọn chạy toàn bộ (`all`) hoặc chỉ `smoke`.
   - Sau khi workflow hoàn tất, kéo xuống mục **Artifacts** để tải `unit-test-and-jacoco-reports` và `selenium-extent-reports`.

---

## 9. Cấu trúc Thư mục Dự án

```text
LaptopStore-ASM/
├── Website/                    # Y1: Ứng dụng Web HTML5 + CSS3 + JS + LocalStorage
│   ├── index.html
│   ├── products.html
│   ├── product-detail.html
│   ├── login.html
│   ├── register.html
│   ├── admin.html
│   ├── cart.html
│   ├── checkout.html           # Xác nhận đơn & VietQR/COD (DEMO)
│   ├── order-success.html      # Trang xác nhận sau thanh toán
│   ├── orders.html             # Đơn hàng của tôi (theo user)
│   ├── css/style.css
│   ├── js/                     # data, storage, validation, auth, products, cart, ui, theme, toast, orders
│   └── assets/                 # Logo, banner và 19 file ảnh (.jpg studio + .svg dự phòng)
├── LaptopStore-UnitTest/       # Y3: Dự án Maven Unit Test (JUnit 5 + JaCoCo)
├── LaptopStore-SeleniumTest/   # Y4: Dự án Maven Selenium POM + ExtentReports
├── Documents/                  # Y2: Business Rules, Test Plan, Test Cases, RAG Retriever
├── AI-Evidence/                # Y6: Minh chứng sử dụng AI qua 5 công đoạn + RAG Log
├── Reports/                    # Báo cáo JaCoCo, ExtentReports HTML và Screenshots
├── .github/workflows/          # Y5: CI/CD Workflow (maven-tests.yml)
├── CHECKLIST-ASM.md            # Checklist đối chiếu hoàn thành Y1-Y6
├── HUONG-DAN-BAO-VE.md         # Tài liệu lý thuyết & Q&A bảo vệ
└── README.md
```

---

## 10. Các Chức năng Đã Hoàn thành & Kết quả Kiểm thử Thực tế
- **Giao diện Sáng / Tối (Light Mode & Dark Mode):** Nút chuyển đổi có icon mặt trời/mặt trăng trên thanh điều hướng (`#btn-theme-toggle`), tự lưu trạng thái qua `localStorage` (`laptopstore_theme`) và giữ nguyên trên toàn bộ **10 trang** (7 trang gốc + `checkout.html`, `order-success.html`, `orders.html`) khi tải lại hoặc chuyển trang.
- **Trang chủ & Danh sách sản phẩm:** Logo gradient, Navbar kính mờ sticky (có menu hamburger trên mobile), Banner Flagship với ảnh studio thực tế, khu vực **Thương hiệu nổi bật**, **Sản phẩm bán chạy**, **Banner Khuyến mãi**, **Sản phẩm nổi bật**, thanh cam kết dịch vụ, tìm kiếm theo tên/mã, lọc theo 7 thương hiệu (hỗ trợ `?brand=...`), sắp xếp giá tăng/giảm, chip thông số CPU/RAM/SSD/GPU, giá gốc/giảm giá.
- **Đăng ký & Đăng nhập:** Kiểm tra bỏ trống, định dạng email, chống trùng email/username, chính sách mật khẩu mạnh (`>= 8` ký tự gồm hoa, thường, số, ký tự đặc biệt), xác nhận mật khẩu, phân quyền Admin/User, chuyển hướng theo vai trò, đăng xuất.
- **Quản lý sản phẩm (Admin CRUD Dashboard):** 3 thẻ thống kê (Số SP `/8`, Tổng tồn kho, **Tổng giá trị tồn kho**), thêm/sửa/xóa có modal xác nhận, tìm kiếm + **lọc theo thương hiệu ngay trên Admin**, ảnh thumbnail, gợi ý ảnh mẫu (`datalist`), chặn mã trùng, tên trống, giá `<= 0`, tồn kho âm và giới hạn tối đa **8 sản phẩm**.
- **Giỏ hàng & Thanh toán DEMO (`cart.html`, `checkout.html`, `order-success.html`, `orders.html`):** Cả **User** và **Admin** đều có thể đặt hàng; tăng/giảm số lượng, nút *"Tiến hành thanh toán"*, kiểm tra thông tin nhận hàng & tồn kho, tạo mã đơn `ORD-YYYYMMDD-XXX` (kèm `idempotencyKey` chống đặt trùng). Với **VietQR DEMO**, tự sinh một mã **QR SVG động** riêng thay đổi theo mã đơn và mỗi phiên thanh toán (không dùng ảnh QR cố định và không giả thông tin ngân hàng thật). Khi người mua bấm **"Đã thanh toán"** và xác nhận hộp thoại, hệ thống tự động chuyển `PAID_DEMO` + `PROCESSING`, sinh mã giao dịch `TXN-DEMO-...`, trừ tồn kho 1 lần, xóa đúng sản phẩm đã mua khỏi giỏ và chuyển sang trang đặt hàng thành công.
- **Quản lý đơn hàng Admin (`admin.html`):** Admin nhìn thấy đơn hàng ngay sau khi đặt và tự động thấy `PAID_DEMO` / `PROCESSING` khi khách xác nhận thanh toán (không cần duyệt thủ công); có 4 thẻ thống kê (doanh thu chỉ tính các đơn `PAID_DEMO` hợp lệ chưa hủy), tìm kiếm/lọc tách biệt TT thanh toán & TT giao hàng, cập nhật tiến độ giao hàng và hủy đơn tự động hoàn tồn kho.
- **Hệ thống Toast Notification (`js/toast.js`):** Dùng chung toàn website ở góc dưới bên phải, 4 trạng thái (xanh lá/đỏ/vàng/xanh dương), icon SVG, nút `×`, tự ẩn ~3.2s, xếp chồng không đè, hỗ trợ Light/Dark Mode, Responsive và không dùng `alert()`.

### Tóm tắt kết quả chạy thử thực tế gần nhất
| Bộ kiểm thử | Lệnh chạy | Passed | Failed | Skipped | Báo cáo |
|---|---|---:|---:|---:|---|
| Unit Test (`LaptopStore-UnitTest`) | `mvn clean test` | 61 | 0 | 0 | `Reports/jacoco/index.html` *(100% class, 86.20% line)* |
| Unit Smoke Test (`-Dgroups=smoke`) | `mvn test -Dgroups=smoke` | 9 | 0 | 0 | Surefire console |
| Selenium UI Test (`LaptopStore-SeleniumTest`) | `mvn clean test -Dheadless=true` | 37 | 0 | 0 | `Reports/Selenium-ExtentReport.html` |
| Selenium Smoke Test (`-Dgroups=smoke`) | `mvn test -Dgroups=smoke -Dheadless=true` | 11 | 0 | 0 | Surefire console *(báo cáo smoke riêng không ghi đè ExtentReport 37 test)* |

> **Lưu ý môi trường trên máy hiện tại:** OpenJDK 17 (`C:\Users\ENDLESS\.tools\jdk-17-dist\jdk-17.0.21.1+2`) và Apache Maven 3.9.9 (`C:\Users\ENDLESS\.tools\maven-dist\apache-maven-3.9.9`) đã được cài đặt cục bộ. Nếu mở PowerShell mới mà chưa cấu hình biến môi trường hệ thống, chạy trước:
> ```powershell
> $env:JAVA_HOME = 'C:\Users\ENDLESS\.tools\jdk-17-dist\jdk-17.0.21.1+2'
> $env:MAVEN_HOME = 'C:\Users\ENDLESS\.tools\maven-dist\apache-maven-3.9.9'
> $env:PATH = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:PATH"
> ```

- **Quy cách đóng gói nộp LMS:** Khi nén nộp bài lên LMS, đổi tên file zip theo định dạng của giảng viên: `<TenSinhVien>_<MaMon>_Assignment.zip`.
