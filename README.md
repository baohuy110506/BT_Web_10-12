# BT_Web_10-12

**Nguyễn Bảo Huy · 24110020 · Lập trình Web**

Ba project Maven độc lập dùng Spring Boot 4.1.1, Spring Security 7, Java 26, Thymeleaf, JPA và MapStruct 1.6.3.

| Project | Tài liệu hướng dẫn | Chạy trên Windows |
|---|---|---|
| [01-shop-otp](01-shop-otp) | Spring Boot – Security 7 – MapStruct | `.\run.cmd 1` · [8083](http://localhost:8083/) |
| [02-login-security7](02-login-security7) | Chức năng Login bằng Spring Security 7, ví dụ 1 | `.\run.cmd 2` · [8088](http://localhost:8088/) |
| ↳ Chế độ custom của bài 02 | Cùng tài liệu, ví dụ 2 | `.\run.cmd 2 custom` · [8088](http://localhost:8088/) |
| [03-custom-login](03-custom-login) | Custom Login với Spring Boot 4 | `.\run.cmd 3` · [8081](http://localhost:8081/) |

## Chạy và kiểm tra

Mở PowerShell tại thư mục gốc, chạy lệnh tương ứng trong bảng. Dừng ứng dụng bằng Ctrl+C trước khi đổi chế độ bài 02. Script dùng Maven trong `D:\maven\apache-maven-3.9.16` nếu có hoặc tìm `mvn.cmd` trong PATH.

Trong thư mục của từng bài, có thể chạy `mvn clean spring-boot:run` và `mvn clean test`. Bài 02 cũng hỗ trợ Spring profile `custom` khi chạy bằng IDE. MapStruct là lựa chọn mặc định. Khi máy chưa tải được MapStruct, thêm `manual` vào cuối lệnh chạy, ví dụ `.\run.cmd 2 custom manual`, hoặc dùng `mvn -Pmanual clean test` để kiểm tra với mapper viết tay.

| Tài khoản | Email | Mật khẩu mẫu |
|---|---|---|
| admin | admin@example.com | 123456 |
| user01 | user01@gmail.com | 123456 |

Tài khoản mẫu được tạo khi bảng người dùng trống. Có thể đổi mật khẩu khởi tạo bằng biến môi trường `DEMO_PASSWORD`. Chỉ dùng tài khoản mẫu để thực hành cục bộ.

- **Bài 01** — Đăng ký, gửi lại OTP, kích hoạt, đăng nhập, tạo sản phẩm, đăng xuất và thử quên mật khẩu. Admin quản lý tài khoản tại `/users`, theo dõi tổng số người dùng và số sản phẩm của từng người. Thử tìm kiếm và tạo hơn 5 bản ghi để kiểm tra phân trang. Người dùng thường chỉ quản lý sản phẩm của mình.
- **Bài 02** — Mặc định đăng nhập bằng username và hiển thị thông tin ở header bằng Thymeleaf fragment. Chế độ custom bật Layout Dialect và cho phép dùng cả email. Kiểm tra avatar và họ tên sau đăng nhập.
- **Bài 03** — Đăng nhập bằng username hoặc email, kiểm tra tên và ảnh trong header. Thử truy cập `/admin/dashboard` bằng hai tài khoản để so sánh quyền truy cập.

## Kết nối SQL Server

Mặc định cả ba bài dùng H2 trong bộ nhớ. Dữ liệu mất khi tắt ứng dụng. Để lưu lâu dài, tạo database trên SQL Server theo bảng bên dưới. Hibernate sẽ tạo bảng khi khởi động.

| Bài | Database |
|---|---|
| 01 | web6 |
| 02 | web4 |
| 03 | web5 |

Ví dụ chạy bài 01 sau khi tạo `CREATE DATABASE web6` trên SQL Server cổng 1433. Thay thông tin trong dấu ngoặc nhọn bằng tài khoản cục bộ có quyền tạo bảng.

```powershell
$env:SPRING_PROFILES_ACTIVE = "sqlserver"
$env:DB_USER = "<ten_dang_nhap>"
$env:DB_PASSWORD = "<mat_khau>"
.\run.cmd 1
```

Đặt `DB_URL` nếu máy dùng cổng hoặc tên database khác. Mở cửa sổ PowerShell mới để trở về cấu hình mặc định sau khi dùng biến môi trường tạm thời.

## Email và Cloudinary của bài 01

Profile demo khi chưa có SMTP sẽ in OTP vào terminal. OTP có hiệu lực 5 phút, tối đa 5 lần nhập sai, chờ 60 giây để gửi lại. Khi dùng SQL Server cần cấu hình SMTP để gửi thư. Để thử CRUD không có Cloudinary, bỏ trống trường ảnh.

```powershell
$env:SMTP_HOST = "smtp.gmail.com"
$env:SMTP_PORT = "587"
$env:SMTP_USER = "<email_gui>"
$env:SMTP_PASSWORD = "<mat_khau_ung_dung>"
$env:CLOUDINARY_URL = "cloudinary://<api_key>:<api_secret>@<cloud_name>"
.\run.cmd 1
```

Chỉ nhập khóa và mật khẩu trên máy cá nhân. Không lưu chúng vào Git. Ảnh sản phẩm hỗ trợ PNG, JPEG, WebP, tối đa 3 MB.
