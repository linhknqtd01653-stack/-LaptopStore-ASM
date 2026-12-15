# Nhật ký Truy xuất Tài liệu RAG (Retrieval Log)

- **Nguồn tri thức:** `Documents/Business-Rules.md` (13 chunks quy tắc `BR-01` đến `BR-13`)
- **Thuật toán truy xuất:** Chunking theo mã quy tắc `BR-xx` + tính điểm tương đồng TF-IDF (`Documents/rag_retriever.py`)

## Tác vụ: Test Plan & Quy tắc nghiệp vụ tổng thể
- **Query truy vấn:** `tối đa 8 sản phẩm giá lớn hơn 0 phân quyền admin đăng ký đăng nhập giỏ hàng tồn kho`
- **Top-8 quy tắc truy xuất được:**
  - `Score=0.7167` — **BR-05 – Giá bán (Price)**
  - `Score=0.6092` — **BR-01 – Giới hạn số lượng sản phẩm tối đa**
  - `Score=0.4862` — **BR-12 – Quản lý Giỏ hàng (Shopping Cart)**
  - `Score=0.4353` — **BR-11 – Đăng nhập, Chuyển hướng & Đăng xuất**
  - `Score=0.4201` — **BR-06 – Số lượng tồn kho (Stock)**
  - `Score=0.3911` — **BR-07 – Phân quyền quản lý sản phẩm (CRUD Authorization)**
  - `Score=0.3557` — **BR-03 – Tên sản phẩm (Product Name)**
  - `Score=0.3282` — **BR-08 – Họ và tên & Tên đăng nhập (Full Name & Username)**

### Ngữ cảnh (Retrieved Context) đưa vào Prompt AI:
```markdown
- **BR-05 – Giá bán (Price)**
  - Phải là số hợp lệ và **lớn hơn 0** (`price > 0`, đơn vị VND).
  - Không chấp nhận giá `<= 0`, rỗng hoặc không phải số.
  - Nếu vi phạm (`price <= 0`), báo lỗi: `"Giá sản phẩm phải lớn hơn 0."`
- **BR-01 – Giới hạn số lượng sản phẩm tối đa**
  - Hệ thống chỉ cho phép lưu trữ và hiển thị **tối đa 8 sản phẩm** (`MAX_PRODUCTS = 8`).
  - Không tạo thêm sản phẩm thứ 9 dưới mọi hình thức.
  - Khi danh sách đã đủ 8 sản phẩm, mọi yêu cầu thêm mới phải bị từ chối và hiển thị thông báo: `"Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm."`
- **BR-12 – Quản lý Giỏ hàng (Shopping Cart)**
  - Chỉ được thêm sản phẩm đang tồn tại trong hệ thống và có `stock > 0`. Nếu `stock == 0` báo: `"Sản phẩm đã hết hàng."`
  - Khi thêm sản phẩm đã có trong giỏ hàng, số lượng được cộng dồn (`currentQty + addedQty`).
  - Số lượng đặt mua không được vượt quá tồn kho (`requestedQty <= product.stock`). Nếu vượt quá, giữ nguyên số lượng hợp lệ và báo lỗi: `"Số lượng vượt quá tồn kho hiện có."`
  - Tăng số lượng (`+`): tăng thêm 1 nếu `qty + 1 <= stock`; nếu chạm tồn kho báo `"Số lượng vượt quá tồn kho hiện có."`
  - Giảm số lượng (`-`): giảm đi 1; nếu giảm xuống `0` thì xóa sản phẩm khỏi giỏ hàng.
  - Cập nhật số lượng trực tiếp (`updateQuantity(productId, qty)`): nếu `qty < 0` báo lỗi `"Số lượng không được âm."`; nếu `qty == 0` thì xóa sản phẩm; nếu `qty > stock` báo `"Số lượng vượt quá tồn kho hiện có."`
  - Tổng tiền giỏ hàng = tổng `price * quantity` của tất cả sản phẩm trong giỏ.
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
- **BR-06 – Số lượng tồn kho (Stock)**
  - Phải là số nguyên không âm (`stock >= 0`).
  - Nếu `stock < 0` hoặc không phải số nguyên hợp lệ, báo lỗi: `"Số lượng tồn kho không được âm."`
- **BR-07 – Phân quyền quản lý sản phẩm (CRUD Authorization)**
  - Chỉ tài khoản có vai trò `ADMIN` mới được phép truy cập trang quản lý (`admin.html`) và thực hiện các thao tác **Thêm (Create), Sửa (Update), Xóa (Delete)**.
  - Tài khoản `USER` hoặc khách chưa đăng nhập (`GUEST`) nếu cố truy cập trang quản trị phải bị chặn quyền và chuyển hướng về `login.html` (nếu chưa đăng nhập) hoặc `index.html` kèm thông báo `"Bạn không có quyền truy cập trang quản trị."`
- **BR-03 – Tên sản phẩm (Product Name)**
  - Bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Độ dài hợp lệ sau `trim()`: từ **3 đến 120 ký tự**.
  - Nếu bỏ trống, báo lỗi: `"Tên sản phẩm không được để trống."`
  - Nếu ngắn hơn 3 hoặc dài hơn 120 ký tự, báo lỗi: `"Tên sản phẩm phải từ 3 đến 120 ký tự."`
- **BR-08 – Họ và tên & Tên đăng nhập (Full Name & Username)**
  - **Họ và tên (`fullName`)**: bắt buộc nhập, sau `trim()` có độ dài từ **2 đến 80 ký tự**. Nếu trống báo: `"Họ và tên không được để trống."`
  - **Tên đăng nhập (`username`)**: bắt buộc nhập, chỉ chứa chữ cái, chữ số, dấu gạch dưới `_`, độ dài từ **4 đến 30 ký tự** (`^[a-zA-Z0-9_]{4,30}$`). Không được trùng với tài khoản đã tồn tại (không phân biệt hoa thường).
  - Nếu trống báo: `"Tên đăng nhập không được để trống."`
  - Nếu sai định dạng báo: `"Tên đăng nhập phải từ 4-30 ký tự, chỉ gồm chữ, số và dấu gạch dưới."`
  - Nếu trùng báo: `"Tên đăng nhập đã tồn tại."`
```

## Tác vụ: Test Case Đăng ký & Đăng nhập
- **Query truy vấn:** `đăng ký họ tên email trùng mật khẩu ký tự đặc biệt xác nhận đăng nhập chuyển hướng`
- **Top-5 quy tắc truy xuất được:**
  - `Score=0.8359` — **BR-11 – Đăng nhập, Chuyển hướng & Đăng xuất**
  - `Score=0.8264` — **BR-10 – Mật khẩu & Xác nhận mật khẩu (Password Policy)**
  - `Score=0.6523` — **BR-08 – Họ và tên & Tên đăng nhập (Full Name & Username)**
  - `Score=0.6458` — **BR-09 – Email đăng ký**
  - `Score=0.3874` — **BR-03 – Tên sản phẩm (Product Name)**

### Ngữ cảnh (Retrieved Context) đưa vào Prompt AI:
```markdown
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
- **BR-03 – Tên sản phẩm (Product Name)**
  - Bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Độ dài hợp lệ sau `trim()`: từ **3 đến 120 ký tự**.
  - Nếu bỏ trống, báo lỗi: `"Tên sản phẩm không được để trống."`
  - Nếu ngắn hơn 3 hoặc dài hơn 120 ký tự, báo lỗi: `"Tên sản phẩm phải từ 3 đến 120 ký tự."`
```

## Tác vụ: Test Case CRUD Sản phẩm & Giỏ hàng
- **Query truy vấn:** `thêm sửa xóa sản phẩm trùng mã giá bằng 0 vượt quá 8 tồn kho giỏ hàng tổng tiền`
- **Top-7 quy tắc truy xuất được:**
  - `Score=0.7563` — **BR-12 – Quản lý Giỏ hàng (Shopping Cart)**
  - `Score=0.4881` — **BR-05 – Giá bán (Price)**
  - `Score=0.4397` — **BR-01 – Giới hạn số lượng sản phẩm tối đa**
  - `Score=0.4292` — **BR-02 – Mã sản phẩm (Product ID / Code)**
  - `Score=0.4201` — **BR-06 – Số lượng tồn kho (Stock)**
  - `Score=0.2317` — **BR-13 – Tìm kiếm, Lọc & Sắp xếp sản phẩm**
  - `Score=0.1808` — **BR-03 – Tên sản phẩm (Product Name)**

### Ngữ cảnh (Retrieved Context) đưa vào Prompt AI:
```markdown
- **BR-12 – Quản lý Giỏ hàng (Shopping Cart)**
  - Chỉ được thêm sản phẩm đang tồn tại trong hệ thống và có `stock > 0`. Nếu `stock == 0` báo: `"Sản phẩm đã hết hàng."`
  - Khi thêm sản phẩm đã có trong giỏ hàng, số lượng được cộng dồn (`currentQty + addedQty`).
  - Số lượng đặt mua không được vượt quá tồn kho (`requestedQty <= product.stock`). Nếu vượt quá, giữ nguyên số lượng hợp lệ và báo lỗi: `"Số lượng vượt quá tồn kho hiện có."`
  - Tăng số lượng (`+`): tăng thêm 1 nếu `qty + 1 <= stock`; nếu chạm tồn kho báo `"Số lượng vượt quá tồn kho hiện có."`
  - Giảm số lượng (`-`): giảm đi 1; nếu giảm xuống `0` thì xóa sản phẩm khỏi giỏ hàng.
  - Cập nhật số lượng trực tiếp (`updateQuantity(productId, qty)`): nếu `qty < 0` báo lỗi `"Số lượng không được âm."`; nếu `qty == 0` thì xóa sản phẩm; nếu `qty > stock` báo `"Số lượng vượt quá tồn kho hiện có."`
  - Tổng tiền giỏ hàng = tổng `price * quantity` của tất cả sản phẩm trong giỏ.
- **BR-05 – Giá bán (Price)**
  - Phải là số hợp lệ và **lớn hơn 0** (`price > 0`, đơn vị VND).
  - Không chấp nhận giá `<= 0`, rỗng hoặc không phải số.
  - Nếu vi phạm (`price <= 0`), báo lỗi: `"Giá sản phẩm phải lớn hơn 0."`
- **BR-01 – Giới hạn số lượng sản phẩm tối đa**
  - Hệ thống chỉ cho phép lưu trữ và hiển thị **tối đa 8 sản phẩm** (`MAX_PRODUCTS = 8`).
  - Không tạo thêm sản phẩm thứ 9 dưới mọi hình thức.
  - Khi danh sách đã đủ 8 sản phẩm, mọi yêu cầu thêm mới phải bị từ chối và hiển thị thông báo: `"Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm."`
- **BR-02 – Mã sản phẩm (Product ID / Code)**
  - Mã sản phẩm bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Tự động chuẩn hóa cắt khoảng trắng đầu/cuối và viết hoa (`trim().toUpperCase()`), độ dài từ 3 đến 20 ký tự, chỉ gồm chữ cái, số hoặc dấu gạch ngang (`^[A-Z0-9-]{3,20}$`).
  - Mã sản phẩm là duy nhất; không cho phép trùng lặp (so sánh không phân biệt hoa thường).
  - Nếu trùng mã khi thêm mới, báo lỗi: `"Mã sản phẩm đã tồn tại."`
- **BR-06 – Số lượng tồn kho (Stock)**
  - Phải là số nguyên không âm (`stock >= 0`).
  - Nếu `stock < 0` hoặc không phải số nguyên hợp lệ, báo lỗi: `"Số lượng tồn kho không được âm."`
- **BR-13 – Tìm kiếm, Lọc & Sắp xếp sản phẩm**
  - Tìm kiếm theo tên sản phẩm (tìm chuỗi con không phân biệt hoa thường sau `trim()`).
  - Lọc theo thương hiệu (`ALL` hiển thị tất cả; hoặc 1 trong 7 thương hiệu).
  - Sắp xếp theo giá: mặc định (`default`), tăng dần (`price_asc`), giảm dần (`price_desc`).
  - Các bộ lọc (tìm kiếm + thương hiệu + sắp xếp) hoạt động kết hợp với nhau trên tập sản phẩm hiện có (tối đa 8 sản phẩm).
- **BR-03 – Tên sản phẩm (Product Name)**
  - Bắt buộc nhập (không rỗng hoặc toàn khoảng trắng).
  - Độ dài hợp lệ sau `trim()`: từ **3 đến 120 ký tự**.
  - Nếu bỏ trống, báo lỗi: `"Tên sản phẩm không được để trống."`
  - Nếu ngắn hơn 3 hoặc dài hơn 120 ký tự, báo lỗi: `"Tên sản phẩm phải từ 3 đến 120 ký tự."`
```
