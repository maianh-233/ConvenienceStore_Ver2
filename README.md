# FreshMart (ConvenienceStoreVer2)

Ứng dụng desktop Java Swing để quản lý cửa hàng tiện lợi: bán hàng, kho, nhập/xuất, khách hàng, nhân sự, khuyến mãi, phân quyền, thống kê.  
Đây là dự án cá nhân, README này bám theo code hiện tại trong repo.

## 1) Công nghệ đang dùng

- Java 21
- Maven
- Hibernate ORM 6 + C3P0
- MySQL/MariaDB
- Swing (UI desktop)
- JWT + BCrypt
- Jakarta Mail (OTP reset mật khẩu)
- Cloudinary (upload ảnh)
- Apache POI (Excel)
- JFreeChart (thống kê)
- iTextPDF (xuất/in PDF)

## 2) Module chính trong app

- `HOME`
- `SALE` (đơn hàng + thanh toán)
- `CUSTOMER`
- `EMPLOYEE`
- `SUPPLIER`
- `UNIT`
- `CATEGORY`
- `PRODUCT`
- `IMPORT`
- `EXPORT`
- `PROMOTION`
- `STATISTIC`
- `ROLE`
- `INFORMATION`

Menu hiển thị theo quyền lấy từ DB (`permission_groups`, `permissions`, `role_permissions`).

## 3) Cấu trúc source chính

```
src/main/java/com/conveniencestore
  |- Main.java
  |- gui/                 # Giao diện Swing
  |- bus/                 # Nghiệp vụ
  |- dao/                 # Truy cập DB
  |- entity/              # Entity Hibernate
  |- mapper/              # Mapper DTO
  |- DTO/                 # Data transfer object
  |- security/            # JWT, token storage, context quyền
  |- service/             # Upload ảnh, in tài liệu...
  |- config/              # Cấu hình Mail/Cloudinary
  |- util/                # Tiện ích chung

src/main/resources
  |- hibernate.cfg.xml
  |- logback.xml
  |- icon/
```

SQL schema snapshot:  
`src/main/java/com/conveniencestore/database/conveniencestore.sql`

## 4) Thiết lập môi trường local

1. Cài Java 21 và Maven.
2. Cài MySQL/MariaDB.
3. Tạo database `conveniencestore`.
4. Import file SQL snapshot (nếu cần dữ liệu khởi tạo cấu trúc).
5. Chỉnh các thuộc tính cấu hình bên dưới.

## 5) Thuộc tính cần chỉnh (đúng theo code hiện tại)

### 5.1 Database Hibernate

File: `src/main/resources/hibernate.cfg.xml`

- `hibernate.connection.url`
- `hibernate.connection.username`
- `hibernate.connection.password`
- `hibernate.hbm2ddl.auto` (đang là `update`)

Lưu ý: schema SQL snapshot và entity có thể lệch một số cột theo thời gian; `hbm2ddl.auto=update` sẽ tự đồng bộ thêm cột/bảng khi chạy.

### 5.2 Cloudinary

File: `src/main/java/com/conveniencestore/config/CloudinaryConfig.java`

- `CLOUD_NAME`
- `API_KEY`
- `API_SECRET`
- `FOLDER`

### 5.3 Mail OTP

File: `src/main/java/com/conveniencestore/config/MailConfig.java`

- `HOST` (mặc định Gmail SMTP)
- `PORT` (587)
- `USERNAME`
- `APP_PASSWORD`
- `FROM_NAME`

### 5.4 JWT + token local

- JWT secret + thời hạn token:
  `src/main/java/com/conveniencestore/security/JwtUtil.java`
  - `SECRET_STRING`
  - `ACCESS_EXPIRE`
  - `REFRESH_EXPIRE`

- AES key lưu token local:
  `src/main/java/com/conveniencestore/security/TokenStorage.java`
  - `ENCRYPTION_KEY`

## 6) Chạy ứng dụng

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass=com.conveniencestore.Main
```




