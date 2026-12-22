# AutoGarage — Hệ thống Quản lý Gara Ô tô & Đặt lịch Sửa chữa

Đồ án môn **Phát triển ứng dụng với Java**, cấu trúc 3 package chuẩn **controller / dal / model** (`Servlet` + `DBContext / DAO` + `Model` + `JSP / EL / JSTL` + `JDBC MySQL`), chạy trên **Eclipse Dynamic Web Project** + **Apache Tomcat 10.1 (Jakarta EE)** + **MySQL**.

**Tính năng nổi bật:** đặt lịch online · quản lý phiếu sửa chữa, kho phụ tùng, hóa đơn · Dashboard biểu đồ (Chart.js) · tìm kiếm + phân trang · xuất Excel / lưu PDF hóa đơn · mã QR VietQR · **chatbot tư vấn Gemini AI** đọc dữ liệu thật từ CSDL · cài đặt được như ứng dụng (PWA).

---

## 1. Lấy code về máy (làm 1 lần)

```bash
cd ~/eclipse-workspace            # hoặc thư mục bất kỳ
git clone https://github.com/thehieu05/AutoGarage.git
cd AutoGarage
git checkout dev                  # nhánh phát triển chung của nhóm
```

Eclipse: **File → Import… → General → Existing Projects into Workspace** → chọn thư mục `AutoGarage` → **Finish**.
Nếu báo thiếu `jakarta.servlet`: chuột phải project → **Properties → Targeted Runtimes** → tick **Apache Tomcat v10.1** → Apply.

## 2. Tạo Cơ sở dữ liệu (làm 1 lần, mỗi máy tự chạy)

GitHub chỉ lưu file lệnh `database/garage_db.sql`, MySQL chạy riêng trên máy mỗi người. Chọn **1 trong 2 cách**:

- **MySQL Workbench:** File → Open SQL Script… → `database/garage_db.sql` → bấm **⚡ Execute**.
- **XAMPP (không có Workbench):** mở XAMPP → **Start MySQL** → trong Eclipse mở `src/main/java/tools/TaoCSDL.java` → **Run → Run As → Java Application** (console báo `XONG!` là được).

**Đã có CSDL từ bản cũ?** Không cần chạy lại file này: khi web khởi động, `TaoBangListener` tự tạo các bảng mới (giống `database/upgrade_v2.sql`), dữ liệu cũ giữ nguyên.

Khi nhóm sửa bảng/thêm cột: cập nhật `database/garage_db.sql`, push lên; các bạn khác pull về và chạy lại file này.

## 3. Cấu hình mật khẩu MySQL của máy bạn (KHÔNG sửa code)

Copy `src/main/java/db.properties.example` thành **`src/main/java/db.properties`** rồi sửa:

```properties
db.user=root
db.password=123456     # mật khẩu root MySQL của máy bạn; dùng XAMPP thì để trống
```

File này đã `.gitignore` nên **mỗi người một mật khẩu, không ai bị đè**. Không có file thì mặc định `root / 12345678`.

Muốn mã QR thanh toán hiện đúng tài khoản nhận tiền: copy `thanhtoan.properties.example` thành **`thanhtoan.properties`** (cùng thư mục) rồi điền ngân hàng, số tài khoản, tên. File này cũng không đưa lên git.

## 4. Chạy web

Chuột phải project → **Run As → Run on Server** → **Tomcat v10.1** → mở `http://localhost:8080/AutoGarage/`

> Sửa code mà web không đổi: chọn project → nhấn **F5** (Refresh) → tab Servers → **Restart**.
> Nên bật 1 lần: **Window → Preferences → General → Workspace → ✔ Refresh using native hooks or polling**.

## 5. Bật chatbot Gemini (tùy chọn, miễn phí)

1. Lấy key tại <https://aistudio.google.com/apikey> → **Create API key**.
2. Copy `src/main/webapp/WEB-INF/gemini.properties.example` thành **`gemini.properties`** (cùng thư mục), dán key vào `gemini.api.key=`.
3. Restart Tomcat. Chatbot hiện **"Gemini AI • Trực tuyến"** là thành công.

Không có key chatbot vẫn chạy (chế độ offline trả lời từ CSDL). `gemini.properties` đã `.gitignore` — **tuyệt đối không commit API key**.

## 6. Tài khoản Demo có sẵn trong CSDL

| Vai trò | Tên đăng nhập | Mật khẩu | Chức năng chính |
| :--- | :--- | :--- | :--- |
| **Quản trị / Lễ tân (ADMIN)** | `admin` | `admin123` | Dashboard, duyệt lịch hẹn, tiếp nhận xe, phân công KTV, quản lý dịch vụ/kho phụ tùng/tài khoản, lập & in hóa đơn |
| **Kỹ thuật viên (MECHANIC)** | `tho1` (hoặc `tho2`, `tho3`) | `123456` | Xem phiếu được giao, cập nhật chẩn đoán & tiến độ, thêm dịch vụ và xuất phụ tùng (tự động trừ kho) |
| **Khách hàng (CUSTOMER)** | `khach1` (hoặc `khach2`, `khach3`) | `123456` | Quản lý xe cá nhân, đặt lịch sửa chữa trực tuyến, theo dõi/hủy lịch hẹn, xem lịch sử sửa chữa & hóa đơn |

---

## 7. Quy trình làm việc nhóm với Git

| Nhánh | Dùng để |
| :--- | :--- |
| `main` | Bản ổn định để nộp / demo. **Không code trực tiếp.** |
| `dev` | Nhánh chung, gộp code của cả nhóm. |
| `feature/<ten>-<chuc-nang>` | Nhánh riêng mỗi người, VD `feature/vy-dat-lich`. |

```bash
# Bắt đầu một việc mới
git checkout dev
git pull                                   # lấy code mới nhất
git checkout -b feature/ten-ban-chuc-nang  # tạo nhánh riêng

# Làm xong -> lưu và đẩy lên
git add .
git commit -m "Them chuc nang ..."
git push -u origin feature/ten-ban-chuc-nang
```

Sau đó lên GitHub tạo **Pull Request** từ nhánh của bạn vào `dev`, nhờ 1 bạn xem rồi **Merge**. Khi `dev` chạy ổn, nhóm trưởng tạo PR `dev → main`.

Cập nhật code của người khác về máy: `git checkout dev && git pull`, rồi trong nhánh của mình: `git merge dev`.
