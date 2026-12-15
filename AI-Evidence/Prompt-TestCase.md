# Minh chứng Sử dụng AI (Y6) – Thiết kế Test Case với Gen AI + RAG

## 1. Thông tin Quy trình RAG
- **Trợ lý AI:** Gemini 4 Hydrogen (XHigh)
- **Nguồn tri thức:** `Documents/Business-Rules.md`
- **Log truy xuất thực tế:** `AI-Evidence/RAG-Context-Log.md` (truy xuất Top-K theo query của từng nhóm chức năng Đăng ký, Đăng nhập, CRUD Sản phẩm, Giỏ hàng).

---

## 2. Prompt đã sử dụng (cho nhóm Đăng ký, Đăng nhập, CRUD & Giỏ hàng)

```text
Dựa trên các Business Rules đã được truy xuất từ RAG bên dưới, hãy thiết kế bộ Test Case chi tiết dạng bảng (11 cột: Test Case ID, Tên Test Case, Chức năng, Mục tiêu kiểm thử, Điều kiện tiên quyết, Dữ liệu đầu vào, Các bước thực hiện, Kết quả mong đợi, Kết quả thực tế, Trạng thái, Ghi chú kỹ thuật).

[NGỮ CẢNH RAG]
- BR-01: Tối đa 8 sản phẩm; dữ liệu seed khởi tạo 7 sản phẩm (LP001..LP007) thuộc 7 hãng.
- BR-02: Mã SP không được trống, không trùng (3-20 ký tự [A-Z0-9-]).
- BR-03: Tên SP không trống, 3-120 ký tự.
- BR-05: Giá > 0.
- BR-06: Stock >= 0.
- BR-07: Chỉ ADMIN được CRUD trên admin.html.
- BR-08..BR-11: Quy tắc Đăng ký (họ tên, email hợp lệ & không trùng, username, mật khẩu >= 8 ký tự gồm hoa/thường/số/đặc biệt, xác nhận mật khẩu) và Đăng nhập (username/email, sai mật khẩu, không tồn tại, chuyển hướng, đăng xuất).
- BR-12: Giỏ hàng không vượt tồn kho, giảm về 0 tự xóa, tính tổng tiền.

Áp dụng đầy đủ kỹ thuật: Phân vùng tương đương (EP), Phân tích giá trị biên (BVA), Bảng quyết định, Kiểm thử trạng thái và Ngoại lệ.
```

---

## 3. Phiên bản AI Tạo ra Ban đầu vs Phiên bản Chỉnh sửa

### 3.1. Những điểm AI sinh ra ban đầu (nháp)
- AI sinh được các ca kiểm thử chính cho Đăng ký, Đăng nhập, CRUD và Giỏ hàng.
- **Tuy nhiên có 4 điểm chưa chuẩn ở bản nháp đầu tiên:**
  1. **Mâu thuẫn dữ liệu seed vs test case Thêm mới:** AI gợi ý khởi tạo sẵn 8 sản phẩm mẫu trong `data.js`, nhưng đồng thời lại viết test case `CRUD-02` *"Thêm sản phẩm mới thành công"* ở trạng thái mặc định -> nếu chạy thật sẽ bị `BR-01` chặn ngay!
  2. **Thông báo lỗi mong đợi không khớp từng ký tự với code:** AI viết kiểu mô tả chung ("Báo lỗi mật khẩu yếu", "Báo lỗi giá sai") nên Selenium khó assert chính xác.
  3. **Thiếu ánh xạ Test Case ID sang Unit Test JUnit 5:** Bản đầu chỉ có UI test cases mà chưa liệt kê đủ Test Case cho các lớp Java Unit Test (`ProductValidator`, `ProductService`, `UserService`, `AuthService`, `CartService`) theo yêu cầu Phần V.2.
  4. **Trạng thái kết quả:** Bản nháp đánh dấu sẵn chữ "Pass" giả định trước khi chạy code.

### 3.2. Các chỉnh sửa đã thực hiện (trong `Documents/Test-Cases.xlsx` & `Documents/Test-Cases.pdf`)
1. **Chốt dữ liệu seed là 7 sản phẩm (`LP001`–`LP007`, đủ 7 hãng):** Giúp `CRUD-02` thêm `LP008` (7 → 8) hoạt động tự nhiên ở trạng thái mặc định, và `CRUD-06` thêm `LP009` kiểm chứng chính xác giới hạn 8 sản phẩm (`BR-01`).
2. **Chuẩn hóa 100% thông báo lỗi (Expected Result):** Khớp nguyên văn thông báo trong `validation.js`, `ProductValidator.java`, `AuthValidator.java`, `CartService.java` (ví dụ: `"Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm."`).
3. **Bổ sung đầy đủ 31 Test Case Unit Test (`UTC-PV-01..06`, `UTC-PS-01..08`, `UTC-US-01..03`, `UTC-AU-01..09`, `UTC-CT-01..05`)** bên cạnh **27 Test Case UI Selenium (`REG-01..08`, `LOG-01..08`, `CRUD-01..10`, `CART-01`)** — tất cả ánh xạ 1-1 với các method trong code Java.
4. **Chống báo cáo giả:** Dùng script `Documents/generate_test_docs.py` phân tích trực tiếp file kết quả `TEST-*.xml` của Maven Surefire để điền cột *Kết quả thực tế* và *Trạng thái (Pass/Fail)*.
