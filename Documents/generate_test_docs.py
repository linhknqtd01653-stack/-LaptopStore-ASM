"""
Sinh bộ tài liệu Kiểm thử: Test-Plan.docx, Test-Cases.xlsx và Test-Cases.html (để in thành Test-Cases.pdf).
Tự động đọc kết quả chạy thật từ Surefire XML Reports của LaptopStore-UnitTest và LaptopStore-SeleniumTest
để cập nhật cột 'Kết quả thực tế' và 'Trạng thái', đảm bảo không báo cáo sai sự thật.
"""

import glob
import html
import os
import subprocess
import xml.etree.ElementTree as ET
from datetime import datetime

from docx import Document
from docx.shared import Pt, RGBColor
from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter

ROOT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS_DIR = os.path.join(ROOT_DIR, "Documents")
UNIT_REPORTS = os.path.join(ROOT_DIR, "LaptopStore-UnitTest", "target", "surefire-reports", "TEST-*.xml")
SELENIUM_REPORTS = os.path.join(ROOT_DIR, "LaptopStore-SeleniumTest", "target", "surefire-reports", "TEST-*.xml")
CHROME_EXE = r"C:\Program Files\Google\Chrome\Application\chrome.exe"


def parse_surefire_results(pattern):
    """Đọc file XML Surefire, ánh xạ tên test method/prefix ID -> (status, actual_msg)."""
    results = {}
    summary = {"total": 0, "passed": 0, "failed": 0, "skipped": 0}
    for path in glob.glob(pattern):
        try:
            tree = ET.parse(path)
            root = tree.getroot()
        except Exception:
            continue
        for tc in root.findall("testcase"):
            summary["total"] += 1
            name = tc.attrib.get("name", "")
            classname = tc.attrib.get("classname", "").split(".")[-1]
            time_s = tc.attrib.get("time", "0")

            failure = tc.find("failure")
            error = tc.find("error")
            skipped = tc.find("skipped")

            if failure is not None or error is not None:
                summary["failed"] += 1
                err_node = failure if failure is not None else error
                msg = err_node.attrib.get("message", "Test thất bại")
                status = "Fail"
                actual = f"Thất bại ({time_s}s): {msg}"
            elif skipped is not None:
                summary["skipped"] += 1
                status = "Skipped"
                actual = "Bị bỏ qua"
            else:
                summary["passed"] += 1
                status = "Pass"
                actual = f"Thực thi thành công đúng kết quả mong đợi ({time_s}s)"

            results[(classname, name)] = (status, actual)
            # Hỗ trợ @ParameterizedTest tạo tên dạng methodName[1] ...
            base_name = name.split("[")[0].split("(")[0]
            if (classname, base_name) not in results:
                results[(classname, base_name)] = (status, actual)
            else:
                # Nếu có bất kỳ lần chạy nào của parameterized test Fail thì giữ Fail
                prev_status, _ = results[(classname, base_name)]
                if status == "Fail" or prev_status != "Fail":
                    results[(classname, base_name)] = (status, actual)
    return results, summary


def build_test_plan_docx(unit_summary, selenium_summary):
    doc = Document()
    style = doc.styles["Normal"]
    style.font.name = "Calibri"
    style.font.size = Pt(11)

    title = doc.add_heading("KẾ HOẠCH KIỂM THỬ (TEST PLAN) – LAPTOP STORE", level=0)
    for run in title.runs:
        run.font.color.rgb = RGBColor(0x1E, 0x1B, 0x4B)

    meta = doc.add_paragraph(
        f"Môn học: Kiểm thử nâng cao cùng AI (Java) — FPT Polytechnic | "
        f"Ngày cập nhật: {datetime.now().strftime('%d/%m/%Y')}"
    )
    meta.runs[0].italic = True

    sections = [
        ("1. Giới thiệu dự án",
         "Laptop Store là website bán laptop trực tuyến xây dựng bằng HTML5, CSS3, JavaScript và LocalStorage "
         "(lưu trữ tối đa 8 sản phẩm thuộc 7 thương hiệu ASUS, Dell, HP, Lenovo, Acer, MSI, MacBook). "
         "Kèm theo ứng dụng là hai dự án kiểm thử độc lập bằng Java Maven: LaptopStore-UnitTest (JUnit 5 + JaCoCo) "
         "và LaptopStore-SeleniumTest (Selenium WebDriver + Page Object Model + ExtentReports)."),
        ("2. Mục tiêu kiểm thử",
         "• Đảm bảo toàn bộ quy tắc nghiệp vụ BR-01 đến BR-17 hoạt động chính xác, đồng nhất giữa giao diện web và tầng nghiệp vụ Java.\n"
         "• Phát hiện sớm lỗi xử lý biên (giới hạn 8 sản phẩm, giá <= 0, tồn kho âm, độ dài mật khẩu, vượt tồn kho giỏ hàng, chống trừ kho 2 lần khi thanh toán/hủy đơn).\n"
         "• Tự động hóa hồi quy (Regression) và Smoke Test thông qua JUnit 5, Selenium WebDriver và GitHub Actions."),
        ("3. Phạm vi kiểm thử",
         "Áp dụng kiểm thử hộp trắng/đơn vị cho các lớp Service & Validator Java và kiểm thử hộp đen/E2E trên trình duyệt Google Chrome cho website Laptop Store."),
        ("4. Chức năng cần kiểm thử (In-Scope)",
         "• Đăng ký tài khoản (validate rỗng, định dạng email, trùng email/username, chính sách mật khẩu, xác nhận mật khẩu).\n"
         "• Đăng nhập, phân quyền Admin/User, chuyển hướng và đăng xuất.\n"
         "• Quản lý sản phẩm Admin (CRUD: Create, Read, Update, Delete; ràng buộc tối đa 8 sản phẩm, không trùng mã, giá > 0, tồn kho >= 0).\n"
         "• Tìm kiếm theo tên, lọc theo thương hiệu, sắp xếp giá tăng/giảm.\n"
         "• Giỏ hàng, quy trình đặt hàng (User & Admin đều mua được), sinh mã QR DEMO động thay đổi theo đơn/phiên, người mua tự xác nhận 'Đã thanh toán' (PAID_DEMO -> PROCESSING, trừ kho & giỏ 1 lần), Quản lý đơn & thống kê doanh thu Admin, Đơn hàng của tôi.\n"
         "• Hệ thống Toast Notification dùng chung trên toàn bộ website, Light/Dark Mode và Responsive.\n"
         "• Unit Test các lớp Java: ProductValidator, ProductService, UserService, AuthService, CartService, OrderService."),
        ("5. Chức năng không thuộc phạm vi (Out-of-Scope)",
         "• Tích hợp cổng thanh toán trực tuyến / Webhook đối soát giao dịch ngân hàng tự động phía máy chủ (website hiện vận hành ở chế độ DEMO trên LocalStorage).\n"
         "• Kiểm thử hiệu năng tải cao (Load/Stress Testing) trên hạ tầng Server/CSDL thực.\n"
         "• Kiểm thử ứng dụng di động native (Android/iOS)."),
        ("6. Chiến lược kiểm thử",
         "• Unit Testing (LaptopStore-UnitTest): Sử dụng JUnit 5 với @BeforeEach, @ParameterizedTest, @Tag('smoke'), assertThrows. "
         "Áp dụng Phân vùng tương đương (EP), Phân tích giá trị biên (BVA), Kiểm thử dương tính/âm tính và Ngoại lệ. Đo phủ mã bằng JaCoCo.\n"
         "• UI Automation Testing (LaptopStore-SeleniumTest): Áp dụng Page Object Model (POM), Explicit Wait (WebDriverWait), không lạm dụng Thread.sleep(). "
         "Tự động reset LocalStorage trước mỗi test; chụp ảnh màn hình đính kèm ExtentReport khi có lỗi.\n"
         "• Kỹ thuật thiết kế Test Case: Equivalence Partitioning, Boundary Value Analysis, Decision Table, State Transition."),
        ("7. Công cụ kiểm thử",
         "• Java OpenJDK 17 (Temurin) & Apache Maven 3.9.9\n"
         "• JUnit 5 (5.11.4) & JaCoCo (0.8.12)\n"
         "• Selenium WebDriver (4.27.0) + ChromeDriver (Selenium Manager)\n"
         "• ExtentReports (5.1.2) + Maven Surefire Plugin (3.5.2)\n"
         "• Python 3.14 (HTTP Server tĩnh, RAG Retriever, xuất tài liệu) & GitHub Actions CI/CD."),
        ("8. Môi trường kiểm thử",
         "• Môi trường Local: Windows 11, JDK 17.0.21, Maven 3.9.9, Google Chrome, Website chạy qua HTTP localhost.\n"
         "• Môi trường CI/CD: GitHub Actions runner ubuntu-latest, JDK 17, Python http.server cổng 8080, Google Chrome Headless (--headless=new)."),
        ("9. Nhân sự và trách nhiệm",
         "• Sinh viên thực hiện (QA Automation Engineer / Developer): Thiết kế Business Rules, phát triển Website, viết Unit Test & Selenium POM, thiết lập GitHub Actions, đối chiếu và hiệu đính tài liệu AI sinh ra.\n"
         "• Gen AI + RAG Assistant: Hỗ trợ truy xuất quy tắc từ Business-Rules.md, gợi ý Test Plan/Test Case ban đầu, review code và phân tích stack trace khi gỡ lỗi."),
        ("10. Tiến độ thực hiện (8 Giai đoạn)",
         "• Giai đoạn 1: Phân tích ASM & chốt Business Rules.\n"
         "• Giai đoạn 2: Xây dựng Website Laptop Store & kiểm thử trên Chrome.\n"
         "• Giai đoạn 3: Xây dựng & chạy Unit Test (JUnit 5 + JaCoCo).\n"
         "• Giai đoạn 4: Xây dựng & chạy Selenium Automation Test (POM + ExtentReports).\n"
         "• Giai đoạn 5: Hoàn thiện Test Plan, Test Case (XLSX/PDF) & Gen AI + RAG.\n"
         "• Giai đoạn 6: Thiết lập GitHub Actions & Smoke Test.\n"
         "• Giai đoạn 7: Hoàn thiện AI Evidence & Tài liệu bảo vệ.\n"
         "• Giai đoạn 8: Kiểm tra toàn bộ và chốt Checklist ASM."),
        ("11. Tiêu chí bắt đầu kiểm thử (Entry Criteria)",
         "• Tài liệu Business-Rules.md đã được phê duyệt.\n"
         "• Website chạy ổn định qua HTTP và trả mã 200 trên toàn bộ 10 trang HTML.\n"
         "• Bộ khung Maven (LaptopStore-UnitTest & LaptopStore-SeleniumTest) biên dịch thành công không lỗi."),
        ("12. Tiêu chí kết thúc kiểm thử (Exit Criteria)",
         f"• 100% Test Case nghiêm trọng (Smoke Test) và các Test Case đã thiết kế đều được thực thi (Hiện tại: Unit Test {unit_summary['passed']}/{unit_summary['total']} Passed, Selenium {selenium_summary['passed']}/{selenium_summary['total']} Passed).\n"
         "• Không còn lỗi nghiêm trọng (Blocker/Critical) mở.\n"
         "• Đã xuất đầy đủ báo cáo JaCoCo, ExtentReports, Test-Cases.xlsx và Test-Cases.pdf."),
        ("13. Rủi ro và phương án xử lý",
         "• Rủi ro xung đột dữ liệu LocalStorage giữa các Selenium Test -> Khắc phục: xóa và seed lại LocalStorage ở @BeforeEach trong BaseTest.\n"
         "• Rủi ro giao diện không ổn định / chờ phần tử chậm -> Khắc phục: gắn ID rõ ràng, tắt HTML5 native validation bằng novalidate, sử dụng WebDriverWait.\n"
         "• Rủi ro AI sinh Test Case sai Business Rule -> Khắc phục: dùng RAG truy xuất trực tiếp từ Business-Rules.md và rà soát đối chiếu thủ công.")
    ]

    for heading, body in sections:
        h = doc.add_heading(heading, level=1)
        for run in h.runs:
            run.font.color.rgb = RGBColor(0x31, 0x2E, 0x81)
        for line in body.split("\n"):
            doc.add_paragraph(line)

    out_path = os.path.join(DOCS_DIR, "Test-Plan.docx")
    doc.save(out_path)
    print(f"Đã tạo {out_path}")


def get_test_cases_catalog():
    """Danh sách Test Case đầy đủ ánh xạ 1-1 với mã kiểm thử thực tế."""
    # (tc_id, title, feature, objective, precondition, test_data, steps, expected, runner_type, class_name, method_name, technique)
    return [
        # --- ĐĂNG KÝ (Selenium: RegisterTest) ---
        ("REG-01", "Đăng ký tài khoản mới thành công", "Đăng ký",
         "Kiểm tra đăng ký tài khoản hợp lệ với đầy đủ thông tin (Smoke)",
         "Mở trang register.html, email và username chưa tồn tại",
         "Họ tên: Trần Văn Minh | Email: minhtv@example.com | User: minhtv_01 | Pass: Pass@1234",
         "1. Nhập đầy đủ các trường hợp lệ\n2. Nhấn nút Đăng ký ngay",
         "Hiển thị thông báo thành công: 'Đăng ký tài khoản thành công! Vui lòng đăng nhập.'",
         "SELENIUM", "RegisterTest", "registerSuccess", "Phân vùng tương đương (Hợp lệ) | Smoke"),

        ("REG-02", "Đăng ký thất bại khi bỏ trống Họ và tên", "Đăng ký",
         "Kiểm tra ràng buộc bắt buộc nhập Họ và tên (BR-08)",
         "Mở trang register.html",
         "Họ tên: '' | Email: minhtv@example.com | User: minhtv_02 | Pass: Pass@1234",
         "1. Để trống Họ và tên, nhập các trường còn lại hợp lệ\n2. Nhấn Đăng ký ngay",
         "Hiển thị lỗi: 'Họ và tên không được để trống.'",
         "SELENIUM", "RegisterTest", "registerEmptyFullName", "Phân vùng tương đương (Không hợp lệ)"),

        ("REG-03", "Đăng ký thất bại khi bỏ trống Email", "Đăng ký",
         "Kiểm tra ràng buộc bắt buộc nhập Email (BR-09)",
         "Mở trang register.html",
         "Họ tên: Trần Văn Minh | Email: '' | User: minhtv_03 | Pass: Pass@1234",
         "1. Nhập Họ tên, bỏ trống Email\n2. Nhập username, mật khẩu hợp lệ và nhấn Đăng ký",
         "Hiển thị lỗi: 'Email không được để trống.'",
         "SELENIUM", "RegisterTest", "registerEmptyEmail", "Phân vùng tương đương (Không hợp lệ)"),

        ("REG-04", "Đăng ký thất bại khi Email sai định dạng", "Đăng ký",
         "Kiểm tra định dạng Email hợp lệ (BR-09)",
         "Mở trang register.html",
         "Email: email_sai_dinh_dang",
         "1. Nhập email không có '@' và tên miền\n2. Nhấn Đăng ký ngay",
         "Hiển thị lỗi: 'Email không đúng định dạng.'",
         "SELENIUM", "RegisterTest", "registerInvalidEmailFormat", "Phân vùng tương đương (Không hợp lệ)"),

        ("REG-05", "Đăng ký thất bại khi Email đã tồn tại", "Đăng ký",
         "Kiểm tra ràng buộc Email duy nhất (BR-09)",
         "Tài khoản user01@laptopstore.vn đã có sẵn",
         "Email: user01@laptopstore.vn | User: newuser_05",
         "1. Nhập email đã tồn tại\n2. Nhập đầy đủ trường khác và nhấn Đăng ký",
         "Hiển thị lỗi: 'Email đã được sử dụng.'",
         "SELENIUM", "RegisterTest", "registerDuplicateEmail", "Phân vùng tương đương (Trùng lặp)"),

        ("REG-06", "Đăng ký thất bại khi Mật khẩu không đáp ứng quy tắc", "Đăng ký",
         "Kiểm tra chính sách mật khẩu mạnh >=8 ký tự, đủ 4 nhóm ký tự (BR-10)",
         "Mở trang register.html",
         "Mật khẩu: 123456 | Xác nhận: 123456",
         "1. Nhập mật khẩu yếu '123456'\n2. Nhấn Đăng ký ngay",
         "Hiển thị lỗi: 'Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.'",
         "SELENIUM", "RegisterTest", "registerWeakPassword", "Phân tích giá trị biên (6 < 8 ký tự)"),

        ("REG-07", "Đăng ký thất bại khi Xác nhận mật khẩu không trùng", "Đăng ký",
         "Kiểm tra đối khớp Mật khẩu và Xác nhận mật khẩu (BR-10)",
         "Mở trang register.html",
         "Mật khẩu: Pass@1234 | Xác nhận: Pass@9999",
         "1. Nhập 2 ô mật khẩu khác nhau\n2. Nhấn Đăng ký ngay",
         "Hiển thị lỗi: 'Mật khẩu xác nhận không khớp.'",
         "SELENIUM", "RegisterTest", "registerMismatchedConfirmPassword", "Bảng quyết định"),

        ("REG-08", "Đăng ký xong và đăng nhập ngay bằng tài khoản mới", "Đăng ký",
         "Xác minh dữ liệu tài khoản mới được lưu bền vững vào LocalStorage",
         "Mở trang register.html",
         "User: namlh_08 | Pass: Nam@12345",
         "1. Đăng ký tài khoản hợp lệ\n2. Chuyển sang login.html và đăng nhập bằng tài khoản vừa tạo",
         "Đăng ký thành công, đăng nhập chuyển hướng vào index.html và hiển thị tên Lê Hoàng Nam",
         "SELENIUM", "RegisterTest", "registerAndLoginWithCreatedAccount", "Kiểm thử luồng E2E"),

        # --- ĐĂNG NHẬP (Selenium: LoginTest) ---
        ("LOG-01", "Đăng nhập thành công bằng tài khoản User", "Đăng nhập",
         "Kiểm tra đăng nhập hợp lệ với vai trò USER (Smoke)",
         "Đã có tài khoản mẫu user01 / User@1234",
         "Identifier: user01 | Password: User@1234",
         "1. Mở login.html\n2. Nhập user01 và User@1234\n3. Nhấn Đăng nhập",
         "Chuyển hướng tới index.html, Navbar hiển thị Nguyễn Văn An (USER)",
         "SELENIUM", "LoginTest", "loginSuccessAsUser", "Phân vùng tương đương | Smoke"),

        ("LOG-02", "Đăng nhập thất bại do sai mật khẩu", "Đăng nhập",
         "Kiểm tra xử lý sai mật khẩu (BR-11)",
         "Tài khoản user01 tồn tại",
         "Identifier: user01 | Password: WrongPass@123",
         "1. Nhập đúng username, sai mật khẩu\n2. Nhấn Đăng nhập",
         "Ở lại login.html, hiển thị lỗi: 'Mật khẩu không chính xác.'",
         "SELENIUM", "LoginTest", "loginWrongPassword", "Bảng quyết định"),

        ("LOG-03", "Đăng nhập thất bại do tài khoản không tồn tại", "Đăng nhập",
         "Kiểm tra xử lý tài khoản chưa đăng ký (BR-11)",
         "Mở trang login.html",
         "Identifier: tai_khoan_ao | Password: Pass@1234",
         "1. Nhập username không tồn tại\n2. Nhấn Đăng nhập",
         "Hiển thị lỗi: 'Tài khoản không tồn tại.'",
         "SELENIUM", "LoginTest", "loginNonExistentAccount", "Phân vùng tương đương (Âm tính)"),

        ("LOG-04", "Đăng nhập thất bại khi bỏ trống tên đăng nhập", "Đăng nhập",
         "Kiểm tra validate rỗng trường tên đăng nhập/email (BR-11)",
         "Mở trang login.html",
         "Identifier: '' | Password: User@1234",
         "1. Để trống ô tên đăng nhập\n2. Nhấn Đăng nhập",
         "Hiển thị lỗi: 'Vui lòng nhập tên đăng nhập hoặc email.'",
         "SELENIUM", "LoginTest", "loginEmptyIdentifier", "Phân vùng tương đương (Rỗng)"),

        ("LOG-05", "Đăng nhập thất bại khi bỏ trống mật khẩu", "Đăng nhập",
         "Kiểm tra validate rỗng trường mật khẩu (BR-11)",
         "Mở trang login.html",
         "Identifier: user01 | Password: ''",
         "1. Nhập user01, bỏ trống mật khẩu\n2. Nhấn Đăng nhập",
         "Hiển thị lỗi: 'Vui lòng nhập mật khẩu.'",
         "SELENIUM", "LoginTest", "loginEmptyPassword", "Phân vùng tương đương (Rỗng)"),

        ("LOG-06", "Kiểm tra thông báo lỗi khi đăng nhập bằng email sai mật khẩu", "Đăng nhập",
         "Xác nhận hỗ trợ tìm theo email và hiển thị banner lỗi màu đỏ",
         "Tài khoản admin@laptopstore.vn tồn tại",
         "Identifier: admin@laptopstore.vn | Password: SaiMatKhau",
         "1. Nhập email admin và sai mật khẩu\n2. Nhấn Đăng nhập",
         "Hiển thị banner alert-error với nội dung 'Mật khẩu không chính xác.'",
         "SELENIUM", "LoginTest", "loginWithEmailWrongPasswordShowsErrorBanner", "Bảng quyết định"),

        ("LOG-07", "Kiểm tra chuyển hướng sau đăng nhập & phân quyền Admin/User", "Đăng nhập",
         "Kiểm tra phân quyền BR-07 và chuyển hướng theo vai trò BR-11 (Smoke)",
         "Có sẵn tài khoản user01 (USER) và admin (ADMIN)",
         "user01@laptopstore.vn / User@1234; admin / Admin@123",
         "1. Đăng nhập USER -> vào admin.html\n2. Đăng xuất -> đăng nhập ADMIN",
         "USER bị chặn ở admin.html ('Bạn không có quyền truy cập trang quản trị.'); ADMIN được chuyển thẳng vào admin.html",
         "SELENIUM", "LoginTest", "loginRedirectByRole", "Bảng quyết định phân quyền | Smoke"),

        ("LOG-08", "Đăng xuất tài khoản thành công", "Đăng nhập",
         "Kiểm tra xóa phiên đăng nhập và chuyển về trang login (Smoke)",
         "Đang đăng nhập tài khoản user01",
         "Nhấn nút #btn-logout",
         "1. Đăng nhập thành công\n2. Nhấn nút Đăng xuất trên Navbar",
         "Chuyển hướng về login.html, thông tin người dùng trên Navbar biến mất",
         "SELENIUM", "LoginTest", "logoutSuccess", "Kiểm thử trạng thái | Smoke"),

        # --- CRUD SẢN PHẨM ADMIN (Selenium: AdminProductCrudTest) ---
        ("CRUD-01", "Hiển thị danh sách sản phẩm mặc định trên trang Admin", "CRUD Sản phẩm",
         "Kiểm tra bảng danh sách hiển thị đúng 7/8 sản phẩm mẫu (Smoke)",
         "Đã đăng nhập với quyền ADMIN tại admin.html",
         "Dữ liệu seed mặc định (LP001..LP007)",
         "1. Mở admin.html sau khi đăng nhập Admin",
         "Bảng hiển thị đủ 7 dòng sản phẩm (LP001..LP007), bộ đếm hiển thị '7 / 8'",
         "SELENIUM", "AdminProductCrudTest", "displayProductList", "Kiểm thử dương tính | Smoke"),

        ("CRUD-02", "Thêm sản phẩm thứ 8 hợp lệ thành công", "CRUD Sản phẩm",
         "Kiểm tra chức năng Create khi số lượng hiện tại < 8 (Smoke)",
         "Admin đang ở admin.html, hiện có 7 sản phẩm",
         "Mã: LP008 | Tên: ASUS Zenbook 14 OLED | Hãng: ASUS | Giá: 28990000 | Tồn: 6",
         "1. Nhập thông tin sản phẩm LP008 hợp lệ\n2. Nhấn Thêm sản phẩm",
         "Thông báo 'Thêm sản phẩm thành công.', bảng có 8 dòng, bộ đếm '8 / 8'",
         "SELENIUM", "AdminProductCrudTest", "addProductSuccess", "Phân tích giá trị biên (7->8) | Smoke"),

        ("CRUD-03", "Thêm sản phẩm thất bại do trùng mã LP001", "CRUD Sản phẩm",
         "Kiểm tra ràng buộc mã sản phẩm không được trùng (BR-02)",
         "Admin đang ở admin.html, LP001 đã tồn tại",
         "Mã: LP001 | Tên: ASUS Duplicate | Giá: 25000000 | Tồn: 3",
         "1. Nhập mã LP001 đã tồn tại\n2. Nhấn Thêm sản phẩm",
         "Hiển thị lỗi: 'Mã sản phẩm đã tồn tại.', số dòng giữ nguyên 7",
         "SELENIUM", "AdminProductCrudTest", "addProductDuplicateCode", "Phân vùng tương đương (Trùng lặp)"),

        ("CRUD-04", "Thêm sản phẩm thất bại khi thiếu tên sản phẩm", "CRUD Sản phẩm",
         "Kiểm tra tên sản phẩm không được để trống (BR-03)",
         "Admin đang ở admin.html",
         "Mã: LP008 | Tên: '' | Hãng: Dell | Giá: 22000000 | Tồn: 4",
         "1. Nhập mã LP008, bỏ trống tên\n2. Nhấn Thêm sản phẩm",
         "Hiển thị lỗi: 'Tên sản phẩm không được để trống.'",
         "SELENIUM", "AdminProductCrudTest", "addProductEmptyName", "Phân vùng tương đương (Rỗng)"),

        ("CRUD-05", "Thêm sản phẩm thất bại khi giá bằng 0", "CRUD Sản phẩm",
         "Kiểm tra biên giá bán > 0 (BR-05)",
         "Admin đang ở admin.html",
         "Mã: LP008 | Tên: Dell Inspiron 15 | Giá: 0 | Tồn: 4",
         "1. Nhập giá bán = 0\n2. Nhấn Thêm sản phẩm",
         "Hiển thị lỗi: 'Giá sản phẩm phải lớn hơn 0.'",
         "SELENIUM", "AdminProductCrudTest", "addProductZeroPrice", "Phân tích giá trị biên (Giá = 0)"),

        ("CRUD-06", "Chặn thêm sản phẩm vượt quá giới hạn 8 sản phẩm", "CRUD Sản phẩm",
         "Kiểm tra giới hạn tối đa 8 sản phẩm (BR-01)",
         "Admin thêm LP008 để danh sách đạt 8/8",
         "Sản phẩm thứ 9: LP009 | HP Pavilion 15 | HP | 19500000 | 4",
         "1. Thêm LP008 đạt 8/8\n2. Tiếp tục nhập LP009 và nhấn Thêm sản phẩm",
         "Hiển thị lỗi: 'Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.', LP009 không được thêm",
         "SELENIUM", "AdminProductCrudTest", "addProductExceedingMaxEightLimit", "Phân tích giá trị biên (9 > 8)"),

        ("CRUD-07", "Chỉnh sửa thông tin laptop thành công", "CRUD Sản phẩm",
         "Kiểm tra chức năng Update sản phẩm LP002",
         "Admin đang ở admin.html",
         "LP002 -> Tên mới: Dell XPS 13 9340 Pro | Giá: 40990000 | Tồn: 9",
         "1. Nhấn Sửa ở dòng LP002\n2. Cập nhật tên, giá, tồn kho\n3. Nhấn Lưu thay đổi",
         "Thông báo 'Cập nhật sản phẩm thành công.', bảng hiển thị tên mới",
         "SELENIUM", "AdminProductCrudTest", "editProductSuccess", "Kiểm thử dương tính"),

        ("CRUD-08", "Xóa laptop khỏi hệ thống thành công", "CRUD Sản phẩm",
         "Kiểm tra chức năng Delete với hộp thoại xác nhận (Smoke)",
         "Admin đang ở admin.html",
         "Chọn xóa sản phẩm LP003",
         "1. Nhấn Xóa ở dòng LP003\n2. Nhấn Xác nhận xóa trong modal",
         "Thông báo 'Xóa sản phẩm thành công.', bảng còn 6 dòng, không còn LP003",
         "SELENIUM", "AdminProductCrudTest", "deleteProductSuccess", "Kiểm thử dương tính | Smoke"),

        ("CRUD-09", "Tìm kiếm laptop trên trang quản lý Admin", "Tìm kiếm & CRUD",
         "Kiểm tra ô tìm kiếm lọc đúng theo tên/mã sản phẩm",
         "Admin đang ở admin.html",
         "Từ khóa: MacBook",
         "1. Nhập 'MacBook' vào ô #admin-search-input",
         "Bảng lọc hiển thị 1 dòng duy nhất là LP007 (MacBook Pro 14 M3)",
         "SELENIUM", "AdminProductCrudTest", "searchProductInAdmin", "Phân vùng tương đương"),

        ("CRUD-10", "Xác minh dữ liệu lưu bền vững trong LocalStorage sau khi sửa", "CRUD Sản phẩm",
         "Kiểm tra dữ liệu sau chỉnh sửa vẫn giữ nguyên sau khi tải lại trang",
         "Admin đang ở admin.html",
         "Sửa LP005 -> Acer Nitro V 15 Special | 23500000 | 12",
         "1. Sửa LP005 và lưu\n2. Tải lại trang (refresh)",
         "Bảng vẫn hiển thị tên 'Acer Nitro V 15 Special', giá '23.500.000', tồn kho '12'",
         "SELENIUM", "AdminProductCrudTest", "verifyPersistedDataAfterEditAndReload", "Kiểm thử bền vững dữ liệu"),

        # --- GIỎ HÀNG & LỌC SẢN PHẨM (Selenium: CartFlowTest) ---
        ("CART-01", "Lọc thương hiệu, thêm vào giỏ, tăng số lượng và chặn vượt tồn kho", "Giỏ hàng & Lọc SP",
         "Kiểm thử luồng E2E lọc sản phẩm, giỏ hàng và biên tồn kho (BR-12, BR-13) (Smoke)",
         "Giỏ hàng trống, LP003 có tồn kho = 3",
         "Lọc hãng: HP | Thêm LP003 -> tăng tới 3 -> thử tăng lên 4",
         "1. Ở products.html lọc hãng HP và thêm LP003 vào giỏ\n2. Vào cart.html tăng số lượng lên 3 rồi bấm + lần nữa\n3. Bấm Xóa",
         "Tăng lần 4 báo 'Số lượng vượt quá tồn kho hiện có.' và giữ nguyên 3; Xóa làm giỏ trống",
         "SELENIUM", "CartFlowTest", "catalogFilterAndCartStockBoundaryFlow", "Phân tích giá trị biên | Smoke"),

        # --- GIAO DIỆN LIGHT/DARK MODE, ẢNH & RESPONSIVE (Selenium: ThemeAndResponsiveTest) ---
        ("UI-01", "Chuyển đổi Light/Dark Mode và lưu trạng thái qua reload/chuyển trang", "Giao diện & Theme",
         "Kiểm tra nút #btn-theme-toggle đổi theme và lưu LocalStorage laptopstore_theme (Smoke)",
         "Mở trang index.html ở chế độ mặc định",
         "Chuyển light -> dark -> reload -> đi qua 7 trang -> chuyển lại light",
         "1. Kiểm tra data-theme mặc định là light\n2. Bấm #btn-theme-toggle -> kiểm tra dark và tải lại trang\n3. Chuyển qua 7 trang HTML\n4. Bấm lại về light",
         "Giao diện giữ đúng dark trên cả 7 trang sau tải lại và chuyển lại light bình thường",
         "SELENIUM", "ThemeAndResponsiveTest", "themeToggleShouldPersistAcrossPagesAndReload", "Kiểm thử trạng thái & UI | Smoke"),

        ("UI-02", "Kiểm tra toàn bộ hình ảnh sản phẩm & banner tải thành công", "Giao diện & Hình ảnh",
         "Xác nhận không có hình ảnh bị lỗi (broken image) trên Trang chủ, Sản phẩm, Chi tiết",
         "Website đang phục vụ đầy đủ assets/*.jpg",
         "index.html, products.html, product-detail.html?id=LP001",
         "1. Mở từng trang\n2. Kiểm tra naturalWidth > 0 cho toàn bộ thẻ <img>",
         "Số lượng ảnh lỗi bằng 0 trên tất cả các trang",
         "SELENIUM", "ThemeAndResponsiveTest", "allImagesShouldLoadWithoutBrokenLinks", "Kiểm thử giao diện"),

        ("UI-03", "Kiểm tra Responsive trên Desktop, Tablet và Mobile", "Giao diện Responsive",
         "Đảm bảo bố cục không bị tràn ngang ở 1440px, 768px và 375px",
         "Mở website ở các kích thước màn hình khác nhau",
         "Desktop 1440x900, Tablet 768x1024, Mobile 375x812",
         "1. Thay đổi kích thước cửa sổ\n2. Kiểm tra scrollWidth <= clientWidth trên 5 trang chính",
         "Không trang nào bị tràn ngang (scrollWidth <= clientWidth)",
         "SELENIUM", "ThemeAndResponsiveTest", "responsiveLayoutsShouldHaveNoHorizontalOverflow", "Kiểm thử Responsive"),

        ("UI-04", "Dashboard Admin hiển thị tổng giá trị tồn kho và lọc theo thương hiệu", "Admin Dashboard",
         "Kiểm tra thẻ #admin-total-value và bộ lọc #admin-brand-filter",
         "Đã đăng nhập Admin tại admin.html",
         "Lọc thương hiệu: Dell",
         "1. Kiểm tra giá trị tồn kho hiển thị khác 0 ₫\n2. Chọn Dell ở bộ lọc thương hiệu",
         "Hiển thị đúng 1 dòng LP002 (Dell XPS 13 9340)",
         "SELENIUM", "ThemeAndResponsiveTest", "adminDashboardAndBrandFilterShouldWork", "Kiểm thử dương tính"),

        # --- THANH TOÁN DEMO, ĐƠN HÀNG & TOAST NOTIFICATION (Selenium: OrderCheckoutAndToastTest) ---
        ("ORD-01", "Toast Notification đồng bộ trên Đăng nhập, Giỏ hàng, Quá tồn kho và Đăng xuất", "Toast Notification",
         "Kiểm tra hệ thống Toast hiển thị đúng màu, nội dung tiếng Việt trên các thao tác cốt lõi (Smoke)",
         "Khởi động trên login.html ở trạng thái sạch",
         "Sai mật khẩu -> Đúng mật khẩu -> Thêm LP003 -> Tăng vượt tồn 3 -> Đăng xuất",
         "1. Đăng nhập sai kiểm tra toast-error\n2. Đăng nhập đúng kiểm tra toast chuyển trang\n3. Thêm LP003 vào giỏ\n4. Tăng vượt tồn kho kiểm tra toast lỗi\n5. Đăng xuất kiểm tra toast thông báo",
         "Tất cả Toast hiển thị đúng nội dung và kiểu trạng thái mà không dùng alert()",
         "SELENIUM", "OrderCheckoutAndToastTest", "toastNotificationsAppearAcrossKeyUserActions", "Kiểm thử E2E & UI | Smoke"),

        ("ORD-02", "Validate Checkout, mã QR DEMO động thay đổi theo đơn/phiên & hộp xác nhận", "Thanh toán & VietQR DEMO",
         "Xác nhận chặn thiếu thông tin, sinh SVG QR mới khi tạo lại và hộp xác nhận trước PAID_DEMO (BR-14)",
         "User user01 có LP003 trong giỏ",
         "Lần 1: bỏ trống SĐT/địa chỉ | Lần 2: SĐT 0912345678, ĐC hợp lệ -> tạo lại QR -> hủy modal",
         "1. Bấm Đặt hàng khi thiếu SĐT\n2. Nhập đủ thông tin và đặt qua VietQR DEMO\n3. Bấm 'Tạo mã QR mới (DEMO)'\n4. Bấm 'Đã thanh toán' rồi bấm 'Xem lại'",
         "Chặn khi thiếu SĐT; tạo QR SVG động thay đổi token/SVG khi tạo lại; bấm 'Xem lại' giữ nguyên Chờ thanh toán và giỏ",
         "SELENIUM", "OrderCheckoutAndToastTest", "checkoutValidationDynamicDemoQrAndConfirmationDialog", "Kiểm thử nghiệp vụ & âm tính"),

        ("ORD-03", "Khách hủy thanh toán trên giao diện QR giữ nguyên giỏ hàng", "Thanh toán & VietQR DEMO",
         "Kiểm tra khi khách bấm Hủy thanh toán thì không mất sản phẩm trong giỏ (BR-14)",
         "User user01 đã tạo đơn VietQR đang chờ thanh toán",
         "Nhấn nút #btn-cancel-payment",
         "1. Tạo đơn VietQR DEMO\n2. Nhấn Hủy thanh toán",
         "Trạng thái thanh toán thành Thanh toán thất bại, đơn Đã hủy, badge giỏ hàng vẫn = 1",
         "SELENIUM", "OrderCheckoutAndToastTest", "customerCancelQrPaymentPreservesCart", "Kiểm thử chuyển trạng thái"),

        ("ORD-04", "Luồng E2E tự động PAID_DEMO & PROCESSING khi khách bấm Đã thanh toán", "Đơn hàng E2E",
         "Kiểm thử trọn vẹn luồng người mua tự xác nhận Đã thanh toán, trừ kho, xóa giỏ và Admin thấy ngay (Smoke)",
         "LP003 có tồn kho = 3, user01 đã đăng nhập",
         "Đặt LP003 (SL=1) -> Bấm 'Đã thanh toán' + xác nhận modal -> Admin đổi TT 'Đang giao hàng'",
         "1. Tạo đơn VietQR DEMO\n2. Bấm 'Đã thanh toán' và xác nhận trong modal\n3. Kiểm tra order-success.html & orders.html\n4. Admin mở tab Quản lý đơn kiểm tra PAID_DEMO & doanh thu",
         "Tự động PAID_DEMO + PROCESSING + TXN-DEMO; kho LP003 (3->2), giỏ về 0; Admin thấy ngay không cần nút duyệt",
         "SELENIUM", "OrderCheckoutAndToastTest", "fullBuyerSelfConfirmPaidDemoFlowUpdatesOrderStockCartAndAdmin", "Kiểm thử E2E | Smoke"),

        ("ORD-05", "Admin tự mua hàng được, cô lập đơn User khác & Hủy đơn hoàn tồn kho/trừ doanh thu", "Phân quyền & Tồn kho",
         "Kiểm tra Admin tự mua hàng, cô lập đơn User khác và hủy đơn PAID_DEMO hoàn tồn (BR-15, BR-16)",
         "user01 thanh toán đơn LP003, đăng ký user02, Admin mua LP001",
         "user02 truy cập đơn user01; Admin mua LP001 -> xác nhận -> hủy đơn của user01",
         "1. user02 bị chặn xem đơn user01\n2. Admin tự mua & xác nhận LP001 (5->4)\n3. Admin hủy đơn user01 kiểm tra hoàn kho & doanh thu",
         "user02 bị từ chối; LP001 còn 4; đơn user01 hủy -> LP003 hoàn lại 3 và trừ khỏi doanh thu hợp lệ",
         "SELENIUM", "OrderCheckoutAndToastTest", "adminSelfPurchaseOrderIsolationAndCancelRestoresStock", "Kiểm thử bảo mật & hoàn kho"),

        ("ORD-06", "Kiểm tra Toast Dark Mode và Responsive Checkout / Đơn hàng", "Giao diện & Toast",
         "Đảm bảo Toast và các trang mới hỗ trợ Dark Mode và không tràn ngang trên Desktop/Mobile",
         "Chuyển sang Dark Mode trên login.html",
         "Desktop 1440x900 và Mobile 375x812 trên checkout.html, orders.html, cart.html",
         "1. Bật Dark Mode và kích hoạt Toast\n2. Đổi viewport và kiểm tra scrollWidth <= clientWidth",
         "Toast hiển thị rõ trên Dark Mode và tất cả trang mới không bị tràn ngang",
         "SELENIUM", "OrderCheckoutAndToastTest", "toastDarkModeAndResponsiveCheckoutOrders", "Kiểm thử Responsive & Theme"),

        # --- UNIT TEST JUNIT 5 (LaptopStore-UnitTest) ---
        ("UTC-PV-01", "ProductValidator - Biên hợp lệ dưới (giá=1, tồn=0, tên 3 ký tự)", "Unit Test - Validator",
         "Kiểm tra biên dưới hợp lệ của đối tượng Product",
         "Khởi tạo ProductValidator",
         "id='LP9', name='Mac', brand='ASUS', price=1.0, stock=0",
         "Gọi validator.validateForCreate()",
         "Không ném ngoại lệ (Smoke)",
         "UNIT", "ProductValidatorTest", "validateForCreate_boundaryValid_shouldPass", "Phân tích giá trị biên | Smoke"),

        ("UTC-PV-02", "ProductValidator - Tham số hóa giá <= 0 (0, -1, -500000)", "Unit Test - Validator",
         "Kiểm tra quy tắc giá bán > 0 (BR-05)",
         "Khởi tạo ProductValidator",
         "price in {0.0, -1.0, -500000.0}",
         "Gọi validator.validateForCreate() qua @ParameterizedTest",
         "Ném IllegalArgumentException: 'Giá sản phẩm phải lớn hơn 0.'",
         "UNIT", "ProductValidatorTest", "validateForCreate_nonPositivePrice_shouldThrow", "BVA & Exception Testing"),

        ("UTC-PV-03", "ProductValidator - Tồn kho âm (-1, -10)", "Unit Test - Validator",
         "Kiểm tra tồn kho >= 0 (BR-06)",
         "Khởi tạo ProductValidator",
         "stock in {-1, -10}",
         "Gọi validator.validateForCreate() qua @ParameterizedTest",
         "Ném IllegalArgumentException: 'Số lượng tồn kho không được âm.'",
         "UNIT", "ProductValidatorTest", "validateForCreate_negativeStock_shouldThrow", "BVA & Exception Testing"),

        ("UTC-PV-04", "ProductValidator - Tên trống hoặc < 3 ký tự", "Unit Test - Validator",
         "Kiểm tra quy tắc tên sản phẩm BR-03",
         "Khởi tạo ProductValidator",
         "name in {null, '', '   ', 'AB'}",
         "Gọi validator.validateForCreate() qua @ParameterizedTest",
         "Ném IllegalArgumentException",
         "UNIT", "ProductValidatorTest", "validateForCreate_invalidName_shouldThrow", "BVA & Null/Empty Testing"),

        ("UTC-PV-05", "ProductValidator - Thương hiệu không được hỗ trợ", "Unit Test - Validator",
         "Kiểm tra danh sách 7 thương hiệu hợp lệ (BR-04)",
         "Khởi tạo ProductValidator",
         "brand in {'Samsung', 'LG', ''}",
         "Gọi validator.validateForCreate()",
         "Ném IllegalArgumentException: 'Thương hiệu không hợp lệ...'",
         "UNIT", "ProductValidatorTest", "validateForCreate_unsupportedBrand_shouldThrow", "Phân vùng tương đương"),

        ("UTC-PV-06", "ProductValidator - Chặn vượt giới hạn 8 sản phẩm", "Unit Test - Validator",
         "Kiểm tra BR-01 ở tầng Validator khi danh sách đã có 8 SP",
         "Danh sách hiện có 8 sản phẩm",
         "Thêm sản phẩm thứ 9 (LP009)",
         "Gọi validator.validateForCreate()",
         "Ném IllegalStateException: 'Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.'",
         "UNIT", "ProductValidatorTest", "validateForCreate_exceedMaxEightProducts_shouldThrow", "BVA & Exception Testing"),

        ("UTC-PS-01", "ProductService - Thêm sản phẩm thứ 8 hợp lệ bởi Admin", "Unit Test - ProductService",
         "Kiểm tra thêm mới hợp lệ đạt ngưỡng 8/8 (Smoke)",
         "ProductService có sẵn 7 sản phẩm seed",
         "Product('lp008', 'ASUS Zenbook 14 OLED', 'ASUS', 28990000, 7), Role.ADMIN",
         "Gọi productService.addProduct()",
         "Chuẩn hóa mã 'LP008', tổng số sản phẩm = 8",
         "UNIT", "ProductServiceTest", "addProduct_validEighthProductByAdmin_shouldSucceed", "Positive & BVA | Smoke"),

        ("UTC-PS-02", "ProductService - Thêm sản phẩm trùng mã", "Unit Test - ProductService",
         "Kiểm tra chặn trùng mã sản phẩm BR-02",
         "LP001 đã tồn tại",
         "id='LP001', Role.ADMIN",
         "Gọi productService.addProduct()",
         "Ném IllegalArgumentException: 'Mã sản phẩm đã tồn tại.'",
         "UNIT", "ProductServiceTest", "addProduct_duplicateId_shouldThrow", "Negative & Exception Testing"),

        ("UTC-PS-03", "ProductService - Thêm sản phẩm khi đã đủ 8 sản phẩm", "Unit Test - ProductService",
         "Kiểm tra chặn sản phẩm thứ 9 (BR-01)",
         "Thêm LP008 nâng tổng số lên 8",
         "Thêm LP009 với Role.ADMIN",
         "Gọi productService.addProduct()",
         "Ném IllegalStateException vượt giới hạn 8 sản phẩm",
         "UNIT", "ProductServiceTest", "addProduct_whenAlready8Products_shouldThrow", "BVA & Exception Testing"),

        ("UTC-PS-04", "ProductService - Chặn User thường thực hiện CRUD", "Unit Test - ProductService",
         "Kiểm tra phân quyền Admin BR-07",
         "Actor có vai trò Role.USER",
         "Gọi addProduct / updateProduct / deleteProduct với Role.USER",
         "Thực thi cả 3 phương thức với Role.USER",
         "Đều ném SecurityException",
         "UNIT", "ProductServiceTest", "crudProduct_byNonAdmin_shouldThrowSecurityException", "Decision Table & Security"),

        ("UTC-PS-05", "ProductService - Sửa thông tin sản phẩm", "Unit Test - ProductService",
         "Kiểm tra cập nhật sản phẩm LP002 (Smoke)",
         "LP002 tồn tại",
         "Tên mới, giá 39990000, tồn 10, Role.ADMIN",
         "Gọi productService.updateProduct()",
         "Cập nhật đúng tên, giá và tồn kho mới",
         "UNIT", "ProductServiceTest", "updateProduct_valid_shouldUpdateFields", "Positive Testing | Smoke"),

        ("UTC-PS-06", "ProductService - Xóa sản phẩm tồn tại", "Unit Test - ProductService",
         "Kiểm tra xóa sản phẩm LP003 (Smoke)",
         "Có 7 sản phẩm seed",
         "id='LP003', Role.ADMIN",
         "Gọi productService.deleteProduct()",
         "Tổng số giảm còn 6, findById('LP003') rỗng",
         "UNIT", "ProductServiceTest", "deleteProduct_existing_shouldRemoveProduct", "Positive Testing | Smoke"),

        ("UTC-PS-07", "ProductService - Tìm sản phẩm không tồn tại", "Unit Test - ProductService",
         "Kiểm tra ném ngoại lệ khi tìm mã không tồn tại",
         "LP999 không tồn tại",
         "id='LP999'",
         "Gọi productService.getByIdRequired('LP999')",
         "Ném NoSuchElementException",
         "UNIT", "ProductServiceTest", "getByIdRequired_notFound_shouldThrow", "Negative & Exception Testing"),

        ("UTC-PS-08", "ProductService - Lọc theo hãng và sắp xếp giá giảm dần", "Unit Test - ProductService",
         "Kiểm tra BR-13 tìm kiếm, lọc và sắp xếp",
         "Thêm thêm 1 mẫu ASUS giá 24M bên cạnh LP001 32.99M",
         "brand='ASUS', sort='price_desc'",
         "Gọi productService.searchAndFilter()",
         "Trả về 2 sản phẩm ASUS theo thứ tự LP001 trước LP008",
         "UNIT", "ProductServiceTest", "searchAndFilter_brandAndSortDesc_shouldReturnMatchedSorted", "Positive Testing"),

        ("UTC-US-01", "UserService - Tìm theo username/email không phân biệt hoa thường", "Unit Test - UserService",
         "Kiểm tra tìm kiếm user linh hoạt",
         "Có 2 user seed (admin, user01)",
         "'ADMIN', 'User01@LaptopStore.VN', 'khongtontai'",
         "Gọi userService.findByUsernameOrEmail()",
         "Tìm thấy 2 trường hợp đầu, rỗng ở trường hợp thứ 3",
         "UNIT", "UserServiceTest", "findByUsernameOrEmail_caseInsensitive_shouldFind", "EP Testing"),

        ("UTC-US-02", "UserService - Kiểm tra tồn tại email và username", "Unit Test - UserService",
         "Kiểm tra existsByEmail và existsByUsername",
         "Có sẵn admin@laptopstore.vn và user01",
         "Email/username có sẵn và chưa có",
         "Gọi existsByEmail / existsByUsername",
         "Trả true với dữ liệu có sẵn, false với dữ liệu mới",
         "UNIT", "UserServiceTest", "existsChecks_shouldReturnAccurateBooleans", "Positive & Negative Testing"),

        ("UTC-US-03", "UserService - Lưu người dùng mới", "Unit Test - UserService",
         "Kiểm tra lưu User hợp lệ vào danh sách",
         "Có 2 user seed",
         "User USR003",
         "Gọi userService.save()",
         "Kích thước danh sách tăng lên 3",
         "UNIT", "UserServiceTest", "save_validUser_shouldAdd", "Positive Testing"),

        ("UTC-AU-01", "AuthService - Đăng ký hợp lệ tạo Role.USER", "Unit Test - AuthService",
         "Kiểm tra đăng ký thành công ở tầng Service (Smoke)",
         "UserService seed ban đầu",
         "khoatm@example.com / khoatm_99 / Pass@1234",
         "Gọi authService.register()",
         "Trả về User mới với Role.USER và lưu vào UserService",
         "UNIT", "AuthServiceTest", "register_validInput_shouldCreateUser", "Positive Testing | Smoke"),

        ("UTC-AU-02", "AuthService - Đăng ký email sai định dạng", "Unit Test - AuthService",
         "Kiểm tra BR-09 với tập email không hợp lệ",
         "Khởi tạo AuthService",
         "email in {'', 'abc', 'khongco_acong.com', 'user@.com', 'user@domain'}",
         "Gọi authService.register() qua @ParameterizedTest",
         "Ném IllegalArgumentException",
         "UNIT", "AuthServiceTest", "register_invalidEmail_shouldThrow", "EP & Exception Testing"),

        ("UTC-AU-03", "AuthService - Đăng ký email đã tồn tại", "Unit Test - AuthService",
         "Kiểm tra chống trùng email BR-09",
         "user01@laptopstore.vn đã tồn tại",
         "email='user01@laptopstore.vn'",
         "Gọi authService.register()",
         "Ném IllegalArgumentException: 'Email đã được sử dụng.'",
         "UNIT", "AuthServiceTest", "register_existingEmail_shouldThrow", "Negative & Exception Testing"),

        ("UTC-AU-04", "AuthService - Đăng ký username đã tồn tại (không phân biệt hoa thường)", "Unit Test - AuthService",
         "Kiểm tra chống trùng username BR-08",
         "user01 đã tồn tại",
         "username='USER01'",
         "Gọi authService.register()",
         "Ném IllegalArgumentException: 'Tên đăng nhập đã tồn tại.'",
         "UNIT", "AuthServiceTest", "register_existingUsername_shouldThrow", "Negative & Exception Testing"),

        ("UTC-AU-05", "AuthService - Mật khẩu vi phạm biên độ dài hoặc thiếu ký tự quy định", "Unit Test - AuthService",
         "Kiểm tra chính sách mật khẩu BR-10",
         "Khởi tạo AuthService",
         "7 ký tự ('Ab1@567'), thiếu hoa, thiếu thường, thiếu số, thiếu ký tự đặc biệt, có khoảng trắng",
         "Gọi authService.register() qua @ParameterizedTest",
         "Đều ném IllegalArgumentException đúng thông báo chính sách mật khẩu",
         "UNIT", "AuthServiceTest", "register_invalidPasswordPolicy_shouldThrow", "BVA & EP Testing"),

        ("UTC-AU-06", "AuthService - Xác nhận mật khẩu không trùng", "Unit Test - AuthService",
         "Kiểm tra xác nhận mật khẩu BR-10",
         "Khởi tạo AuthService",
         "password='Pass@1234', confirm='Pass@9999'",
         "Gọi authService.register()",
         "Ném IllegalArgumentException: 'Mật khẩu xác nhận không khớp.'",
         "UNIT", "AuthServiceTest", "register_mismatchConfirmPassword_shouldThrow", "Decision Table"),

        ("UTC-AU-07", "AuthService - Đăng nhập thành công Admin & User, đăng xuất", "Unit Test - AuthService",
         "Kiểm tra login bằng username/email và kiểm tra quyền (Smoke)",
         "Có admin và user01",
         "admin/Admin@123 và user01@laptopstore.vn/User@1234",
         "Gọi login -> kiểm tra isAdminLoggedIn -> logout -> login user",
         "Admin isAdminLoggedIn=true, sau logout currentUser=null, User isAdminLoggedIn=false",
         "UNIT", "AuthServiceTest", "login_validCredentials_shouldAuthenticate", "State Transition | Smoke"),

        ("UTC-AU-08", "AuthService - Đăng nhập sai mật khẩu", "Unit Test - AuthService",
         "Kiểm tra BR-11 sai mật khẩu",
         "user01 tồn tại",
         "user01 / Wrong@123",
         "Gọi authService.login()",
         "Ném IllegalArgumentException: 'Mật khẩu không chính xác.'",
         "UNIT", "AuthServiceTest", "login_wrongPassword_shouldThrow", "Negative & Exception Testing"),

        ("UTC-AU-09", "AuthService - Đăng nhập tài khoản không tồn tại", "Unit Test - AuthService",
         "Kiểm tra BR-11 tài khoản không tồn tại",
         "UserService không có khong_ton_tai",
         "khong_ton_tai / Pass@123",
         "Gọi authService.login()",
         "Ném NoSuchElementException: 'Tài khoản không tồn tại.'",
         "UNIT", "AuthServiceTest", "login_unknownAccount_shouldThrow", "Negative & Exception Testing"),

        ("UTC-CT-01", "CartService - Thêm sản phẩm và cộng dồn số lượng", "Unit Test - CartService",
         "Kiểm tra thêm vào giỏ và cộng dồn tổng tiền (Smoke)",
         "LP001 giá 32.990.000, tồn kho 5",
         "addToCart('LP001', 2) rồi addToCart('LP001', 1)",
         "Gọi addToCart 2 lần cùng mã LP001",
         "Giỏ có 1 dòng, tổng số lượng = 3, tổng tiền = 98.970.000",
         "UNIT", "CartServiceTest", "addToCart_validProduct_shouldAddAndAccumulate", "Positive Testing | Smoke"),

        ("UTC-CT-02", "CartService - Tăng/giảm số lượng và tự xóa khi giảm về 0", "Unit Test - CartService",
         "Kiểm tra BR-12 tăng giảm số lượng",
         "LP003 tồn kho 3",
         "add 1 -> increase -> decrease -> decrease",
         "Gọi increaseQuantity và decreaseQuantity",
         "Số lượng lên 2, xuống 1, giảm tiếp thành giỏ rỗng",
         "UNIT", "CartServiceTest", "increaseAndDecreaseQuantity_shouldUpdateAndRemoveAtZero", "State Transition & BVA"),

        ("UTC-CT-03", "CartService - Xóa sản phẩm và tính tổng nhiều sản phẩm", "Unit Test - CartService",
         "Kiểm tra tính tổng tiền và xóa sản phẩm",
         "Giỏ có LP001 (1x32.99M) và LP005 (2x21.99M)",
         "removeFromCart('LP001')",
         "Thêm 2 mã -> kiểm tổng 76.97M -> xóa LP001 -> kiểm tổng 43.98M",
         "Tổng tiền cập nhật chính xác còn 43.980.000",
         "UNIT", "CartServiceTest", "removeFromCart_andCalculateTotal_shouldBeAccurate", "Positive Testing"),

        ("UTC-CT-04", "CartService - Chặn số lượng vượt tồn kho khi thêm hoặc tăng", "Unit Test - CartService",
         "Kiểm tra biên tồn kho BR-12",
         "LP003 tồn kho = 3, trong giỏ đã có 3",
         "increaseQuantity('LP003') và addToCart('LP003', 1)",
         "Thực hiện tăng và thêm tiếp vượt 3",
         "Đều ném IllegalStateException: 'Số lượng vượt quá tồn kho hiện có.'",
         "UNIT", "CartServiceTest", "addOrIncrease_exceedStock_shouldThrowIllegalState", "BVA & Exception Testing"),

        ("UTC-CT-05", "CartService - Chặn sản phẩm hết hàng (stock=0) hoặc số lượng <=0", "Unit Test - CartService",
         "Kiểm tra biên tồn kho 0 và số lượng âm",
         "Thêm LP008 có stock=0",
         "addToCart('LP008',1), addToCart('LP001',0), updateQuantity('LP001',-1)",
         "Gọi các hàm với dữ liệu biên âm/0",
         "Ném IllegalStateException khi hết hàng và IllegalArgumentException khi số lượng <= 0",
         "UNIT", "CartServiceTest", "addToCart_outOfStockOrInvalidQty_shouldThrow", "BVA & Exception Testing"),

        # --- ĐƠN HÀNG & THANH TOÁN DEMO (Unit Test: OrderServiceTest) ---
        ("UTC-OR-01", "OrderService - Tạo đơn sinh mã QR DEMO riêng, giữ nguyên giỏ và chưa trừ kho", "Unit Test - OrderService",
         "Kiểm tra BR-14 tạo 2 đơn sinh 2 token QR khác nhau, giữ giỏ và kho khi PENDING (Smoke)",
         "Giỏ có LP003 (SL=2, stock=3)",
         "createOrder 2 lần (IDEMP-001, IDEMP-002)",
         "Gọi orderService.createOrder()",
         "Mã ORD-YYYYMMDD-001/002, token QR khác nhau, giỏ giữ 2 và kho giữ 3",
         "UNIT", "OrderServiceTest", "createOrderShouldGenerateUniqueQrTokenAndPreserveCartBeforePaid", "Positive Testing | Smoke"),

        ("UTC-OR-02", "OrderService - Chống tạo trùng đơn hàng với idempotencyKey", "Unit Test - OrderService",
         "Kiểm tra nhấn Đặt hàng nhiều lần cùng idempotencyKey",
         "Giỏ có LP001 (SL=1)",
         "Gọi createOrder 2 lần với key='KEY-REPEAT'",
         "Gọi lặp createOrder với cùng idempotencyKey",
         "Trả về cùng 1 mã đơn, danh sách chỉ có đúng 1 đơn hàng",
         "UNIT", "OrderServiceTest", "createOrderWithSameIdempotencyKeyShouldReturnExistingOrder", "Idempotency Testing"),

        ("UTC-OR-03", "OrderService - Chặn đặt hàng khi thiếu địa chỉ hoặc sai SĐT", "Unit Test - OrderService",
         "Kiểm tra validate thông tin giao hàng BR-14",
         "Giỏ có LP001",
         "SĐT='123' và địa chỉ='HN'",
         "Gọi createOrder với dữ liệu không hợp lệ",
         "Đều ném IllegalArgumentException",
         "UNIT", "OrderServiceTest", "createOrderInvalidCustomerInfoShouldThrow", "Negative Testing"),

        ("UTC-OR-04", "OrderService - Chặn đặt hàng khi giỏ hàng trống", "Unit Test - OrderService",
         "Kiểm tra không cho tạo đơn từ giỏ rỗng",
         "Giỏ hàng rỗng",
         "createOrder với giỏ rỗng",
         "Gọi orderService.createOrder()",
         "Ném IllegalStateException: 'Giỏ hàng đang trống...'",
         "UNIT", "OrderServiceTest", "createOrderEmptyCartShouldThrow", "Exception Testing"),

        ("UTC-OR-05", "OrderService - Tạo lại mã QR DEMO sinh token mới khác token cũ", "Unit Test - OrderService",
         "Kiểm tra BR-14 sinh mã QR mới cho mỗi lần yêu cầu thanh toán",
         "Đơn VietQR đang PENDING",
         "regenerateDemoQr(orderId, customer)",
         "Gọi regenerateDemoQr()",
         "demoQrToken mới khác token trước đó",
         "UNIT", "OrderServiceTest", "regenerateDemoQrShouldProduceNewToken", "Positive Testing"),

        ("UTC-OR-06", "OrderService - Khách hủy thanh toán giữ nguyên giỏ và tồn kho", "Unit Test - OrderService",
         "Kiểm tra BR-14 khi khách hủy trước khi xác nhận thanh toán",
         "Đơn PENDING chưa trừ kho",
         "cancelPaymentByCustomer(orderId, user01)",
         "Gọi cancelPaymentByCustomer()",
         "Đơn chuyển FAILED/CANCELLED, giỏ = 1 và tồn kho LP003 giữ nguyên = 3",
         "UNIT", "OrderServiceTest", "customerCancelPaymentShouldKeepCart", "State Transition"),

        ("UTC-OR-07", "OrderService - Người mua bấm Đã thanh toán chuyển PAID_DEMO, PROCESSING & trừ kho 1 lần", "Unit Test - OrderService",
         "Kiểm tra BR-15 tự động cập nhật thanh toán DEMO, chỉ xóa SP đã mua (Smoke)",
         "Đơn gồm LP003 (x2), giỏ hiện có thêm LP005 (x1)",
         "confirmPaymentByBuyerDemo(orderId, customer)",
         "Xác nhận thanh toán lần 1 rồi thử gọi lần 2",
         "Lần 1: PAID_DEMO, PROCESSING, TXN-DEMO-..., LP003 còn 1, giỏ chỉ còn LP005; Lần 2: ném IllegalStateException",
         "UNIT", "OrderServiceTest", "buyerConfirmPaymentDemoShouldAutoPayDeductStockAndClearPurchasedItems", "Positive & Idempotency | Smoke"),

        ("UTC-OR-08", "OrderService - Admin cũng có thể tự mua hàng và xác nhận Đã thanh toán DEMO", "Unit Test - OrderService",
         "Kiểm tra Admin tự mua LP001 và xác nhận thanh toán",
         "Admin thêm LP001 (stock=5) vào giỏ",
         "createOrder(adminUser) -> confirmPaymentByBuyerDemo(adminUser)",
         "Admin đặt đơn và bấm Đã thanh toán",
         "PAID_DEMO, PROCESSING, kho LP001 còn 4, giỏ trống",
         "UNIT", "OrderServiceTest", "adminCanAlsoPurchaseAndConfirmDemoPayment", "Positive Testing"),

        ("UTC-OR-09", "OrderService - Chặn User khác xác nhận thanh toán hộ đơn không phải của mình", "Unit Test - OrderService",
         "Kiểm tra bảo mật quyền xác nhận thanh toán",
         "user01 tạo đơn; tồn tại user02",
         "confirmPaymentByBuyerDemo(orderId, otherCustomer)",
         "user02 gọi confirmPaymentByBuyerDemo",
         "Ném SecurityException",
         "UNIT", "OrderServiceTest", "confirmPaymentShouldRejectNonOwnerCustomer", "Authorization & Negative"),

        ("UTC-OR-10", "OrderService - Hủy đơn PAID_DEMO hoàn tồn kho 1 lần và loại khỏi doanh thu", "Unit Test - OrderService",
         "Kiểm tra BR-15 hoàn kho khi Admin hủy đơn PAID_DEMO & trừ khỏi doanh thu hợp lệ",
         "Đơn LP003 (x2) đã PAID_DEMO (kho 3->1, doanh thu 70.98M)",
         "cancelOrderByAdmin(orderId, ADMIN, true, 'Hoàn tiền DEMO cho khách')",
         "Hủy đơn lần 1 -> kiểm tra kho = 3 & doanh thu = 0 -> thử hủy lần 2",
         "Lần 1: CANCELLED/REFUNDED, LP003 về 3, doanh thu = 0; Lần 2: ném IllegalStateException",
         "UNIT", "OrderServiceTest", "cancelPaidDemoOrderShouldRestoreStockOnceAndExcludeFromRevenue", "State Transition"),

        ("UTC-OR-11", "OrderService - Chặn hoàn thành đơn khi chưa hoàn tất thanh toán DEMO", "Unit Test - OrderService",
         "Kiểm tra BR-16 không chuyển COMPLETED nếu chưa PAID_DEMO",
         "Đơn COD đang PENDING",
         "updateOrderStatus(orderId, COMPLETED, ADMIN)",
         "Gọi updateOrderStatus sang COMPLETED",
         "Ném IllegalStateException",
         "UNIT", "OrderServiceTest", "cannotCompleteUnpaidOrder", "State Guard"),

        ("UTC-OR-12", "OrderService - Cô lập quyền xem đơn hàng giữa các khách hàng", "Unit Test - OrderService",
         "Kiểm tra BR-16 khách chỉ xem được đơn của mình",
         "user01 tạo đơn; tồn tại user02",
         "getOrdersForUser(user02) và getOrderById(orderId, user02)",
         "user02 truy xuất đơn của user01",
         "Danh sách user02 rỗng; getOrderById ném SecurityException",
         "UNIT", "OrderServiceTest", "customerOrderOwnershipIsolation", "Authorization Testing"),

        ("UTC-OR-13", "OrderService - Snapshot đơn hàng giữ nguyên giá/tên lúc mua", "Unit Test - OrderService",
         "Kiểm tra bất biến thông tin sản phẩm trong đơn sau khi Admin sửa SP",
         "user01 đặt LP002 giá 38.99M",
         "Admin cập nhật LP002 giá mới 45.00M",
         "Sửa sản phẩm LP002 và kiểm tra lại giá trong đơn hàng cũ",
         "Đơn hàng vẫn giữ nguyên unitPrice = 38.990.000 và tên gốc",
         "UNIT", "OrderServiceTest", "orderSnapshotPreservesPurchasePriceAfterProductEdit", "Data Integrity Testing"),
    ]


def build_excel_and_pdf(unit_res, sel_res):
    catalog = get_test_cases_catalog()
    wb = Workbook()
    ws = wb.active
    ws.title = "Test Cases"

    headers = [
        "Test Case ID",
        "Tên Test Case",
        "Chức năng",
        "Mục tiêu kiểm thử",
        "Điều kiện tiên quyết",
        "Dữ liệu đầu vào",
        "Các bước thực hiện",
        "Kết quả mong đợi",
        "Kết quả thực tế",
        "Trạng thái (Pass/Fail)",
        "Ghi chú",
    ]

    header_fill = PatternFill("solid", fgColor="1E1B4B")
    header_font = Font(name="Calibri", size=11, bold=True, color="FFFFFF")
    pass_fill = PatternFill("solid", fgColor="DCFCE7")
    fail_fill = PatternFill("solid", fgColor="FEE2E2")
    pending_fill = PatternFill("solid", fgColor="FEF3C7")
    thin_border = Border(
        left=Side(style="thin", color="CBD5E1"),
        right=Side(style="thin", color="CBD5E1"),
        top=Side(style="thin", color="CBD5E1"),
        bottom=Side(style="thin", color="CBD5E1"),
    )

    ws.append(headers)
    for col_idx in range(1, len(headers) + 1):
        cell = ws.cell(row=1, column=col_idx)
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.border = thin_border
    ws.row_dimensions[1].height = 28

    rows_for_html = []
    for row_idx, item in enumerate(catalog, start=2):
        (tc_id, title, feature, obj, pre, data, steps, expected, runner_type, cls, method, tech) = item
        lookup = unit_res if runner_type == "UNIT" else sel_res
        status, actual = lookup.get((cls, method), ("CHƯA THỰC THI", "Chưa có kết quả thực thi XML"))

        row_values = [tc_id, title, feature, obj, pre, data, steps, expected, actual, status, tech]
        ws.append(row_values)
        rows_for_html.append(row_values)

        for col_idx in range(1, len(headers) + 1):
            c = ws.cell(row=row_idx, column=col_idx)
            c.font = Font(name="Calibri", size=10)
            c.alignment = Alignment(vertical="top", wrap_text=True)
            c.border = thin_border
            if col_idx == 10:
                c.alignment = Alignment(horizontal="center", vertical="center")
                c.font = Font(name="Calibri", size=10, bold=True)
                if status == "Pass":
                    c.fill = pass_fill
                elif status == "Fail":
                    c.fill = fail_fill
                else:
                    c.fill = pending_fill

    col_widths = [14, 34, 20, 32, 26, 30, 34, 34, 34, 18, 28]
    for idx, width in enumerate(col_widths, start=1):
        ws.column_dimensions[get_column_letter(idx)].width = width

    ws.freeze_panes = "A2"
    xlsx_path = os.path.join(DOCS_DIR, "Test-Cases.xlsx")
    wb.save(xlsx_path)
    print(f"Đã tạo {xlsx_path} ({len(catalog)} test cases)")

    # Tạo HTML chuẩn đẹp để xuất PDF bằng Google Chrome Headless
    html_rows = []
    for r in rows_for_html:
        badge_cls = "pass" if r[9] == "Pass" else ("fail" if r[9] == "Fail" else "pending")
        tds = "".join(
            f'<td class="{badge_cls if i == 9 else ""}">{html.escape(str(val)).replace(chr(10), "<br/>")}</td>'
            for i, val in enumerate(r)
        )
        html_rows.append(f"<tr>{tds}</tr>")

    html_doc = f"""<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8" />
<title>Bộ Test Cases - Laptop Store ASM</title>
<style>
  @page {{ size: A3 landscape; margin: 12mm; }}
  body {{ font-family: "Segoe UI", Arial, sans-serif; color: #0f172a; font-size: 9.5pt; }}
  h1 {{ color: #1e1b4b; font-size: 16pt; margin-bottom: 4px; }}
  p.meta {{ color: #475569; margin-top: 0; margin-bottom: 12px; font-size: 9pt; }}
  table {{ width: 100%; border-collapse: collapse; table-layout: fixed; }}
  th, td {{ border: 1px solid #cbd5e1; padding: 5px 6px; vertical-align: top; word-wrap: break-word; }}
  th {{ background: #1e1b4b; color: #ffffff; text-align: left; font-size: 8.5pt; }}
  tr:nth-child(even) {{ background: #f8fafc; }}
  td.pass {{ background: #dcfce7; color: #15803d; font-weight: bold; text-align: center; }}
  td.fail {{ background: #fee2e2; color: #b91c1c; font-weight: bold; text-align: center; }}
  td.pending {{ background: #fef3c7; color: #b45309; font-weight: bold; text-align: center; }}
</style>
</head>
<body>
  <h1>BỘ TEST CASE CHI TIẾT – DỰ ÁN LAPTOP STORE (ASM KIỂM THỬ NÂNG CAO)</h1>
  <p class="meta">Tổng số Test Case: {len(rows_for_html)} | Cập nhật tự động từ kết quả thực thi Surefire XML lúc {datetime.now().strftime('%d/%m/%Y %H:%M:%S')}</p>
  <table>
    <thead>
      <tr>
        <th style="width:6%;">ID</th>
        <th style="width:10%;">Tên Test Case</th>
        <th style="width:8%;">Chức năng</th>
        <th style="width:10%;">Mục tiêu</th>
        <th style="width:9%;">Điều kiện tiên quyết</th>
        <th style="width:10%;">Dữ liệu đầu vào</th>
        <th style="width:11%;">Các bước</th>
        <th style="width:11%;">Kết quả mong đợi</th>
        <th style="width:11%;">Kết quả thực tế</th>
        <th style="width:6%;">Trạng thái</th>
        <th style="width:8%;">Ghi chú</th>
      </tr>
    </thead>
    <tbody>
      {"".join(html_rows)}
    </tbody>
  </table>
</body>
</html>"""

    html_tmp = os.path.join(DOCS_DIR, "_test_cases_print.html")
    pdf_path = os.path.join(DOCS_DIR, "Test-Cases.pdf")
    with open(html_tmp, "w", encoding="utf-8") as f:
        f.write(html_doc)

    file_url = "file:///" + html_tmp.replace("\\", "/")
    subprocess.run(
        [
            CHROME_EXE,
            "--headless=new",
            "--disable-gpu",
            "--no-sandbox",
            "--print-to-pdf-no-header",
            f"--print-to-pdf={pdf_path}",
            file_url,
        ],
        check=True,
    )
    if os.path.exists(html_tmp):
        os.remove(html_tmp)
    print(f"Đã tạo {pdf_path}")


if __name__ == "__main__":
    unit_res, unit_sum = parse_surefire_results(UNIT_REPORTS)
    sel_res, sel_sum = parse_surefire_results(SELENIUM_REPORTS)
    print("Unit Test Summary:", unit_sum)
    print("Selenium Test Summary:", sel_sum)
    build_test_plan_docx(unit_sum, sel_sum)
    build_excel_and_pdf(unit_res, sel_res)
