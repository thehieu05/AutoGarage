package dal;

import model.TaiKhoan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng người dùng
public class TaiKhoanDAO extends DBContext {

    // chuyển dòng dữ liệu thành đối tượng
    private TaiKhoan taoDoiTuong(ResultSet rs) throws SQLException {
        TaiKhoan u = new TaiKhoan();
        u.setId(rs.getInt("id"));
        u.setTenDangNhap(rs.getString("username"));
        u.setMatKhauMaHoa(rs.getString("password_hash"));
        u.setHoTen(rs.getString("full_name"));
        u.setSoDienThoai(rs.getString("phone"));
        u.setEmail(rs.getString("email"));
        u.setDiaChi(rs.getString("address"));
        u.setQuyen(rs.getString("role"));
        u.setHoatDong(rs.getBoolean("is_active"));
        u.setNgayTao(rs.getTimestamp("created_at"));
        return u;
    }

    // lấy tài khoản theo tên đăng nhập
    public TaiKhoan layTheoTenDangNhap(String tenDangNhap) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, tenDangNhap);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // lấy tài khoản theo id
    public TaiKhoan layTheoId(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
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

    // lấy tất cả tài khoản
    public List<TaiKhoan> layTatCa() {
        String sql = "SELECT * FROM users ORDER BY FIELD(role, 'ADMIN', 'MECHANIC', 'CUSTOMER'), created_at DESC";
        List<TaiKhoan> danhSach = new ArrayList<>();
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

    // lấy tài khoản theo quyền
    public List<TaiKhoan> layTheoQuyen(String quyen) {
        String sql = "SELECT * FROM users WHERE role = ? AND is_active = 1 ORDER BY full_name ASC";
        List<TaiKhoan> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, quyen);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // đếm tài khoản theo quyền
    public int demTheoQuyen(String quyen) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND is_active = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, quyen);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // thêm tài khoản
    public boolean them(TaiKhoan nguoiDung) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, phone, email, address, role, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, nguoiDung.getTenDangNhap());
        ps.setString(2, nguoiDung.getMatKhauMaHoa());
        ps.setString(3, nguoiDung.getHoTen());
        ps.setString(4, nguoiDung.getSoDienThoai());
        ps.setString(5, nguoiDung.getEmail());
        ps.setString(6, nguoiDung.getDiaChi());
        ps.setString(7, nguoiDung.getQuyen());
        ps.setBoolean(8, nguoiDung.isHoatDong());
        int soDong = ps.executeUpdate();
        if (soDong > 0) {
            ResultSet dsKhoa = ps.getGeneratedKeys();
            if (dsKhoa.next()) {
                nguoiDung.setId(dsKhoa.getInt(1));
            }
            return true;
        }
        return false;
    }

    // khóa hoặc mở tài khoản
    public boolean khoaMoTaiKhoan(int id, boolean hoatDong) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setBoolean(1, hoatDong);
        ps.setInt(2, id);
        return ps.executeUpdate() > 0;
    }

    // kiểm tra đăng nhập
    public TaiKhoan dangNhap(String tenDangNhap, String matKhauNhap) throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty() || matKhauNhap == null || matKhauNhap.isEmpty()) {
            return null;
        }
        TaiKhoan u = layTheoTenDangNhap(tenDangNhap.trim());
        if (u != null && u.isHoatDong() && dungMatKhau(matKhauNhap, u.getMatKhauMaHoa())) {
            return u;
        }
        return null;
    }

    // khách đăng ký tài khoản
    public String dangKyKhachHang(String tenDangNhap, String matKhau, String nhapLaiMatKhau,
                                   String hoTen, String soDienThoai, String email, String diaChi) throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().length() < 3) {
            return "Tên đăng nhập phải có ít nhất 3 ký tự.";
        }
        if (matKhau == null || matKhau.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (!matKhau.equals(nhapLaiMatKhau)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        if (hoTen == null || hoTen.trim().isEmpty() || soDienThoai == null || soDienThoai.trim().isEmpty()) {
            return "Vui lòng nhập đầy đủ họ tên và số điện thoại.";
        }
        if (layTheoTenDangNhap(tenDangNhap.trim()) != null) {
            return "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.";
        }

        TaiKhoan u = new TaiKhoan();
        u.setTenDangNhap(tenDangNhap.trim());
        u.setMatKhauMaHoa(maHoaMatKhau(matKhau));
        u.setHoTen(hoTen.trim());
        u.setSoDienThoai(soDienThoai.trim());
        u.setEmail(email != null ? email.trim() : "");
        u.setDiaChi(diaChi != null ? diaChi.trim() : "");
        u.setQuyen("CUSTOMER");
        u.setHoatDong(true);
        them(u);
        return null;
    }

    // admin tạo tài khoản
    public String quanTriTaoTaiKhoan(String tenDangNhap, String matKhau, String hoTen,
                                       String soDienThoai, String email, String diaChi, String quyen) throws SQLException {
        if (tenDangNhap == null || tenDangNhap.trim().length() < 3) {
            return "Tên đăng nhập phải có ít nhất 3 ký tự.";
        }
        if (matKhau == null || matKhau.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (layTheoTenDangNhap(tenDangNhap.trim()) != null) {
            return "Tên đăng nhập đã tồn tại.";
        }
        TaiKhoan u = new TaiKhoan();
        u.setTenDangNhap(tenDangNhap.trim());
        u.setMatKhauMaHoa(maHoaMatKhau(matKhau));
        u.setHoTen(hoTen.trim());
        u.setSoDienThoai(soDienThoai.trim());
        u.setEmail(email != null ? email.trim() : "");
        u.setDiaChi(diaChi != null ? diaChi.trim() : "");
        u.setQuyen(quyen);
        u.setHoatDong(true);
        them(u);
        return null;
    }
}
