package dal;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.Random;

// kết nối CSDL
public class DBContext {
    protected Connection connection;

    // dùng chung 1 kết nối trong 1 request
    private static final ThreadLocal<Connection> KET_NOI_HIEN_TAI = new ThreadLocal<>();

    private static final Random NGAU_NHIEN = new Random();
    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    public DBContext() {
        // đọc tài khoản MySQL từ db.properties
        Properties cauHinh = docCauHinh();
        String ten = cauHinh.getProperty("db.user", "root").trim();
        String pass = cauHinh.getProperty("db.password", "12345678").trim();
        String url = "jdbc:mysql://localhost:3306/garage_management"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh"
                + "&useUnicode=true&characterEncoding=UTF-8";
        try {
            connection = KET_NOI_HIEN_TAI.get();
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(url, ten, pass);
                KET_NOI_HIEN_TAI.set(connection);
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Không thể kết nối CSDL MySQL: " + e.getMessage(), e);
        }
    }

    // đóng kết nối
    public static void closeConnection() {
        Connection c = KET_NOI_HIEN_TAI.get();
        KET_NOI_HIEN_TAI.remove();
        if (c != null) {
            try {
                c.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // đọc file db.properties
    private static Properties docCauHinh() {
        Properties p = new Properties();
        try (InputStream in = DBContext.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return p;
    }

    // mã hóa mật khẩu SHA-256
    public static String maHoaMatKhau(String matKhauNhap) {
        if (matKhauNhap == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] mangMaHoa = md.digest(matKhauNhap.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : mangMaHoa) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Loi ma hoa SHA-256", e);
        }
    }

    // so sánh mật khẩu
    public static boolean dungMatKhau(String matKhauNhap, String matKhauDaLuu) {
        if (matKhauNhap == null || matKhauDaLuu == null) {
            return false;
        }
        return maHoaMatKhau(matKhauNhap).equalsIgnoreCase(matKhauDaLuu.trim());
    }

    // tạo mã phiếu, mã hóa đơn
    public static String taoMa(String tienTo) {
        String phanNgay = LocalDateTime.now().format(DINH_DANG_NGAY);
        int phanNgauNhien = 100 + NGAU_NHIEN.nextInt(900);
        return tienTo + "-" + phanNgay + "-" + phanNgauNhien;
    }
}
