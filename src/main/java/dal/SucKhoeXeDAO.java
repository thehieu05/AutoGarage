package dal;

import model.HangMucKiemTra;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// xử lý phiếu sức khỏe xe
public class SucKhoeXeDAO extends DBContext {

    // lấy các hạng mục kiểm tra của phiếu
    public List<HangMucKiemTra> layTheoPhieu(int phieuId) {
        Map<String, HangMucKiemTra> theoTen = new LinkedHashMap<>();
        for (String ten : HangMucKiemTra.HANG_MUC_MAC_DINH) {
            theoTen.put(ten, new HangMucKiemTra(ten, null, null));
        }
        String sql = "SELECT * FROM inspection_items WHERE repair_order_id = ? ORDER BY id";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                HangMucKiemTra it = new HangMucKiemTra(rs.getString("item_name"), rs.getString("status"), rs.getString("note"));
                it.setId(rs.getInt("id"));
                it.setPhieuSuaId(phieuId);
                theoTen.put(it.getTenHangMuc(), it);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>(theoTen.values());
    }

    // kiểm tra phiếu đã có kết quả chưa
    public boolean daKiemTra(int phieuId) {
        String sql = "SELECT 1 FROM inspection_items WHERE repair_order_id = ? LIMIT 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // lưu kết quả kiểm tra
    public void luuTatCa(int phieuId, List<HangMucKiemTra> dsMuc) throws SQLException {
        String sql = "INSERT INTO inspection_items (repair_order_id, item_name, status, note) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps = connection.prepareStatement(sql);
            for (HangMucKiemTra it : dsMuc) {
                ps.setInt(1, phieuId);
                ps.setString(2, it.getTenHangMuc());
                ps.setString(3, it.getTrangThai());
                ps.setString(4, it.getGhiChu() == null || it.getGhiChu().isBlank() ? null : it.getGhiChu().trim());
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
