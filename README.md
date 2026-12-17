# MyLedger - Quản lý tài chính cá nhân

Ứng dụng web quản lý tài chính cá nhân xây dựng theo mô hình 3 tầng với **Spring Boot 3.4.3**, **Spring Data JPA**, **JSP/JSTL 3.0**, **SiteMesh 3.2.2** và **MySQL**.

## Thông tin thực hiện
- **Sinh viên**: Phan Khánh An
- **MSSV**: `24162004`
- **Mã đề**: Đề số 02
- **Quy ước đặt tên**: Mọi lớp Java trong `src/` đều mang hậu tố `_24162004`.

## Kiến trúc hệ thống
- **Presentation Layer** (`lt_web.controller`, JSP/JSTL, SiteMesh 3): Tách biệt decorator cho người dùng (`user.jsp`) và quản trị viên (`admin.jsp`); kiểm soát phiên và phân quyền qua Interceptor trong `WebMvcConfig_24162004`.
- **Business Layer** (`lt_web.service`): Xử lý nghiệp vụ tổng hợp thu chi, kiểm soát định mức, tải ảnh biên lai minh chứng, tìm kiếm và phân trang.
- **Data Access Layer** (`lt_web.entity`, `lt_web.repository`): Ánh xạ JPA cho 4 thực thể chính (`users`, `financial_wallet`, `category`, `tasks`), khởi tạo dữ liệu mẫu tự động qua `DataInitializer_24162004`.

## Tính năng chính
- **Khách vãng lai**: Trang chủ (`/home`), giới thiệu tính năng (`/products`), đăng nhập (`/login`) và đăng ký tài khoản với hạn mức chi dự kiến tùy chọn (`/register`).
- **Người dùng cá nhân**:
  - **Tổng quan (`/dashboard`)**: Thống kê thu nhập, chi tiêu, chênh lệch số dư, tỷ lệ hoàn thành, lọc theo khoảng ngày và cảnh báo vượt định mức.
  - **Nhiệm vụ thu chi (`/tasks`)**: CRUD đầy đủ, tìm kiếm, sắp xếp, phân trang 6 dòng mỗi trang, xuất CSV và xem chi tiết kèm tải ảnh biên lai minh chứng (`/tasks/detail`).
  - **Danh mục (`/categories`) và Ví tiền (`/wallets`)**: CRUD có tìm kiếm, phân trang, theo dõi định mức sử dụng theo từng nhóm và quản lý nguồn tiền cá nhân.
  - **Hồ sơ cá nhân (`/profile`)**: Cập nhật thông tin tài khoản, ảnh đại diện và hạn mức chi tiêu tháng.
- **Quản trị viên (`/admin`)**:
  - **Quản trị hệ thống (`/admin/dashboard`, `/admin/users`)**: Theo dõi số lượng tài khoản, tạo/sửa/xóa và khóa hoặc mở khóa người dùng, không truy cập dữ liệu thu chi cá nhân của thành viên.
  - **Danh mục mặc định (`/admin/categories`)**: Quản lý bộ danh mục mẫu dùng chung cho toàn hệ thống.

## Tài khoản khởi tạo sẵn
Mật khẩu chung cho các tài khoản mẫu: `123456`
- **Admin**: `admin` (`admin@finance.vn`)
- **user1**: `user01` (`user01@finance.vn`)
- **user2**: `user02` (`user02@finance.vn`)

## Kiểm thử và khởi chạy
1. Cơ sở dữ liệu: Cấu hình kết nối MySQL tại `src/main/resources/application.properties` (tham khảo thêm script tại `database/schema.sql` và `database/seed.sql`).
2. Chạy kiểm thử và đóng gói WAR:
   ```bash
   mvn clean test package
   ```
3. Khởi chạy ứng dụng:
   ```bash
   java -jar target/De02_24162004_Phan_Khanh_An_MyLedger.war
   ```
# KT_GK_LT_Web
