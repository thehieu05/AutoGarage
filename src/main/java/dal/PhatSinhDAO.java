package dal;

import model.PhatSinh;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// xử lý đề xuất phát sinh
public class PhatSinhDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private PhatSinh taoDoiTuong(ResultSet rs) throws SQLException {
        PhatSinh a = new PhatSinh();
        a.setId(rs.getInt("id"));
        a.setPhieuSuaId(rs.getInt("repair_order_id"));
        a.setTieuDe(rs.getString("title"));
        a.setLyDo(rs.getString("reason"));
        a.setChiPhiDuKien(rs.getBigDecimal("estimated_cost"));
        a.setTrangThai(rs.getString("status"));
        int by = rs.getInt("created_by");
        a.setNguoiTao(rs.wasNull() ? null : by);
        a.setTenNguoiTao(rs.getString("created_by_name"));
        a.setNgayTao(rs.getTimestamp("created_at"));
        a.setNgayPhanHoi(rs.getTimestamp("responded_at"));
        a.setGhiChuKhach(rs.getString("customer_note"));
        return a;
    }

    // lấy đề xuất của phiếu
    public List<PhatSinh> layTheoPhieu(int phieuId) {
        String sql = "SELECT ap.*, u.full_name AS created_by_name FROM repair_order_approvals ap "
                   + "LEFT JOIN users u ON ap.created_by = u.id WHERE ap.repair_order_id = ? ORDER BY ap.created_at DESC";
        List<PhatSinh> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // đếm đề xuất khách chưa duyệt
    public int demChoDuyet(int khachHangId) {
        String sql = "SELECT COUNT(*) FROM repair_order_approvals ap JOIN repair_orders ro ON ap.repair_order_id = ro.id "
                   + "WHERE ro.customer_id = ? AND ap.status = 'PENDING'";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, khachHangId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // thêm đề xuất
    public String themMoi(int phieuId, String tieuDe, String lyDo, BigDecimal chiPhi, int nguoiTao) throws SQLException {
        if (tieuDe == null || tieuDe.isBlank()) {
            return "Vui lòng nhập hạng mục phát sinh.";
        }
        if (chiPhi == null || chiPhi.signum() < 0) {
            return "Chi phí dự kiến không hợp lệ.";
        }
        String sql = "INSERT INTO repair_order_approvals (repair_order_id, title, reason, estimated_cost, created_by) "
                   + "SELECT ro.id, ?, ?, ?, ? FROM repair_orders ro WHERE ro.id = ? AND ro.status <> 'PAID'";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, tieuDe.trim());
        ps.setString(2, lyDo == null || lyDo.isBlank() ? null : lyDo.trim());
        ps.setBigDecimal(3, chiPhi);
        if (nguoiTao > 0) {
            ps.setInt(4, nguoiTao);
        } else {
            ps.setNull(4, Types.INTEGER);
        }
        ps.setInt(5, phieuId);
        return ps.executeUpdate() == 1 ? null : "Phiếu đã thanh toán, không thể thêm đề xuất phát sinh.";
    }

    // lưu kết quả khách đồng ý hoặc từ chối
    public String phanHoi(int phatSinhId, int khachHangId, boolean dongY, String ghiChu) throws SQLException {
        String sql = "UPDATE repair_order_approvals ap JOIN repair_orders ro ON ap.repair_order_id = ro.id "
                   + "SET ap.status = ?, ap.responded_at = CURRENT_TIMESTAMP, ap.customer_note = ? "
                   + "WHERE ap.id = ? AND ro.customer_id = ? AND ap.status = 'PENDING' AND ro.status <> 'PAID'";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, dongY ? "APPROVED" : "REJECTED");
        ps.setString(2, ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim());
        ps.setInt(3, phatSinhId);
        ps.setInt(4, khachHangId);
        return ps.executeUpdate() == 1 ? null : "Đề xuất không tồn tại hoặc đã được xử lý trước đó.";
    }
}
