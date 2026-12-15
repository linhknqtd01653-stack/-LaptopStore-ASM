# Minh chứng Sử dụng AI (Y6) – Viết GitHub Actions CI/CD Workflow

## 1. Prompt đã sử dụng với AI

```text
Hãy viết file GitHub Actions workflow `.github/workflows/maven-tests.yml` cho dự án LaptopStore-ASM gồm 2 module Maven độc lập (LaptopStore-UnitTest và LaptopStore-SeleniumTest) và thư mục Website/ chứa trang web tĩnh HTML/JS.

Yêu cầu:
1. Chạy tự động khi push và pull_request trên nhánh main, master.
2. Hỗ trợ chạy thủ công (workflow_dispatch) với tùy chọn chạy toàn bộ (all) hoặc chỉ Smoke Test (smoke).
3. Cài đặt Java 17 (Temurin) có cache Maven.
4. Job 1: Chạy Unit Test + xuất báo cáo JaCoCo, upload artifact.
5. Job 2: Khởi động HTTP server phục vụ thư mục Website/ ở cổng 8080, kiểm tra Google Chrome, chạy nhóm Smoke Test (-Dgroups=smoke) và toàn bộ Selenium Test ở chế độ headless, upload ExtentReport & screenshot lên Artifacts (kể cả khi test fail).
6. Có bước thông báo lỗi vào GitHub Step Summary nếu test thất bại.
```

---

## 2. File YAML Hoàn chỉnh (`.github/workflows/maven-tests.yml`)

File thực tế được lưu tại [maven-tests.yml](file:///C:/Users/ENDLESS/.gemini/antigravity/scratch/LaptopStore-ASM/.github/workflows/maven-tests.yml).

---

## 3. Giải thích Chi tiết Từng Bước trong Workflow

1. **Trigger (`on:`):**
   - `push` & `pull_request` trên nhánh `main`, `master`: tự động kích hoạt quy trình kiểm thử mỗi khi có code mới.
   - `workflow_dispatch`: cho phép sinh viên/giảng viên bấm chạy tay trên giao diện GitHub và chọn `test_mode` (`all` hoặc `smoke`).

2. **Job 1 (`unit-tests`):**
   - Chạy trên `ubuntu-latest`.
   - `actions/checkout@v4`: lấy toàn bộ mã nguồn dự án về runner.
   - `actions/setup-java@v4`: cài OpenJDK 17 (`temurin`) và bật `cache: maven` để tăng tốc tải thư viện.
   - `Run Unit Tests`: chạy `mvn -B test -Dgroups=smoke` nếu chọn chế độ Smoke, ngược lại chạy `mvn -B clean test` (tự sinh cả Surefire XML và báo cáo JaCoCo HTML nhờ cấu hình trong `pom.xml`).
   - `Upload Unit Test & JaCoCo Reports` với điều kiện `if: always()`: đảm bảo dù test Pass hay Fail, báo cáo `surefire-reports/` và `site/jacoco/` vẫn được tải lên Artifacts.
   - `Notify on Unit Test Failure` với điều kiện `if: failure()`: xuất cảnh báo `::error::` và tóm tắt lỗi vào `$GITHUB_STEP_SUMMARY`.

3. **Job 2 (`selenium-tests` – phụ thuộc `needs: unit-tests`):**
   - Chỉ chạy khi Unit Test đã đạt (hoặc có thể kiểm tra ngay sau Job 1).
   - `Verify Google Chrome installation`: kiểm tra trình duyệt `google-chrome` cài sẵn trên runner `ubuntu-latest`.
   - `Start Static HTTP Server for Website`: dùng `python3 -m http.server 8080 --directory Website` chạy nền và vòng lặp `curl` chờ cổng `8080` phản hồi 200 OK (tối đa 15 giây) trước khi chạy Selenium.
   - `Run Smoke Test Group (Selenium)`: chạy riêng các bài kiểm thử cốt lõi gắn `@Tag("smoke")` qua lệnh `mvn -B test -Dgroups=smoke -Dheadless=true -Dbase.url=http://127.0.0.1:8080`.
   - `Run Full Selenium Regression Suite`: chạy toàn bộ test suite Selenium nếu `test_mode` không phải `'smoke'`.
   - `Upload Selenium ExtentReports & Screenshots` (`if: always()`): đính kèm thư mục `Reports/` (chứa `Selenium-ExtentReport.html` và ảnh lỗi `screenshots/*.png`) cùng XML Surefire lên Artifacts.
   - `Notify on Selenium Test Failure` (`if: failure()`): ghi thông báo lỗi vào GitHub Step Summary kèm hướng dẫn tải Artifact xem ảnh màn hình.
