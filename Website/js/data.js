(function (global) {
  const MAX_PRODUCTS = 8;
  const SUPPORTED_BRANDS = ["ASUS", "Dell", "HP", "Lenovo", "Acer", "MSI", "MacBook"];

  const DEFAULT_PRODUCTS = [
    {
      id: "LP001",
      name: "ASUS ROG Strix G16",
      brand: "ASUS",
      image: "assets/asus-rog.jpg",
      price: 32990000,
      originalPrice: 36990000,
      badge: "Bán chạy",
      isBestseller: true,
      rating: 4.9,
      description: "Laptop gaming hiệu năng cao dành cho game thủ và đồ họa 3D với màn hình tần số quét 165Hz sắc nét.",
      specs: "Intel Core i7-13650HX | RAM 16GB DDR5 | SSD 512GB NVMe | RTX 4060 8GB | 16\" FHD+ 165Hz",
      stock: 5
    },
    {
      id: "LP002",
      name: "Dell XPS 13 9340",
      brand: "Dell",
      image: "assets/dell-xps.jpg",
      price: 38990000,
      originalPrice: 42990000,
      badge: "Doanh nhân",
      isBestseller: true,
      rating: 4.8,
      description: "Ultrabook cao cấp siêu mỏng nhẹ từ nhôm nguyên khối CNC, tối ưu cho doanh nhân và lập trình viên.",
      specs: "Intel Core Ultra 7 155H | RAM 16GB LPDDR5x | SSD 1TB | Intel Arc | 13.4\" 3K Touch",
      stock: 4
    },
    {
      id: "LP003",
      name: "HP Spectre x360 14",
      brand: "HP",
      image: "assets/hp-spectre.jpg",
      price: 35490000,
      originalPrice: 38990000,
      badge: "Mới 2026",
      isBestseller: false,
      rating: 4.8,
      description: "Thiết kế xoay gập 360 độ linh hoạt kèm màn hình OLED 2.8K rực rỡ, hỗ trợ cảm ứng đa điểm.",
      specs: "Intel Core Ultra 7 155H | RAM 16GB | SSD 1TB | Intel Arc | 14\" 2.8K OLED 120Hz",
      stock: 3
    },
    {
      id: "LP004",
      name: "Lenovo ThinkPad X1 Carbon Gen 11",
      brand: "Lenovo",
      image: "assets/lenovo-thinkpad.jpg",
      price: 41990000,
      originalPrice: 45990000,
      badge: "Siêu bền",
      isBestseller: false,
      rating: 4.9,
      description: "Dòng laptop doanh nhân bền bỉ chuẩn quân đội MIL-STD 810H, bàn phím gõ êm hàng đầu phân khúc.",
      specs: "Intel Core i7-1365U | RAM 16GB | SSD 512GB | Iris Xe | 14\" WUXGA IPS 1.12kg",
      stock: 6
    },
    {
      id: "LP005",
      name: "Acer Nitro V 15",
      brand: "Acer",
      image: "assets/acer-nitro.jpg",
      price: 21990000,
      originalPrice: 24990000,
      badge: "Ưu đãi Hot",
      isBestseller: true,
      rating: 4.7,
      description: "Laptop gaming tầm trung quốc dân cân tốt các tựa game Esports và công việc kỹ thuật.",
      specs: "Intel Core i5-13420H | RAM 16GB | SSD 512GB | RTX 4050 6GB | 15.6\" FHD 144Hz",
      stock: 8
    },
    {
      id: "LP006",
      name: "MSI Katana 15 B13V",
      brand: "MSI",
      image: "assets/msi-katana.jpg",
      price: 26490000,
      originalPrice: 29490000,
      badge: "Gaming",
      isBestseller: false,
      rating: 4.7,
      description: "Chiến binh gaming với tản nhiệt Cooler Boost 5 mạnh mẽ và SSD dung lượng lớn 1TB.",
      specs: "Intel Core i7-13620H | RAM 16GB DDR5 | SSD 1TB | RTX 4060 8GB | 15.6\" FHD 144Hz",
      stock: 4
    },
    {
      id: "LP007",
      name: "MacBook Pro 14 M3",
      brand: "MacBook",
      image: "assets/macbook-pro.jpg",
      price: 44990000,
      originalPrice: 48990000,
      badge: "Flagship",
      isBestseller: true,
      rating: 5.0,
      description: "Sức mạnh từ chip Apple M3 cùng thời lượng pin lên đến 22 giờ và màn hình Liquid Retina XDR.",
      specs: "Apple M3 8-Core | RAM 16GB | SSD 512GB | GPU 10-Core | 14.2\" Liquid Retina XDR",
      stock: 5
    }
  ];

  const DEFAULT_USERS = [
    {
      id: "USR001",
      fullName: "Quản trị viên Hệ thống",
      email: "admin@laptopstore.vn",
      username: "admin",
      password: "Admin@123",
      role: "ADMIN"
    },
    {
      id: "USR002",
      fullName: "Nguyễn Văn An",
      email: "user01@laptopstore.vn",
      username: "user01",
      password: "User@1234",
      role: "USER"
    }
  ];

  // Cấu hình thanh toán VietQR (DEMO)
  // Lưu ý: Không tự tạo số tài khoản giả. Để hiển thị mã VietQR động thật theo số tiền & mã đơn hàng,
  // hãy điền thông tin tài khoản hợp lệ của bạn và đổi vietQrEnabled = true.
  // Xác nhận giao dịch tự động vẫn cần Backend + Webhook ngân hàng; trên LocalStorage chỉ hỗ trợ Admin xác nhận thủ công (DEMO).
  const PAYMENT_CONFIG = {
    mode: "DEMO",
    vietQrEnabled: false,
    bankId: "",        // Ví dụ mã NAPAS VietQR: "MB", "VCB", "TCB", "ACB", "BIDV", "VPB"
    bankName: "",      // Ví dụ: "MB Bank"
    accountNumber: "", // Số tài khoản nhận tiền thật
    accountName: "",   // Tên chủ tài khoản không dấu in hoa
    template: "compact2"
  };

  global.LaptopStoreData = {
    MAX_PRODUCTS,
    SUPPORTED_BRANDS,
    DEFAULT_PRODUCTS,
    DEFAULT_USERS,
    PAYMENT_CONFIG
  };
})(window);
