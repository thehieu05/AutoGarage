package dal;

import model.PhuTung;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng phụ tùng
public class PhuTungDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private PhuTung taoDoiTuong(ResultSet rs) throws SQLException {
        PhuTung p = new PhuTung();
        p.setId(rs.getInt("id"));
        p.setMaPhuTung(rs.getString("part_code"));
        p.setTen(rs.getString("name"));
        p.setHangXe(rs.getString("brand"));
        p.setDonViTinh(rs.getString("unit"));
        p.setDonGia(rs.getBigDecimal("unit_price"));
        p.setSoLuongTon(rs.getInt("stock_quantity"));
        p.setTonToiThieu(rs.getInt("min_stock"));
        p.setMoTa(rs.getString("description"));
        return p;
    }

    // lấy tất cả phụ tùng
    public List<PhuTung> layTatCa() {
        String sql = "SELECT * FROM parts ORDER BY part_code ASC";
        List<PhuTung> danhSach = new ArrayList<>();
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

    // lấy phụ tùng sắp hết
    public List<PhuTung> laySapHet() {
        String sql = "SELECT * FROM parts WHERE stock_quantity <= min_stock ORDER BY stock_quantity ASC";
        List<PhuTung> danhSach = new ArrayList<>();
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

    // đếm phụ tùng sắp hết
    public int demSapHet() {
        String sql = "SELECT COUNT(*) FROM parts WHERE stock_quantity <= min_stock";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // lấy phụ tùng theo id
    public PhuTung layTheoId(int id) {
        String sql = "SELECT * FROM parts WHERE id = ?";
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

    // thêm phụ tùng
    public boolean them(PhuTung p) throws SQLException {
        String sql = "INSERT INTO parts (part_code, name, brand, unit, unit_price, stock_quantity, min_stock, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, p.getMaPhuTung().toUpperCase().trim());
        ps.setString(2, p.getTen());
        ps.setString(3, p.getHangXe());
        ps.setString(4, p.getDonViTinh());
        ps.setBigDecimal(5, p.getDonGia());
        ps.setInt(6, p.getSoLuongTon());
        ps.setInt(7, p.getTonToiThieu());
        ps.setString(8, p.getMoTa());
        return ps.executeUpdate() > 0;
    }

    // sửa phụ tùng
    public boolean sua(PhuTung p) throws SQLException {
        String sql = "UPDATE parts SET part_code = ?, name = ?, brand = ?, unit = ?, unit_price = ?, "
                   + "stock_quantity = ?, min_stock = ?, description = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, p.getMaPhuTung().toUpperCase().trim());
        ps.setString(2, p.getTen());
        ps.setString(3, p.getHangXe());
        ps.setString(4, p.getDonViTinh());
        ps.setBigDecimal(5, p.getDonGia());
        ps.setInt(6, p.getSoLuongTon());
        ps.setInt(7, p.getTonToiThieu());
        ps.setString(8, p.getMoTa());
        ps.setInt(9, p.getId());
        return ps.executeUpdate() > 0;
    }

    // cộng, trừ số lượng tồn
    public boolean doiSoLuongTon(int phuTungId, int thayDoi) throws SQLException {
        String sql = "UPDATE parts SET stock_quantity = stock_quantity + ? WHERE id = ? AND (stock_quantity + ?) >= 0";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, thayDoi);
        ps.setInt(2, phuTungId);
        ps.setInt(3, thayDoi);
        return ps.executeUpdate() > 0;
    }

    // xóa phụ tùng
    public boolean xoa(int id) throws SQLException {
        String sql = "DELETE FROM parts WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    // kiểm tra dữ liệu rồi thêm hoặc sửa
    public String luuPhuTung(PhuTung p) throws SQLException {
        if (p.getMaPhuTung() == null || p.getMaPhuTung().trim().isEmpty()) {
            return "Mã phụ tùng không được để trống.";
        }
        if (p.getTen() == null || p.getTen().trim().isEmpty()) {
            return "Tên phụ tùng không được để trống.";
        }
        if (p.getDonGia() == null || p.getDonGia().compareTo(BigDecimal.ZERO) < 0) {
            return "Đơn giá phụ tùng không hợp lệ.";
        }
        if (p.getSoLuongTon() < 0) {
            return "Số lượng tồn kho không thể âm.";
        }
        if (p.getId() > 0) {
            sua(p);
        } else {
            them(p);
        }
        return null;
    }

    // nhập thêm hàng vào kho
    public String nhapKho(int phuTungId, int soLuong) throws SQLException {
        if (soLuong <= 0) {
            return "Số lượng nhập kho phải lớn hơn 0.";
        }
        doiSoLuongTon(phuTungId, soLuong);
        return null;
    }

    // tìm kiếm, phân trang
    private static final String DIEU_KIEN_TIM =
            " WHERE (? = '' OR part_code LIKE ? OR name LIKE ? OR brand LIKE ?) "
          + " AND (? = 0 OR stock_quantity <= min_stock) ";

    // gán từ khóa vào câu lệnh tìm kiếm
    private int ganTuKhoa(PreparedStatement ps, String tuKhoa, boolean chiSapHet) throws SQLException {
        String tuKhoaTim = tuKhoa == null ? "" : tuKhoa.trim();
        String mauTim = "%" + tuKhoaTim + "%";
        int i = 1;
        ps.setString(i++, tuKhoaTim);
        ps.setString(i++, mauTim);
        ps.setString(i++, mauTim);
        ps.setString(i++, mauTim);
        ps.setInt(i++, chiSapHet ? 1 : 0);
        return i;
    }

    // đếm phụ tùng tìm được
    public int demKetQua(String tuKhoa, boolean chiSapHet) {
        String sql = "SELECT COUNT(*) FROM parts" + DIEU_KIEN_TIM;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ganTuKhoa(ps, tuKhoa, chiSapHet);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // tìm phụ tùng theo trang
    public List<PhuTung> timKiem(String tuKhoa, boolean chiSapHet, int viTri, int soLuong) {
        String sql = "SELECT * FROM parts" + DIEU_KIEN_TIM + " ORDER BY part_code ASC LIMIT ? OFFSET ?";
        List<PhuTung> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            int i = ganTuKhoa(ps, tuKhoa, chiSapHet);
            ps.setInt(i++, soLuong);
            ps.setInt(i, viTri);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }
}
