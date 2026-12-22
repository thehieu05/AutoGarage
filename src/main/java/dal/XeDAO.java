package dal;

import model.Xe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng xe
public class XeDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private Xe taoDoiTuong(ResultSet rs) throws SQLException {
        Xe v = new Xe();
        v.setId(rs.getInt("id"));
        v.setKhachHangId(rs.getInt("customer_id"));
        v.setBienSo(rs.getString("license_plate"));
        v.setHangXe(rs.getString("brand"));
        v.setDongXe(rs.getString("model"));
        v.setNamSanXuat(rs.getInt("manufacture_year"));
        v.setMauSac(rs.getString("color"));
        v.setSoKm(rs.getInt("mileage"));
        v.setNgayTao(rs.getTimestamp("created_at"));
        try {
            v.setTenKhachHang(rs.getString("customer_name"));
        } catch (SQLException boQua) {
        }
        return v;
    }

    // lấy xe của khách
    public List<Xe> layTheoKhachHang(int khachHangId) {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "WHERE v.customer_id = ? ORDER BY v.created_at DESC";
        List<Xe> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, khachHangId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy tất cả xe
    public List<Xe> layTatCa() {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "ORDER BY v.created_at DESC";
        List<Xe> danhSach = new ArrayList<>();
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

    // lấy xe theo id
    public Xe layTheoId(int id) {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "WHERE v.id = ?";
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

    // lấy xe theo biển số
    public Xe layTheoBienSo(String bienSo) {
        String sql = "SELECT * FROM vehicles WHERE UPPER(license_plate) = UPPER(?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, bienSo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // thêm xe
    public boolean them(Xe v) throws SQLException {
        String sql = "INSERT INTO vehicles (customer_id, license_plate, brand, model, manufacture_year, color, mileage) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, v.getKhachHangId());
        ps.setString(2, v.getBienSo().toUpperCase().trim());
        ps.setString(3, v.getHangXe());
        ps.setString(4, v.getDongXe());
        ps.setInt(5, v.getNamSanXuat());
        ps.setString(6, v.getMauSac());
        ps.setInt(7, v.getSoKm());
        int soDong = ps.executeUpdate();
        if (soDong > 0) {
            ResultSet dsKhoa = ps.getGeneratedKeys();
            if (dsKhoa.next()) {
                v.setId(dsKhoa.getInt(1));
            }
            return true;
        }
        return false;
    }

    // sửa thông tin xe
    public boolean sua(Xe v) throws SQLException {
        String sql = "UPDATE vehicles SET license_plate = ?, brand = ?, model = ?, manufacture_year = ?, color = ?, mileage = ? "
                   + "WHERE id = ? AND customer_id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, v.getBienSo().toUpperCase().trim());
        ps.setString(2, v.getHangXe());
        ps.setString(3, v.getDongXe());
        ps.setInt(4, v.getNamSanXuat());
        ps.setString(5, v.getMauSac());
        ps.setInt(6, v.getSoKm());
        ps.setInt(7, v.getId());
        ps.setInt(8, v.getKhachHangId());
        return ps.executeUpdate() > 0;
    }

    // xóa xe
    public boolean xoa(int id, int khachHangId) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE id = ? AND customer_id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setInt(2, khachHangId);
        return ps.executeUpdate() > 0;
    }

    // kiểm tra dữ liệu rồi thêm xe
    public String themXe(Xe v) throws SQLException {
        if (v.getBienSo() == null || v.getBienSo().trim().isEmpty()) {
            return "Vui lòng nhập biển số xe.";
        }
        if (v.getHangXe() == null || v.getHangXe().trim().isEmpty() || v.getDongXe() == null || v.getDongXe().trim().isEmpty()) {
            return "Vui lòng nhập đầy đủ hãng xe và dòng xe.";
        }
        if (v.getNamSanXuat() < 1980 || v.getNamSanXuat() > 2030) {
            return "Năm sản xuất không hợp lệ.";
        }
        if (layTheoBienSo(v.getBienSo().trim()) != null) {
            return "Biển số xe " + v.getBienSo().toUpperCase() + " đã tồn tại trong hệ thống.";
        }
        them(v);
        return null;
    }

    // kiểm tra biển số rồi sửa xe
    public String suaXe(Xe v) throws SQLException {
        Xe daCo = layTheoBienSo(v.getBienSo().trim());
        if (daCo != null && daCo.getId() != v.getId()) {
            return "Biển số xe đã thuộc về một xe khác.";
        }
        sua(v);
        return null;
    }
}
