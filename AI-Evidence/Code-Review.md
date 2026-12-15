# Minh chứng Sử dụng AI (Y6) – Tối ưu & Code Review

## 1. Prompt yêu cầu AI Review Code

```text
Hãy review toàn bộ mã nguồn của dự án LaptopStore-UnitTest và LaptopStore-SeleniumTest dựa trên các log biên dịch, kết quả JaCoCo và các chuẩn kỹ thuật JUnit 5 / Selenium POM:
1. Kiểm tra cảnh báo biên dịch (deprecation / compiler warning) nếu có.
2. Kiểm tra rủi ro bất ổn định (flaky tests) khi chạy Selenium UI.
3. Kiểm tra độ bao phủ kiểm thử (JaCoCo) các lớp Service và Validator.
4. Đề xuất danh sách cải tiến cụ thể kèm đánh giá mức độ ưu tiên.
```

---

## 2. Danh sách Đề xuất từ AI & Quyết định Thực hiện

| # | Đề xuất của AI | Phân tích kỹ thuật | Quyết định | Lý do & Hành động cụ thể |
|---|---|---|---|---|
| 1 | Thay `getAttribute("readonly")` trong `AdminProductPage.java` bằng `getDomProperty("readOnly")` | Trong quá trình biên dịch Maven (`javac 17`), xuất hiện cảnh báo: `AdminProductPage.java: Some input files use or override a deprecated API` do Selenium 4.27 khuyến nghị tách `getDomAttribute` / `getDomProperty` | **Chấp nhận** | Cải thiện tuân thủ API Selenium 4.27 mới nhất và loại bỏ compiler deprecation warning |
| 2 | Bổ sung `wait.until(ExpectedConditions.urlContains("login.html"))` trong `BasePage.logoutIfPresent()` | Khi đăng xuất trong `LOG-07`, trình duyệt điều hướng về `login.html`; nếu thao tác form ngay có thể gây race condition | **Chấp nhận** | Đã bổ sung trực tiếp vào `BasePage.java`, đảm bảo ổn định 100% khi chuyển trang |
| 3 | Tắt HTML5 native validation (`novalidate`) trên các form đăng ký, đăng nhập, admin | HTML5 tooltip chặn sự kiện `submit` khiến test case kiểm tra thông báo lỗi trên DOM thất bại | **Chấp nhận** | Đã thêm `novalidate` trên `register.html`, `login.html`, `admin.html` |
| 4 | Đặt `<workingDirectory>${project.basedir}</workingDirectory>` trong `LaptopStore-SeleniumTest/pom.xml` | Chạy `mvn -f ...` từ thư mục khác làm sai đường dẫn tương đối `../Website` và `../Reports` | **Chấp nhận** | Đã cấu hình chuẩn trong `maven-surefire-plugin` |
| 5 | Thêm `selenium-devtools-v159` để tắt log `WARNING: Unable to find version of CDP` | Trình duyệt cài trên máy ở phiên bản 159 mới hơn bản devtools đi kèm Selenium 4.27.0 | **Từ chối (Giữ nguyên)** | Đây chỉ là cảnh báo không bắt buộc của CDP (WebDriver W3C vẫn chạy hoàn toàn bình thường); không tồn tại artifact `selenium-devtools-v159` cho phiên bản 4.27.0 trên Maven Central |
| 6 | Tách `ProductService` trong `LaptopStore-UnitTest` dùng JDBC/MySQL | Đề xuất lưu dữ liệu Unit Test xuống MySQL | **Từ chối** | Sai mục tiêu Unit Testing (Unit Test cần chạy nhanh, cô lập in-memory không phụ thuộc CSDL ngoài) và website chạy bằng LocalStorage |
