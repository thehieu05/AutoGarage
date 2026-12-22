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

/**
 * Lop co so ket noi CSDL MySQL qua JDBC.
 * Cac lop DAO trong package dal ke thua DBContext va dung chung bien connection.
 *
 * Mo ket noi: ngay trong constructor. Dong ket noi: ConnectionFilter goi closeConnection() khi xu ly xong
 * moi request (neu khong dong, MySQL se bao "Too many connections" sau mot luc chay).
 */
public class DBContext {
    protected Connection connection;

    // Cac DAO tao trong cung mot request dung chung 1 ket noi
    private static final ThreadLocal<Connection> CURRENT = new ThreadLocal<>();

    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter CODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public DBContext() {
        // Tai khoan MySQL doc tu src/main/java/db.properties (moi may mot file, khong day len git).
        // Khong co file do thi dung mac dinh root / 12345678.
        Properties config = loadConfig();
        String name = config.getProperty("db.user", "root").trim();
        String pass = config.getProperty("db.password", "12345678").trim();
        String url = "jdbc:mysql://localhost:3306/garage_management"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh"
                + "&useUnicode=true&characterEncoding=UTF-8";
        try {
            connection = CURRENT.get();
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(url, name, pass);
                CURRENT.set(connection);
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Không thể kết nối CSDL MySQL: " + e.getMessage(), e);
        }
    }

    /** Dong ket noi cua request hien tai. */
    public static void closeConnection() {
        Connection c = CURRENT.get();
        CURRENT.remove();
        if (c != null) {
            try {
                c.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static Properties loadConfig() {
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
