# Minh chứng Sử dụng AI (Y6) – Thiết kế Test Plan với Gen AI + RAG

## 1. Thông tin Công cụ & Nguồn Tri thức RAG
- **Trợ lý AI sử dụng:** Gemini 4 Hydrogen (XHigh)
- **Tài liệu nguồn (Knowledge Base):** `Documents/Business-Rules.md` (13 quy tắc từ `BR-01` đến `BR-13`)
- **Công cụ truy xuất RAG:** `Documents/rag_retriever.py` & `Documents/rag_generate_prompts.py` (kết quả truy xuất thực tế lưu tại `AI-Evidence/RAG-Context-Log.md`).

---

## 2. Prompt đã sử dụng (đã ghép RAG Context)

```text
Bạn là QA Lead. Dựa TRỰC TIẾP vào các quy tắc nghiệp vụ (Business Rules) được truy xuất từ tài liệu hệ thống dưới đây, hãy lập một Test Plan ngắn gọn nhưng đầy đủ 13 mục chuẩn cho dự án Website bán laptop Laptop Store:

[NGỮ CẢNH TRUY XUẤT TỪ RAG - TOP 8 RULES]
- BR-01: Giới hạn tối đa 8 sản phẩm (MAX_PRODUCTS = 8), không tạo sản phẩm thứ 9.
- BR-05: Giá sản phẩm phải lớn hơn 0.
- BR-06: Số lượng tồn kho không được âm (stock >= 0).
- BR-07: Chỉ ADMIN được phép CRUD trên admin.html; USER/GUEST bị chặn.
- BR-08..BR-10: Đăng ký kiểm tra rỗng, định dạng email, trùng email/username, mật khẩu >= 8 ký tự (hoa, thường, số, ký tự đặc biệt), xác nhận mật khẩu khớp.
- BR-11: Đăng nhập bằng username/email, chuyển hướng ADMIN -> admin.html, USER -> index.html, đăng xuất.
- BR-12: Giỏ hàng cộng dồn số lượng, tổng tiền = Σ(price * qty), không vượt tồn kho.
- BR-13: Tìm kiếm tên, lọc thương hiệu (7 hãng), sắp xếp giá tăng/giảm.

Yêu cầu Test Plan có: Giới thiệu, Mục tiêu, Phạm vi (In/Out-of-Scope), Chiến lược (JUnit 5 + JaCoCo + Selenium POM + Smoke Test), Công cụ, Môi trường, Nhân sự, Tiến độ, Tiêu chí bắt đầu/kết thúc, Rủi ro & Biện pháp xử lý.
```

---

## 3. Phiên bản AI Tạo ra Ban đầu (Tóm tắt)
Bản nháp ban đầu của AI đã liệt kê được khung 13 mục của Test Plan, đề xuất dùng JUnit 5, JaCoCo, Selenium WebDriver, Maven, ExtentReports và đề cập chung chung các rủi ro về môi trường trình duyệt. Tuy nhiên bản nháp đầu còn có một số điểm chưa sát với dự án thực tế:
1. Ghi công cụ chung chung ("dùng Selenium + ChromeDriver tải thủ công" và "server Node.js/Apache" không có trong cấu hình dự án).
2. Mục **Tiêu chí kết thúc (Exit Criteria)** để tỷ lệ Pass cố định chung chung thay vì gắn với số lượng test thực tế của dự án và cấu trúc báo cáo XML/JaCoCo/ExtentReports.
3. Chưa nêu rõ cách giải quyết rủi ro xung đột trạng thái `LocalStorage` khi chạy nối tiếp nhiều test case Selenium.
4. Chưa đề cập tới rủi ro HTML5 native validation (`required`, `type="email"`) chặn không cho JS hiển thị thông báo lỗi trên DOM.

---

## 4. Phiên bản Đã Chỉnh sửa (Áp dụng vào `Documents/Test-Plan.docx`)

Các chỉnh sửa quan trọng đã thực hiện khi hoàn thiện `Documents/Test-Plan.docx`:
1. **Cập nhật đúng kiến trúc & công cụ thực tế:**
   - Java OpenJDK 17 (Temurin 17.0.21), Apache Maven 3.9.9, JUnit 5 (5.11.4), JaCoCo (0.8.12), Selenium WebDriver (4.27.0 – dùng Selenium Manager tích hợp thay vì cấu hình thủ công), ExtentReports (5.1.2).
   - Xác định rõ môi trường chạy web: `com.sun.net.httpserver.HttpServer` tích hợp khi chạy Maven local và `python3 -m http.server 8080` trên Ubuntu CI.
2. **Bổ sung Rủi ro & Biện pháp kỹ thuật sát thực tế:**
   - Thêm biện pháp xóa và seed lại `LocalStorage` trong `@BeforeEach` của `BaseTest.java` để đảm bảo tính độc lập tuyệt đối giữa các Selenium test.
   - Ghi rõ biện pháp dùng `novalidate` trên các `<form>` HTML để quy tắc nghiệp vụ JS xử lý đồng nhất thông báo lỗi.
3. **Liên kết Exit Criteria với số liệu thực thi thực tế:**
   - Script `Documents/generate_test_docs.py` tự động đọc kết quả thực từ `surefire-reports/TEST-*.xml` để điền vào phần Exit Criteria của `Test-Plan.docx`.
