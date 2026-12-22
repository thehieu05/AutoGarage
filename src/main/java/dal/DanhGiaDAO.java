package dal;

import model.DiemKyThuatVien;
import model.DanhGia;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// xử lý đánh giá của khách
public class DanhGiaDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private DanhGia taoDoiTuong(ResultSet rs) throws SQLException {
        DanhGia r = new DanhGia();
        r.setId(rs.getInt("id"));
        r.setPhieuSuaId(rs.getInt("repair_order_id"));
        r.setKhachHangId(rs.getInt("customer_id"));
        r.setSoSao(rs.getInt("rating"));
        r.setNhanXet(rs.getString("comment"));
        r.setNgayTao(rs.getTimestamp("created_at"));
        r.setTenKhachHang(rs.getString("customer_name"));
        r.setMaPhieu(rs.getString("order_code"));
        return r;
    }

    private static final String CAU_LENH = "SELECT rv.*, u.full_name AS customer_name, ro.order_code FROM reviews rv "
            + "JOIN users u ON rv.customer_id = u.id JOIN repair_orders ro ON rv.repair_order_id = ro.id ";

    // lấy đánh giá của phiếu
    public DanhGia layTheoPhieu(int phieuId) {
        try {
            PreparedStatement ps = connection.prepareStatement(CAU_LENH + "WHERE rv.repair_order_id = ?");
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // lấy đánh giá mới nhất
    public List<DanhGia> layMoiNhat(int soLuong) {
        List<DanhGia> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(CAU_LENH + "ORDER BY rv.created_at DESC LIMIT ?");
            ps.setInt(1, soLuong);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // thêm đánh giá, mỗi phiếu 1 lần
    public String themMoi(int phieuId, int khachHangId, int soSao, String nhanXet) throws SQLException {
        if (soSao < 1 || soSao > 5) {
            return "Vui lòng chọn từ 1 đến 5 sao.";
        }
        String sql = "INSERT INTO reviews (repair_order_id, customer_id, rating, comment) "
                   + "SELECT ro.id, ro.customer_id, ?, ? FROM repair_orders ro "
                   + "WHERE ro.id = ? AND ro.customer_id = ? AND ro.status = 'PAID' "
                   + "AND NOT EXISTS (SELECT 1 FROM reviews r WHERE r.repair_order_id = ro.id)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, soSao);
        ps.setString(2, nhanXet == null || nhanXet.isBlank() ? null : nhanXet.trim());
        ps.setInt(3, phieuId);
        ps.setInt(4, khachHangId);
        return ps.executeUpdate() == 1 ? null : "Phiếu này chưa thanh toán hoặc đã được đánh giá.";
    }

    // điểm trung bình từng kỹ thuật viên
    public List<DiemKyThuatVien> layDiemKyThuatVien() {
        String sql = "SELECT m.id, m.full_name, COALESCE(AVG(rv.rating), 0) AS avg_rating, COUNT(rv.id) AS cnt "
                   + "FROM users m LEFT JOIN repair_orders ro ON ro.mechanic_id = m.id "
                   + "LEFT JOIN reviews rv ON rv.repair_order_id = ro.id "
                   + "WHERE m.role = 'MECHANIC' GROUP BY m.id, m.full_name ORDER BY avg_rating DESC, cnt DESC";
        List<DiemKyThuatVien> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DiemKyThuatVien mr = new DiemKyThuatVien();
                mr.setKyThuatVienId(rs.getInt("id"));
                mr.setTenKyThuatVien(rs.getString("full_name"));
                mr.setDiemTrungBinh(Math.round(rs.getDouble("avg_rating") * 10) / 10.0);
                mr.setSoDanhGia(rs.getInt("cnt"));
                danhSach.add(mr);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // điểm trung bình và số lượt đánh giá
    public double[] layDiemChung() {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT COALESCE(AVG(rating), 0), COUNT(*) FROM reviews");
            ResultSet rs = ps.executeQuery();
            rs.next();
            return new double[]{Math.round(rs.getDouble(1) * 10) / 10.0, rs.getInt(2)};
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new double[]{0, 0};
    }
}
