# CHECKLIST HOÀN THÀNH ASSIGNMENT – KIỂM THỬ NÂNG CAO CÙNG AI (JAVA)

> Nguyên tắc cập nhật: **Chỉ đánh dấu `[x]` khi tính năng đã hoàn thiện, đã chạy kiểm tra thực tế và có minh chứng cụ thể.**

- [x] Y1 – Website hoàn chỉnh (HTML5/CSS3/JS/LocalStorage: 7 trang gốc + `checkout.html`, `order-success.html`, `orders.html`, Light/Dark Mode + Gradient + Responsive, ảnh studio `.jpg`, 7 sản phẩm seed <= 8 tối đa, quy trình thanh toán VietQR/COD DEMO, Quản lý đơn hàng Admin & Đơn hàng của tôi, Toast Notification dùng chung).
- [x] Y2 – Test Plan và Test Case (`Test-Plan.docx`, `Test-Cases.xlsx`, `Test-Cases.pdf` đầy đủ **81 Test Case** ánh xạ 1-1 với XML thực tế: 37 Selenium + 44 Unit).
- [x] Y2 – Gen AI + RAG (quy trình truy xuất TF-IDF từ `Business-Rules.md` qua `rag_retriever.py` & `rag_generate_prompts.py` -> `RAG-Context-Log.md`).
- [x] Y2 – Prompt và bản chỉnh sửa (`AI-Evidence/Prompt-TestPlan.md`, `AI-Evidence/Prompt-TestCase.md`).
- [x] Y3 – JUnit 5 Unit Testing (`LaptopStore-UnitTest`, cấu hình Maven + JUnit 5 + JaCoCo).
- [x] Y3 – Đã thực thi Unit Test (`mvn clean test` Pass **61/61 tests**, 0 Failed, 0 Skipped gồm 13 test mới trong `OrderServiceTest`; đã xuất & đồng bộ báo cáo JaCoCo **86.20% line**).
- [x] Y4 – Selenium WebDriver (`LaptopStore-SeleniumTest`, POM + ExtentReports + Screenshot on fail; **37/37 Passed** gồm `ThemeAndResponsiveTest` và `OrderCheckoutAndToastTest`).
- [x] Y4 – Kiểm thử đăng ký (8/8 kịch bản trong `RegisterTest` Passed).
- [x] Y4 – Kiểm thử đăng nhập (8/8 kịch bản trong `LoginTest` Passed: đúng, sai mật khẩu, không tồn tại, bỏ trống, thông báo lỗi, chuyển hướng, đăng xuất).
- [x] Y4 – Kiểm thử CRUD (10/10 kịch bản trong `AdminProductCrudTest` Passed: hiển thị, thêm, trùng mã, thiếu tên, giá=0, vượt 8 SP, sửa, xóa, tìm kiếm, kiểm tra dữ liệu sau sửa).
- [x] Y5 – Source code GitHub (đã cài Git `2.56.1.windows.2`, đã cấu hình `origin` `https://github.com/linhknqtd01653-stack/-LaptopStore-ASM.git` kèm `.gitignore` sạch sẽ, đã giữ commit gốc `88b8f71` trên nhánh `main` và sẵn sàng cập nhật lên GitHub).
- [x] Y5 – GitHub Actions (`.github/workflows/maven-tests.yml`, đã kiểm chứng cấu trúc YAML và chạy thử các lệnh `mvn` tương ứng).
- [x] Y5 – Smoke Test (đã chạy lại thực tế `-Dgroups=smoke`: Unit Test **9/9 Passed**, Selenium Test **11/11 Passed**, 0 Failed, 0 Skipped).
- [x] Y5 – Upload Test Report Artifacts (đã cấu hình `actions/upload-artifact@v4` với `if: always()` upload `surefire-reports/`, `jacoco/`, `Reports/`).
- [x] Y6 – Minh chứng sử dụng AI đầy đủ (`AI-Evidence/`: `Prompt-TestPlan.md`, `Prompt-TestCase.md`, `AI-Code-vs-Final-Code.md`, `Debug-Logs.md` + ảnh debug thật, `GitHub-Actions-AI.md`, `Code-Review.md`, `RAG-Context-Log.md`).
- [x] README và hướng dẫn bảo vệ (`README.md`, `HUONG-DAN-BAO-VE.md`).
- [x] Đã kiểm tra và chạy thử toàn bộ dự án (Unit Test **61/61 Passed** + JaCoCo 86.20% line, Selenium Test **37/37 Passed** + ExtentReports, kiểm chứng QR DEMO động, tự động `PAID_DEMO`, Toast Notification, Light/Dark Mode & Responsive, **81/81 Test Cases** Pass khớp thực tế).
