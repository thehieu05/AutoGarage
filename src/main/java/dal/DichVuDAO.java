package dal;

import model.DichVu;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng dịch vụ
public class DichVuDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private DichVu taoDoiTuong(ResultSet rs) throws SQLException {
        DichVu s = new DichVu();
        s.setId(rs.getInt("id"));
        s.setMaDichVu(rs.getString("service_code"));
        s.setTen(rs.getString("name"));
        s.setNhom(rs.getString("category"));
        s.setMoTa(rs.getString("description"));
        s.setDonGia(rs.getBigDecimal("price"));
        s.setThoiGianDuKien(rs.getInt("estimated_minutes"));
        s.setHoatDong(rs.getBoolean("is_active"));
        return s;
    }

    // lấy dịch vụ đang hoạt động
    public List<DichVu> layDangHoatDong() {
        String sql = "SELECT * FROM services WHERE is_active = 1 ORDER BY category, service_code";
        List<DichVu> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy tất cả dịch vụ
    public List<DichVu> layTatCa() {
        String sql = "SELECT * FROM services ORDER BY service_code ASC";
        List<DichVu> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy dịch vụ theo id
    public DichVu layTheoId(int id) {
        String sql = "SELECT * FROM services WHERE id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // thêm dịch vụ
    public boolean them(DichVu s) throws SQLException {
        String sql = "INSERT INTO services (service_code, name, category, description, price, estimated_minutes, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, s.getMaDichVu().toUpperCase().trim());
        ps.setString(2, s.getTen());
        ps.setString(3, s.getNhom());
        ps.setString(4, s.getMoTa());
        ps.setBigDecimal(5, s.getDonGia());
        ps.setInt(6, s.getThoiGianDuKien());
        ps.setBoolean(7, s.isHoatDong());
        return ps.executeUpdate() > 0;
    }

    // sửa dịch vụ
    public boolean sua(DichVu s) throws SQLException {
        String sql = "UPDATE services SET service_code = ?, name = ?, category = ?, description = ?, "
                   + "price = ?, estimated_minutes = ?, is_active = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, s.getMaDichVu().toUpperCase().trim());
        ps.setString(2, s.getTen());
        ps.setString(3, s.getNhom());
        ps.setString(4, s.getMoTa());
        ps.setBigDecimal(5, s.getDonGia());
        ps.setInt(6, s.getThoiGianDuKien());
        ps.setBoolean(7, s.isHoatDong());
        ps.setInt(8, s.getId());
        return ps.executeUpdate() > 0;
    }

    // xóa dịch vụ
    public boolean xoa(int id) throws SQLException {
        String sql = "DELETE FROM services WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    // kiểm tra dữ liệu rồi thêm hoặc sửa
    public String luuDichVu(DichVu s) throws SQLException {
        if (s.getMaDichVu() == null || s.getMaDichVu().trim().isEmpty()) {
            return "Mã dịch vụ không được để trống.";
        }
        if (s.getTen() == null || s.getTen().trim().isEmpty()) {
            return "Tên dịch vụ không được để trống.";
        }
        if (s.getDonGia() == null || s.getDonGia().compareTo(BigDecimal.ZERO) < 0) {
            return "Đơn giá phải lớn hơn hoặc bằng 0.";
        }
        if (s.getId() > 0) {
            sua(s);
        } else {
            them(s);
        }
        return null;
    }
}
