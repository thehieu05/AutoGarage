package dal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Lop co so ket noi CSDL MySQL (MySQL Workbench / MySQL Server 8.0+) qua JDBC.
 * Cac lop DAO trong package `dal` ke thua DBContext de su dung getConnection().
 */
public class DBContext {

    private static final String URL =
            "jdbc:mysql://localhost:3306/garage_management"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Ho_Chi_Minh"
            + "&useUnicode=true"
            + "&characterEncoding=UTF-8";

    private static final String USER = "root";
    // Doi mat khau ben duoi thanh mat khau tai khoan root trong MySQL Workbench cua ban
    private static final String PASS = "12345678";

    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter CODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "Khong tim thay MySQL JDBC Driver! Hay them file mysql-connector-j-*.jar vao WEB-INF/lib.", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Loi ma hoa SHA-256", e);
        }
    }

    public static boolean matchesPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        return hashPassword(rawPassword).equalsIgnoreCase(storedHash.trim());
    }

    public static String generateCode(String prefix) {
        String datePart = LocalDateTime.now().format(CODE_DATE_FMT);
        int randomPart = 100 + RANDOM.nextInt(900);
        return prefix + "-" + datePart + "-" + randomPart;
    }
}
