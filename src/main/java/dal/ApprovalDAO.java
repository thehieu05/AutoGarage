package dal;

import model.Approval;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Duyet bao gia phat sinh truc tuyen: KTV de xuat -> khach dong y / tu choi. */
public class ApprovalDAO extends DBContext {

    private Approval mapRow(ResultSet rs) throws SQLException {
        Approval a = new Approval();
        a.setId(rs.getInt("id"));
        a.setRepairOrderId(rs.getInt("repair_order_id"));
        a.setTitle(rs.getString("title"));
        a.setReason(rs.getString("reason"));
        a.setEstimatedCost(rs.getBigDecimal("estimated_cost"));
        a.setStatus(rs.getString("status"));
        int by = rs.getInt("created_by");
        a.setCreatedBy(rs.wasNull() ? null : by);
        a.setCreatedByName(rs.getString("created_by_name"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        a.setRespondedAt(rs.getTimestamp("responded_at"));
        a.setCustomerNote(rs.getString("customer_note"));
        return a;
    }

    public List<Approval> getByOrderId(int orderId) {
        String sql = "SELECT ap.*, u.full_name AS created_by_name FROM repair_order_approvals ap "
                   + "LEFT JOIN users u ON ap.created_by = u.id WHERE ap.repair_order_id = ? ORDER BY ap.created_at DESC";
        List<Approval> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** So de xuat dang cho khach duyet (hien thong bao cho khach hang). */
    public int countPendingByCustomer(int customerId) {
        String sql = "SELECT COUNT(*) FROM repair_order_approvals ap JOIN repair_orders ro ON ap.repair_order_id = ro.id "
                   + "WHERE ro.customer_id = ? AND ap.status = 'PENDING'";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String create(int orderId, String title, String reason, BigDecimal cost, int createdBy) throws SQLException {
        if (title == null || title.isBlank()) {
            return "Vui lòng nhập hạng mục phát sinh.";
        }
        if (cost == null || cost.signum() < 0) {
            return "Chi phí dự kiến không hợp lệ.";
        }
        String sql = "INSERT INTO repair_order_approvals (repair_order_id, title, reason, estimated_cost, created_by) "
                   + "SELECT ro.id, ?, ?, ?, ? FROM repair_orders ro WHERE ro.id = ? AND ro.status <> 'PAID'";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, title.trim());
        ps.setString(2, reason == null || reason.isBlank() ? null : reason.trim());
        ps.setBigDecimal(3, cost);
        if (createdBy > 0) {
            ps.setInt(4, createdBy);
        } else {
            ps.setNull(4, Types.INTEGER);
        }
        ps.setInt(5, orderId);
        return ps.executeUpdate() == 1 ? null : "Phiếu đã thanh toán, không thể thêm đề xuất phát sinh.";
    }

    /**
     * Khach hang phan hoi de xuat. Chi chu xe moi duoc duyet, va chi duyet duoc de xuat dang cho.
     * @return null neu thanh cong, nguoc lai la thong bao loi
     */
    public String respond(int approvalId, int customerId, boolean approve, String note) throws SQLException {
        String sql = "UPDATE repair_order_approvals ap JOIN repair_orders ro ON ap.repair_order_id = ro.id "
                   + "SET ap.status = ?, ap.responded_at = CURRENT_TIMESTAMP, ap.customer_note = ? "
                   + "WHERE ap.id = ? AND ro.customer_id = ? AND ap.status = 'PENDING' AND ro.status <> 'PAID'";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, approve ? "APPROVED" : "REJECTED");
        ps.setString(2, note == null || note.isBlank() ? null : note.trim());
        ps.setInt(3, approvalId);
        ps.setInt(4, customerId);
        return ps.executeUpdate() == 1 ? null : "Đề xuất không tồn tại hoặc đã được xử lý trước đó.";
    }
}
