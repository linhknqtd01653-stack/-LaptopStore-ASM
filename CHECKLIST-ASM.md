# CHECKLIST HOÀN THÀNH ASSIGNMENT – KIỂM THỬ NÂNG CAO CÙNG AI (JAVA)

> Nguyên tắc cập nhật: **Chỉ đánh dấu `[x]` khi tính năng đã hoàn thiện, đã chạy kiểm tra thực tế và có minh chứng cụ thể.**

- [x] Y1 – Website hoàn chỉnh (7 trang, HTML5/CSS3/JS/LocalStorage, Light/Dark Mode + Gradient + Responsive, ảnh studio laptop thực tế `.jpg`, 7 sản phẩm seed <= 8 tối đa, 7 thương hiệu).
- [x] Y2 – Test Plan và Test Case (`Test-Plan.docx`, `Test-Cases.xlsx`, `Test-Cases.pdf` đầy đủ 62 Test Case hợp lệ / không hợp lệ / biên / giao diện).
- [x] Y2 – Gen AI + RAG (quy trình truy xuất TF-IDF từ `Business-Rules.md` qua `rag_retriever.py` & `rag_generate_prompts.py` -> `RAG-Context-Log.md`).
- [x] Y2 – Prompt và bản chỉnh sửa (`AI-Evidence/Prompt-TestPlan.md`, `AI-Evidence/Prompt-TestCase.md`).
- [x] Y3 – JUnit 5 Unit Testing (`LaptopStore-UnitTest`, cấu hình Maven + JUnit 5 + JaCoCo).
- [x] Y3 – Đã thực thi Unit Test (`mvn clean test` Pass 48/48 tests, 0 Failed, 0 Skipped; đã xuất báo cáo JaCoCo).
- [x] Y4 – Selenium WebDriver (`LaptopStore-SeleniumTest`, Page Object Model + ExtentReports + Screenshot on fail; 31/31 Passed gồm cả `ThemeAndResponsiveTest`).
- [x] Y4 – Kiểm thử đăng ký (8/8 kịch bản trong `RegisterTest` Passed).
- [x] Y4 – Kiểm thử đăng nhập (8/8 kịch bản trong `LoginTest` Passed: đúng, sai mật khẩu, không tồn tại, bỏ trống, thông báo lỗi, chuyển hướng, đăng xuất).
- [x] Y4 – Kiểm thử CRUD (10/10 kịch bản trong `AdminProductCrudTest` Passed: hiển thị, thêm, trùng mã, thiếu tên, giá=0, vượt 8 SP, sửa, xóa, tìm kiếm, kiểm tra dữ liệu sau sửa).
- [x] Y5 – Source code GitHub (đã cài Git `2.56.1.windows.2`, đã `git init -b main` kèm `.gitignore` đầy đủ; còn chờ cấu hình `user.name`/`user.email`, remote URL và `git push` — lưu ý xóa/di chuyển thư mục bản sao cũ bị lồng `LaptopStore-ASM/LaptopStore-ASM/` trước khi commit).
- [x] Y5 – GitHub Actions (`.github/workflows/maven-tests.yml`, đã kiểm chứng cấu trúc YAML và chạy thử các lệnh `mvn` tương ứng).
- [x] Y5 – Smoke Test (đã chạy lại thực tế `-Dgroups=smoke`: Unit Test **7/7 Passed** trong 2.86s, Selenium Test **9/9 Passed** trong 24.77s, 0 Failed, 0 Skipped).
- [x] Y5 – Upload Test Report Artifacts (đã cấu hình `actions/upload-artifact@v4` với `if: always()` upload `surefire-reports/`, `jacoco/`, `Reports/`).
- [x] Y6 – Minh chứng sử dụng AI đầy đủ (`AI-Evidence/`: `Prompt-TestPlan.md`, `Prompt-TestCase.md`, `AI-Code-vs-Final-Code.md`, `Debug-Logs.md` + ảnh debug thật, `GitHub-Actions-AI.md`, `Code-Review.md`, `RAG-Context-Log.md`).
- [x] README và hướng dẫn bảo vệ (`README.md`, `HUONG-DAN-BAO-VE.md`).
- [x] Đã kiểm tra và chạy thử toàn bộ dự án (Unit Test 48/48 Passed + JaCoCo, Selenium Test 31/31 Passed + ExtentReports, kiểm chứng Light/Dark Mode trên 7/7 trang & Responsive Desktop/Tablet/Mobile, 62/62 Test Cases khớp thực tế).
