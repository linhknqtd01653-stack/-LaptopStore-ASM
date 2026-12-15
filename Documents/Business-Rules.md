# Tài liệu Quy tắc Nghiệp vụ (Business Rules) – Laptop Store

Tài liệu này là **Nguồn chân lý duy nhất (Single Source of Truth)** cho toàn bộ hệ thống **Laptop Store**, bao gồm:
1. Ứng dụng Website (HTML5 / CSS3 / JavaScript / LocalStorage).
2. Dự án Unit Test (`LaptopStore-UnitTest` – Java / JUnit 5 / JaCoCo).
3. Dự án kiểm thử tự động UI (`LaptopStore-SeleniumTest` – Selenium WebDriver / POM / ExtentReports).
4. Bộ tài liệu Test Plan, Test Case và nguồn tri thức cho quy trình **Gen AI + RAG**.

---

## 1. Danh mục Quy tắc Nghiệp vụ (BR-01 → BR-13)

### Nhóm A: Quản lý Sản phẩm (Product & Inventory Rules)

- **BR-01 – Giới hạn số lượng sản phẩm tối đa**
  - Hệ thống chỉ cho phép lưu trữ và hiển thị **tối đa 8 sản phẩm** (`MAX_PRODUCTS = 8`).
  - Không tạo thêm sản phẩm thứ 9 dưới mọi hình thức.
  - Khi danh sách đã đủ 8 sản phẩm, mọi yêu cầu thêm mới phải bị từ chối và hiển thị thông báo: `"Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm."`

- **BR-02 – Mã sản phẩm (Product ID / Code)**
  - Mã sản phẩm bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Tự động chuẩn hóa cắt khoảng trắng đầu/cuối và viết hoa (`trim().toUpperCase()`), độ dài từ 3 đến 20 ký tự, chỉ gồm chữ cái, số hoặc dấu gạch ngang (`^[A-Z0-9-]{3,20}$`).
  - Mã sản phẩm là duy nhất; không cho phép trùng lặp (so sánh không phân biệt hoa thường).
  - Nếu trùng mã khi thêm mới, báo lỗi: `"Mã sản phẩm đã tồn tại."`

- **BR-03 – Tên sản phẩm (Product Name)**
  - Bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Độ dài hợp lệ sau `trim()`: từ **3 đến 120 ký tự**.
  - Nếu bỏ trống, báo lỗi: `"Tên sản phẩm không được để trống."`
  - Nếu ngắn hơn 3 hoặc dài hơn 120 ký tự, báo lỗi: `"Tên sản phẩm phải từ 3 đến 120 ký tự."`

- **BR-04 – Thương hiệu (Brand)**
  - Bắt buộc chọn/nhập và thuộc một trong 7 thương hiệu được hỗ trợ:
    `ASUS`, `Dell`, `HP`, `Lenovo`, `Acer`, `MSI`, `MacBook`.
  - Nếu không thuộc danh sách hợp lệ, báo lỗi: `"Thương hiệu không hợp lệ. Vui lòng chọn thương hiệu được hỗ trợ."`

- **BR-05 – Giá bán (Price)**
  - Phải là số hợp lệ và **lớn hơn 0** (`price > 0`, đơn vị VND).
  - Không chấp nhận giá `<= 0`, rỗng hoặc không phải số.
  - Nếu vi phạm (`price <= 0`), báo lỗi: `"Giá sản phẩm phải lớn hơn 0."`

- **BR-06 – Số lượng tồn kho (Stock)**
  - Phải là số nguyên không âm (`stock >= 0`).
  - Nếu `stock < 0` hoặc không phải số nguyên hợp lệ, báo lỗi: `"Số lượng tồn kho không được âm."`

- **BR-07 – Phân quyền quản lý sản phẩm (CRUD Authorization)**
  - Chỉ tài khoản có vai trò `ADMIN` mới được phép truy cập trang quản lý (`admin.html`) và thực hiện các thao tác **Thêm (Create), Sửa (Update), Xóa (Delete)**.
  - Tài khoản `USER` hoặc khách chưa đăng nhập (`GUEST`) nếu cố truy cập trang quản trị phải bị chặn quyền và chuyển hướng về `login.html` (nếu chưa đăng nhập) hoặc `index.html` kèm thông báo `"Bạn không có quyền truy cập trang quản trị."`

---

### Nhóm B: Tài khoản, Đăng ký & Đăng nhập (Auth & User Rules)

- **BR-08 – Họ và tên & Tên đăng nhập (Full Name & Username)**
  - **Họ và tên (`fullName`)**: bắt buộc nhập, sau `trim()` có độ dài từ **2 đến 80 ký tự**. Nếu trống báo: `"Họ và tên không được để trống."`
  - **Tên đăng nhập (`username`)**: bắt buộc nhập, chỉ chứa chữ cái, chữ số, dấu gạch dưới `_`, độ dài từ **4 đến 30 ký tự** (`^[a-zA-Z0-9_]{4,30}$`). Không được trùng với tài khoản đã tồn tại (không phân biệt hoa thường).
  - Nếu trống báo: `"Tên đăng nhập không được để trống."`
  - Nếu sai định dạng báo: `"Tên đăng nhập phải từ 4-30 ký tự, chỉ gồm chữ, số và dấu gạch dưới."`
  - Nếu trùng báo: `"Tên đăng nhập đã tồn tại."`

- **BR-09 – Email đăng ký**
  - Bắt buộc nhập. Nếu trống báo: `"Email không được để trống."`
  - Phải đúng định dạng email chuẩn (`^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`). Nếu sai báo: `"Email không đúng định dạng."`
  - Không được trùng với email đã đăng ký trước đó (so sánh không phân biệt hoa thường). Nếu trùng báo: `"Email đã được sử dụng."`

- **BR-10 – Mật khẩu & Xác nhận mật khẩu (Password Policy)**
  - Mật khẩu bắt buộc nhập, độ dài từ **8 đến 50 ký tự**, không chứa khoảng trắng.
  - Phải chứa đồng thời ít nhất:
    - 1 chữ cái viết hoa (`A-Z`)
    - 1 chữ cái viết thường (`a-z`)
    - 1 chữ số (`0-9`)
    - 1 ký tự đặc biệt (`@$!%*?&#^()_+-=`)
  - Nếu vi phạm quy tắc mật khẩu báo: `"Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt."`
  - Xác nhận mật khẩu (`confirmPassword`) bắt buộc trùng khớp với `password`. Nếu không khớp báo: `"Mật khẩu xác nhận không khớp."`
  - Mọi tài khoản đăng ký mới qua trang Register mặc định có vai trò `USER`.

- **BR-11 – Đăng nhập, Chuyển hướng & Đăng xuất**
  - Người dùng nhập **Tên đăng nhập hoặc Email** (`identifier`) và **Mật khẩu** (`password`).
  - Không được bỏ trống `identifier` (`"Vui lòng nhập tên đăng nhập hoặc email."`) hoặc `password` (`"Vui lòng nhập mật khẩu."`).
  - Hệ thống tìm tài khoản theo `username` hoặc `email` (không phân biệt hoa thường):
    - Nếu không tìm thấy -> báo lỗi: `"Tài khoản không tồn tại."`
    - Nếu tìm thấy nhưng sai mật khẩu -> báo lỗi: `"Mật khẩu không chính xác."`
  - Đăng nhập thành công:
    - Lưu phiên đăng nhập hiện tại (`laptopstore_current_user`).
    - Nếu `role == "ADMIN"` -> chuyển hướng tới `admin.html`.
    - Nếu `role == "USER"` -> chuyển hướng tới `index.html`.
  - Đăng xuất: xóa `laptopstore_current_user` khỏi LocalStorage và chuyển về `login.html`.

---

### Nhóm C: Giỏ hàng & Tìm kiếm (Cart & Catalog Rules)

- **BR-12 – Quản lý Giỏ hàng (Shopping Cart)**
  - Chỉ được thêm sản phẩm đang tồn tại trong hệ thống và có `stock > 0`. Nếu `stock == 0` báo: `"Sản phẩm đã hết hàng."`
  - Khi thêm sản phẩm đã có trong giỏ hàng, số lượng được cộng dồn (`currentQty + addedQty`).
  - Số lượng đặt mua không được vượt quá tồn kho (`requestedQty <= product.stock`). Nếu vượt quá, giữ nguyên số lượng hợp lệ và báo lỗi: `"Số lượng vượt quá tồn kho hiện có."`
  - Tăng số lượng (`+`): tăng thêm 1 nếu `qty + 1 <= stock`; nếu chạm tồn kho báo `"Số lượng vượt quá tồn kho hiện có."`
  - Giảm số lượng (`-`): giảm đi 1; nếu giảm xuống `0` thì xóa sản phẩm khỏi giỏ hàng.
  - Cập nhật số lượng trực tiếp (`updateQuantity(productId, qty)`): nếu `qty < 0` báo lỗi `"Số lượng không được âm."`; nếu `qty == 0` thì xóa sản phẩm; nếu `qty > stock` báo `"Số lượng vượt quá tồn kho hiện có."`
  - Tổng tiền giỏ hàng = tổng `price * quantity` của tất cả sản phẩm trong giỏ.

- **BR-13 – Tìm kiếm, Lọc & Sắp xếp sản phẩm**
  - Tìm kiếm theo tên sản phẩm (tìm chuỗi con không phân biệt hoa thường sau `trim()`).
  - Lọc theo thương hiệu (`ALL` hiển thị tất cả; hoặc 1 trong 7 thương hiệu).
  - Sắp xếp theo giá: mặc định (`default`), tăng dần (`price_asc`), giảm dần (`price_desc`).
  - Các bộ lọc (tìm kiếm + thương hiệu + sắp xếp) hoạt động kết hợp với nhau trên tập sản phẩm hiện có (tối đa 8 sản phẩm).

---

### Nhóm D: Thanh toán DEMO, Đơn hàng, Tồn kho & Toast Notification

- **BR-14 – Quy trình Đặt hàng & QR DEMO động**
  - Cả tài khoản Khách hàng (`USER`) và Quản trị viên (`ADMIN`) đều có thể đặt hàng sau khi đăng nhập; kiểm tra họ tên (2–80 ký tự), SĐT Việt Nam (`^(0|\+84)\d{8,10}$`), địa chỉ (8–300 ký tự) và tồn kho thực tế.
  - Tạo mã đơn duy nhất dạng `ORD-YYYYMMDD-XXX`, kèm `idempotencyKey` chống đặt trùng và sinh mã phiên QR DEMO riêng (`demoQrToken`) cho từng đơn/lần thanh toán.
  - Với VietQR DEMO, tạo ngẫu nhiên mã QR SVG riêng thay đổi theo mã đơn hàng và mỗi lần tạo yêu cầu thanh toán mới; không dùng ảnh QR cố định và không tự tạo thông tin tài khoản ngân hàng thật. Ghi rõ **THANH TOÁN DEMO**.
  - Đơn hàng chưa xác nhận thanh toán (`PENDING` / `FAILED` / `CANCELLED`) phải **giữ nguyên giỏ hàng** và chưa trừ tồn kho.

- **BR-15 – Tự động xác nhận `PAID_DEMO` khi người mua bấm "Đã thanh toán"**
  - Sau khi người mua xác nhận hộp thoại trước khi hoàn tất, hệ thống tự động chuyển `paymentStatus = PAID_DEMO`, `orderStatus = PROCESSING`, ghi `paidAt`, sinh mã giao dịch DEMO duy nhất (`TXN-DEMO-YYYYMMDD-XXXXXX`), trừ tồn kho **đúng 1 lần** (`stockDeducted = true`) và xóa đúng sản phẩm đã mua khỏi giỏ hàng (`cartCleared = true`).
  - Không cho phép xác nhận thanh toán hoặc trừ kho 2 lần cho cùng 1 đơn.
  - Admin nhìn thấy đơn `PAID_DEMO` / `PROCESSING` ngay mà không cần duyệt thanh toán thủ công; Admin được cập nhật tiến độ giao hàng, hoàn thành (`COMPLETED` chỉ khi `PAID_DEMO`) hoặc hủy đơn (tự động hoàn tồn kho **đúng 1 lần** nếu đã trừ kho). Thống kê doanh thu chỉ tính các đơn `PAID_DEMO` hợp lệ (không bị hủy).

- **BR-16 – Phân quyền Xem đơn hàng & Tính bất biến dữ liệu**
  - Tách biệt `paymentStatus` (`PENDING`, `PAID_DEMO`, `FAILED`, `REFUNDED`) và `orderStatus` (`PENDING_CONFIRMATION`, `PROCESSING`, `SHIPPING`, `COMPLETED`, `CANCELLED`).
  - Khách hàng chỉ xem được đơn hàng thuộc `userId` của chính mình (`orders.html`, `order-success.html`).
  - Đơn hàng lưu bản chụp (`snapshot`) giá/tên sản phẩm lúc mua; `resetDemoData()` không được xóa lịch sử đơn hàng (`laptopstore_orders`).

- **BR-17 – Hệ thống Toast Notification dùng chung (`toast.js`)**
  - Hiển thị góc dưới bên phải, 4 loại (`success`, `error`, `warning`, `info`), có icon, nút đóng `×`, tự ẩn sau ~3.2 giây, xếp chồng không đè, hỗ trợ Light/Dark Mode và Responsive, không dùng `alert()`, không hiển thị trùng liên tiếp.

---

## 2. Cấu trúc Dữ liệu Chuẩn & Tài khoản/Sản phẩm Khởi tạo (Seed Data)

### 2.1. Khóa LocalStorage (Website)
| Khóa LocalStorage | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `laptopstore_products` | JSON Array | Danh sách sản phẩm (tối đa 8 phần tử) |
| `laptopstore_users` | JSON Array | Danh sách tài khoản đã đăng ký |
| `laptopstore_current_user` | JSON Object / null | Thông tin phiên người dùng hiện tại |
| `laptopstore_cart` | JSON Array | Các mục `{ productId, quantity }` trong giỏ hàng |
| `laptopstore_orders` | JSON Array | Danh sách đơn hàng độc lập với giỏ hàng (lưu snapshot lúc mua & lịch sử xử lý) |
| `laptopstore_theme` | String | Giao diện đã chọn (`"light"` hoặc `"dark"`) |

### 2.2. Tài khoản khởi tạo mặc định (Seed Users)
| Username | Email | Password | Họ và tên | Role |
|---|---|---|---|---|
| `admin` | `admin@laptopstore.vn` | `Admin@123` | Quản trị viên Hệ thống | `ADMIN` |
| `user01` | `user01@laptopstore.vn` | `User@1234` | Nguyễn Văn An | `USER` |

### 2.3. Sản phẩm khởi tạo mặc định (7 sản phẩm mẫu <= giới hạn 8)
> Khởi tạo 7 sản phẩm đại diện cho đủ 7 thương hiệu bắt buộc (ASUS, Dell, HP, Lenovo, Acer, MSI, MacBook). Còn 1 vị trí trống (`#8`) để phục vụ kiểm thử chức năng **Thêm mới thành công** trực tiếp ở trạng thái mặc định và kiểm thử **Vượt quá giới hạn 8 sản phẩm** ngay sau khi thêm sản phẩm thứ 8.

| Mã SP | Tên Laptop | Thương hiệu | Giá bán (VND) | Tồn kho | Cấu hình tóm tắt |
|---|---|---|---|---|---|
| `LP001` | ASUS ROG Strix G16 | ASUS | 32990000 | 5 | Intel Core i7-13650HX, RAM 16GB, SSD 512GB, RTX 4060 |
| `LP002` | Dell XPS 13 9340 | Dell | 38990000 | 4 | Intel Core Ultra 7 155H, RAM 16GB, SSD 1TB, 13.4" 3K |
| `LP003` | HP Spectre x360 14 | HP | 35490000 | 3 | Intel Core Ultra 7 155H, RAM 16GB, SSD 1TB, OLED 2.8K |
| `LP004` | Lenovo ThinkPad X1 Carbon Gen 11 | Lenovo | 41990000 | 6 | Intel Core i7-1365U, RAM 16GB, SSD 512GB, 14" WUXGA |
| `LP005` | Acer Nitro V 15 | Acer | 21990000 | 8 | Intel Core i5-13420H, RAM 16GB, SSD 512GB, RTX 4050 |
| `LP006` | MSI Katana 15 B13V | MSI | 26490000 | 4 | Intel Core i7-13620H, RAM 16GB, SSD 1TB, RTX 4060 |
| `LP007` | MacBook Pro 14 M3 | MacBook | 44990000 | 5 | Apple M3, RAM 16GB, SSD 512GB, 14.2" Liquid Retina XDR |
