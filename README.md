# AutoGarage — Hệ thống Quản lý Gara Ô tô & Đặt lịch Sửa chữa

Đồ án môn **Phát triển ứng dụng với Java**, xây dựng theo đúng cấu trúc 3 package chuẩn **controller / dal / model** (`Servlet` + `DBContext / DAO` + `Model` + `JSP / EL / JSTL 2.0` + `JDBC MySQL`), triển khai trên **Eclipse Dynamic Web Project** và **Apache Tomcat 10+ (Jakarta EE)** kết nối **MySQL Workbench**.

---

## 1. Hướng dẫn tạo Cơ sở dữ liệu bằng MySQL Workbench

1. Mở **MySQL Workbench** và kết nối vào Local Instance (thường là `MySQL80`, user `root`).
2. Chọn menu **File → Open SQL Script...** → chọn file `database/garage_db.sql`.
3. Nhấn biểu tượng **Tia sét (⚡ Execute)** trên thanh công cụ để chạy toàn bộ script.
4. Nhấn nút **Refresh** ở khung **Schemas** bên trái → bạn sẽ thấy database `garage_management` gồm **10 bảng** và **2 View thống kê** cùng dữ liệu mẫu đầy đủ.
5. *(Tùy chọn để làm báo cáo)* Xuất sơ đồ ERD trực tiếp từ MySQL Workbench:
   - Chọn **Database → Reverse Engineer...** → Next → nhập mật khẩu `root` → chọn schema `garage_management` → Next → Execute.
   - MySQL Workbench sẽ tự động vẽ sơ đồ quan hệ EER Diagram chuẩn 10 bảng cho báo cáo đồ án.

---

## 2. Cấu hình kết nối MySQL trong Java

Mở file `src/main/java/dal/DBContext.java` và sửa mật khẩu `PASS` đúng với mật khẩu `root` trong MySQL Workbench trên máy của bạn:

```java
private static final String USER = "root";
private static final String PASS = "123456"; // Đổi thành mật khẩu MySQL Workbench của bạn
```

---

## 3. Thêm 3 thư viện `.jar` vào `src/main/webapp/WEB-INF/lib/`

Do dự án dùng **Eclipse Dynamic Web Project thuần** (đúng như trong slide `El-JSTL.pdf`), bạn tải 3 file `.jar` sau và chép vào thư mục `src/main/webapp/WEB-INF/lib/`:

1. `jakarta.servlet.jsp.jstl-api-2.0.0.jar` — [Tải từ Maven Central](https://repo1.maven.org/maven2/jakarta/servlet/jsp/jstl/jakarta.servlet.jsp.jstl-api/2.0.0/jakarta.servlet.jsp.jstl-api-2.0.0.jar)
2. `jakarta.servlet.jsp.jstl-2.0.0.jar` — [Tải từ Maven Central](https://repo1.maven.org/maven2/org/glassfish/web/jakarta.servlet.jsp.jstl/2.0.0/jakarta.servlet.jsp.jstl-2.0.0.jar)
3. `mysql-connector-j-8.4.0.jar` — [Tải từ Maven Central](https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar)

---

## 4. Import và chạy dự án trong Eclipse + Apache Tomcat 10

1. Mở **Eclipse IDE for Enterprise Java and Web Developers**.
2. Chọn **File → Import... → General → Existing Projects into Workspace** → chọn thư mục `AutoGarage` → **Finish**.
3. Cấu hình Server Runtime (nếu Eclipse báo thiếu `jakarta.servlet`):
   - Click chuột phải vào project `AutoGarage` → **Properties** → **Targeted Runtimes** → tick chọn **Apache Tomcat v10.0** (hoặc **v10.1**) → **Apply and Close**.
4. Click chuột phải vào project `AutoGarage` → **Run As → Run on Server** → chọn **Apache Tomcat 10**.
5. Truy cập trình duyệt tại: `http://localhost:8080/AutoGarage/`

---

## 5. Tài khoản Demo có sẵn trong CSDL

| Vai trò | Tên đăng nhập | Mật khẩu | Chức năng chính |
| :--- | :--- | :--- | :--- |
| **Quản trị / Lễ tân (ADMIN)** | `admin` | `admin123` | Dashboard, duyệt lịch hẹn, tiếp nhận xe, phân công KTV, quản lý dịch vụ/kho phụ tùng/tài khoản, lập & in hóa đơn |
| **Kỹ thuật viên (MECHANIC)** | `tho1` (hoặc `tho2`, `tho3`) | `123456` | Xem phiếu được giao, cập nhật chẩn đoán & tiến độ, thêm dịch vụ và xuất phụ tùng (tự động trừ kho) |
| **Khách hàng (CUSTOMER)** | `khach1` (hoặc `khach2`, `khach3`) | `123456` | Quản lý xe cá nhân, đặt lịch sửa chữa trực tuyến, theo dõi/hủy lịch hẹn, xem lịch sử sửa chữa & hóa đơn |
