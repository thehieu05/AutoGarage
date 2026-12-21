package tools;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Chay 1 lan de tao CSDL garage_management tu file database/garage_db.sql
 * (thay cho viec bam Tia set trong MySQL Workbench).
 * Trong Eclipse: mo file nay -> Run -> Run As -> Java Application.
 * Chay xong co the xoa file nay.
 */
public class DbSetup {

    private static final String URL = "jdbc:mysql://localhost:3306/"
            + "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&useUnicode=true&characterEncoding=UTF-8";

    public static void main(String[] args) throws Exception {
        Path sql = Paths.get("database", "garage_db.sql");
        if (!Files.exists(sql)) {
            System.out.println("Khong tim thay " + sql.toAbsolutePath());
            return;
        }
        // Dung chung cau hinh voi web: src/main/java/db.properties (khong co thi root / 12345678)
        java.util.Properties cfg = new java.util.Properties();
        try (java.io.InputStream in = DbSetup.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                cfg.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
        }
        String user = cfg.getProperty("db.user", "root").trim();
        String pass = cfg.getProperty("db.password", "12345678").trim();
        StringBuilder current = new StringBuilder();
        int ok = 0;
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection con = DriverManager.getConnection(URL, user, pass);
             Statement st = con.createStatement()) {
            for (String line : Files.readAllLines(sql, StandardCharsets.UTF_8)) {
                String t = line.trim();
                if (t.isEmpty() || t.startsWith("--")) {
                    continue;
                }
                current.append(line).append('\n');
                if (t.endsWith(";")) {
                    String stmt = current.toString().trim();
                    stmt = stmt.substring(0, stmt.length() - 1);
                    st.execute(stmt);
                    ok++;
                    current.setLength(0);
                }
            }
        }
        System.out.println("XONG! Da chay " + ok + " cau lenh. CSDL garage_management da san sang.");
    }
}
