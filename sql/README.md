# Hướng dẫn chạy SQL thủ công

## Yêu cầu
- MySQL 8.x đã cài đặt
- MySQL client (CLI) hoặc tool GUI (DBeaver, MySQL Workbench, HeidiSQL)

## Tài khoản demo

| Role | Email | Mật khẩu |
|------|-------|-----------|
| ADMIN | admin@truong.edu.vn | admin123 |
| GIANG_VIEN | nguyenvanminh@truong.edu.vn | admin123 |
| GIANG_VIEN | tranthilan@truong.edu.vn | admin123 |

## Cách chạy qua MySQL CLI

```bash
# 1. Đăng nhập MySQL
mysql -u root -p

# 2. Chạy schema (tạo DB + bảng)
SOURCE /đường/dẫn/tới/sql/01-schema.sql;

# 3. Chạy dữ liệu mẫu
SOURCE /đường/dẫn/tới/sql/02-data-seed.sql;
```

Hoặc chạy trực tiếp từ terminal:

```bash
mysql -u root -p < sql/01-schema.sql
mysql -u root -p < sql/02-data-seed.sql
```

## Cách chạy qua DBeaver / MySQL Workbench

1. Mở DBeaver → tạo connection MySQL
2. Mở file `sql/01-schema.sql` → Execute All
3. Mở file `sql/02-data-seed.sql` → Execute All

## Cấu hình kết nối trong application.yml

Mở `src/main/resources/application.yml` và chỉnh:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/quanlykythi?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh
    username: root       # ← đổi thành username MySQL của bạn
    password: root       # ← đổi thành password MySQL của bạn
```

## Chạy ứng dụng

```bash
# Trong thư mục gốc project (nơi có pom.xml)
mvn spring-boot:run

# Hoặc build trước
mvn clean package -DskipTests
java -jar target/quanlykythi-0.0.1-SNAPSHOT.jar
```

Sau khi chạy, truy cập: http://localhost:8080/login
