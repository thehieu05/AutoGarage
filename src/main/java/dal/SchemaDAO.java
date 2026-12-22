package dal;

import java.sql.SQLException;
import java.sql.Statement;

/** Tao cac bang moi neu CSDL chua co (giong file database/upgrade_v2.sql). */
public class SchemaDAO extends DBContext {

    private static final String[] UPGRADE_SQL = {
        // 1. Duyet bao gia phat sinh truc tuyen
        "CREATE TABLE IF NOT EXISTS repair_order_approvals ("
      + " id INT AUTO_INCREMENT PRIMARY KEY,"
      + " repair_order_id INT NOT NULL,"
      + " title VARCHAR(200) NOT NULL,"
      + " reason TEXT NULL,"
      + " estimated_cost DECIMAL(12, 0) NOT NULL DEFAULT 0,"
      + " status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',"
      + " created_by INT NULL,"
      + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
      + " responded_at TIMESTAMP NULL,"
      + " customer_note VARCHAR(255) NULL,"
      + " CONSTRAINT fk_approval_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE,"
      + " CONSTRAINT fk_approval_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL"
      + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",
        // 2. Phieu suc khoe xe (checklist da diem)
        "CREATE TABLE IF NOT EXISTS inspection_items ("
      + " id INT AUTO_INCREMENT PRIMARY KEY,"
      + " repair_order_id INT NOT NULL,"
      + " item_name VARCHAR(100) NOT NULL,"
      + " status ENUM('GOOD', 'WARNING', 'CRITICAL') NOT NULL DEFAULT 'GOOD',"
      + " note VARCHAR(255) NULL,"
      + " image_url VARCHAR(255) NULL,"
      + " UNIQUE KEY uq_inspection_item (repair_order_id, item_name),"
      + " CONSTRAINT fk_inspection_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE"
      + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",
        // 3. Danh gia sao sau sua chua
        "CREATE TABLE IF NOT EXISTS reviews ("
      + " id INT AUTO_INCREMENT PRIMARY KEY,"
      + " repair_order_id INT NOT NULL UNIQUE,"
      + " customer_id INT NOT NULL,"
      + " rating TINYINT NOT NULL,"
      + " comment TEXT NULL,"
      + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
      + " CONSTRAINT fk_review_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE,"
      + " CONSTRAINT fk_review_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE"
      + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
    };

    public void createMissingTables() throws SQLException {
        Statement st = connection.createStatement();
        for (String sql : UPGRADE_SQL) {
            st.executeUpdate(sql);
        }
        st.close();
    }
}
