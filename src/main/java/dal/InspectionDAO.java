package dal;

import model.InspectionItem;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Phieu "Suc khoe xe": checklist da diem Xanh / Vang / Do gan voi tung phieu sua chua. */
public class InspectionDAO extends DBContext {

    /** Tra ve du 9 hang muc mac dinh (hang muc chua kiem tra co status = null) + cac hang muc da luu. */
    public List<InspectionItem> getByOrderId(int orderId) {
        Map<String, InspectionItem> byName = new LinkedHashMap<>();
        for (String name : InspectionItem.DEFAULT_ITEMS) {
            byName.put(name, new InspectionItem(name, null, null));
        }
        String sql = "SELECT * FROM inspection_items WHERE repair_order_id = ? ORDER BY id";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InspectionItem it = new InspectionItem(rs.getString("item_name"), rs.getString("status"), rs.getString("note"));
                it.setId(rs.getInt("id"));
                it.setRepairOrderId(orderId);
                byName.put(it.getItemName(), it);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>(byName.values());
    }

    public boolean hasInspection(int orderId) {
        String sql = "SELECT 1 FROM inspection_items WHERE repair_order_id = ? LIMIT 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Luu toan bo checklist (them moi hoac cap nhat theo ten hang muc) trong 1 transaction. */
    public void saveAll(int orderId, List<InspectionItem> items) throws SQLException {
        String sql = "INSERT INTO inspection_items (repair_order_id, item_name, status, note) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps = connection.prepareStatement(sql);
            for (InspectionItem it : items) {
                ps.setInt(1, orderId);
                ps.setString(2, it.getItemName());
                ps.setString(3, it.getStatus());
                ps.setString(4, it.getNote() == null || it.getNote().isBlank() ? null : it.getNote().trim());
                ps.addBatch();
            }
            ps.executeBatch();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}
