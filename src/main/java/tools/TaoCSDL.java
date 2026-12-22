package tools;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

// tạo CSDL từ file garage_db.sql
public class TaoCSDL {

    private static final String DUONG_DAN = "jdbc:mysql://localhost:3306/"
            + "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&useUnicode=true&characterEncoding=UTF-8";

    public static void main(String[] args) throws Exception {
        Path sql = Paths.get("database", "garage_db.sql");
        if (!Files.exists(sql)) {
            System.out.println("Khong tim thay " + sql.toAbsolutePath());
            return;
        }
        java.util.Properties cfg = new java.util.Properties();
        try (java.io.InputStream in = TaoCSDL.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                cfg.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
        }
        String nguoiDung = cfg.getProperty("db.user", "root").trim();
        String pass = cfg.getProperty("db.password", "12345678").trim();
        StringBuilder hienTai = new StringBuilder();
        int ok = 0;
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection con = DriverManager.getConnection(DUONG_DAN, nguoiDung, pass);
             Statement st = con.createStatement()) {
            for (String dong : Files.readAllLines(sql, StandardCharsets.UTF_8)) {
                String t = dong.trim();
                if (t.isEmpty() || t.startsWith("--")) {
                    continue;
                }
                hienTai.append(dong).append('\n');
                if (t.endsWith(";")) {
                    String stmt = hienTai.toString().trim();
                    stmt = stmt.substring(0, stmt.length() - 1);
                    st.execute(stmt);
                    ok++;
                    hienTai.setLength(0);
                }
            }
        }
        System.out.println("XONG! Da chay " + ok + " cau lenh. CSDL garage_management da san sang.");
    }
}
