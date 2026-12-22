package dal;

import model.SoLieuThongKe;
import model.HoaDon;
import model.PhieuSua;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng hóa đơn
public class HoaDonDAO extends DBContext {

    private static final String CAU_LENH_CHUNG =
            "SELECT inv.*, ro.order_code, c.full_name AS customer_name, c.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model) AS vehicle_info, cr.full_name AS created_by_name "
          + "FROM invoices inv "
          + "JOIN repair_orders ro ON inv.repair_order_id = ro.id "
          + "JOIN users c ON ro.customer_id = c.id "
          + "JOIN vehicles v ON ro.vehicle_id = v.id "
          + "LEFT JOIN users cr ON inv.created_by = cr.id ";

    // chuyển dòng dữ liệu thành đối tượng
    private HoaDon taoDoiTuong(ResultSet rs) throws SQLException {
        HoaDon inv = new HoaDon();
        inv.setId(rs.getInt("id"));
        inv.setMaHoaDon(rs.getString("invoice_code"));
        inv.setPhieuSuaId(rs.getInt("repair_order_id"));
        inv.setMaPhieu(rs.getString("order_code"));
        inv.setTenKhachHang(rs.getString("customer_name"));
        inv.setSdtKhachHang(rs.getString("customer_phone"));
        inv.setBienSo(rs.getString("license_plate"));
        inv.setThongTinXe(rs.getString("vehicle_info"));
        inv.setPhuongThuc(rs.getString("payment_method"));
        inv.setTrangThaiThanhToan(rs.getString("payment_status"));
        inv.setGiamGia(rs.getBigDecimal("discount"));
        inv.setTongTien(rs.getBigDecimal("total_amount"));
        inv.setNgayThanhToan(rs.getTimestamp("paid_at"));
        int nguoiTaoId = rs.getInt("created_by");
        inv.setNguoiTao(rs.wasNull() ? null : nguoiTaoId);
        inv.setTenNguoiTao(rs.getString("created_by_name"));
        return inv;
    }

    // lấy tất cả hóa đơn
    public List<HoaDon> layTatCa() {
        String sql = CAU_LENH_CHUNG + " ORDER BY inv.paid_at DESC";
        List<HoaDon> danhSach = new ArrayList<>();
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

    // lấy hóa đơn theo id
    public HoaDon layTheoId(int id) {
        String sql = CAU_LENH_CHUNG + " WHERE inv.id = ?";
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

    // lấy hóa đơn của phiếu sửa
    public HoaDon layTheoPhieuSua(int phieuSuaId) {
        String sql = CAU_LENH_CHUNG + " WHERE inv.repair_order_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuSuaId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // doanh thu tháng này
    public BigDecimal getDoanhThuThang() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices "
                   + "WHERE payment_status = 'PAID' AND YEAR(paid_at) = YEAR(CURDATE()) AND MONTH(paid_at) = MONTH(CURDATE())";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    // tổng doanh thu
    public BigDecimal getTongDoanhThu() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE payment_status = 'PAID'";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    // tạo hóa đơn, chuyển phiếu sang đã thanh toán
    public int thanhToan(int phieuSuaId, String phuongThuc, BigDecimal giamGia, int nguoiLapId)
            throws SQLException {
        HoaDon daCo = layTheoPhieuSua(phieuSuaId);
        if (daCo != null) {
            return daCo.getId();
        }
        PhieuSua ro = new PhieuSuaDAO().layChiTiet(phieuSuaId);
        if (ro == null) {
            throw new IllegalArgumentException("Không tìm thấy phiếu sửa chữa.");
        }
        if (giamGia == null || giamGia.compareTo(BigDecimal.ZERO) < 0) {
            giamGia = BigDecimal.ZERO;
        }
        BigDecimal thanhTien = ro.getTongTien().subtract(giamGia);
        if (thanhTien.compareTo(BigDecimal.ZERO) < 0) {
            thanhTien = BigDecimal.ZERO;
        }

        String lenhThemHoaDon = "INSERT INTO invoices (invoice_code, repair_order_id, payment_method, payment_status, discount, total_amount, created_by) "
                         + "VALUES (?, ?, ?, 'PAID', ?, ?, ?)";
        String lenhSuaPhieu = "UPDATE repair_orders SET status = 'PAID', completed_at = COALESCE(completed_at, CURRENT_TIMESTAMP) WHERE id = ?";
        String lenhSuaLich = "UPDATE appointments a JOIN repair_orders ro ON ro.appointment_id = a.id "
                         + "SET a.status = 'COMPLETED' WHERE ro.id = ?";

        try {
            connection.setAutoCommit(false);

            int hoaDonId = 0;
            PreparedStatement ps = connection.prepareStatement(lenhThemHoaDon, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, taoMa("HD"));
            ps.setInt(2, phieuSuaId);
            ps.setString(3, phuongThuc != null ? phuongThuc : "CASH");
            ps.setBigDecimal(4, giamGia);
            ps.setBigDecimal(5, thanhTien);
            ps.setInt(6, nguoiLapId);
            ps.executeUpdate();
            ResultSet dsKhoa = ps.getGeneratedKeys();
            if (dsKhoa.next()) {
                hoaDonId = dsKhoa.getInt(1);
            }

            PreparedStatement ps2 = connection.prepareStatement(lenhSuaPhieu);
            ps2.setInt(1, phieuSuaId);
            ps2.executeUpdate();

            PreparedStatement ps3 = connection.prepareStatement(lenhSuaLich);
            ps3.setInt(1, phieuSuaId);
            ps3.executeUpdate();

            connection.commit();
            return hoaDonId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // số liệu tổng quan cho dashboard
    public SoLieuThongKe laySoLieu() throws SQLException {
        SoLieuThongKe soLieu = new SoLieuThongKe();
        soLieu.setSoLichChoDuyet(new LichHenDAO().demTheoTrangThai("PENDING"));
        soLieu.setSoXeDangSua(new PhieuSuaDAO().demXeDangSua());
        soLieu.setTongKhachHang(new TaiKhoanDAO().demTheoQuyen("CUSTOMER"));
        soLieu.setSoPhuTungSapHet(new PhuTungDAO().demSapHet());
        soLieu.setDoanhThuThang(getDoanhThuThang());
        soLieu.setTongDoanhThu(getTongDoanhThu());
        return soLieu;
    }

    // tìm kiếm, phân trang, thống kê
    private static final String DIEU_KIEN_TIM =
            " WHERE (? = '' OR inv.invoice_code LIKE ? OR ro.order_code LIKE ? OR c.full_name LIKE ? "
          + "      OR c.phone LIKE ? OR v.license_plate LIKE ?) ";

    // gán từ khóa vào câu lệnh tìm kiếm
    private int ganTuKhoa(PreparedStatement ps, String tuKhoa) throws SQLException {
        String tuKhoaTim = tuKhoa == null ? "" : tuKhoa.trim();
        String mauTim = "%" + tuKhoaTim + "%";
        int i = 1;
        ps.setString(i++, tuKhoaTim);
        for (int k = 0; k < 5; k++) {
            ps.setString(i++, mauTim);
        }
        return i;
    }

    // đếm hóa đơn tìm được
    public int demKetQua(String tuKhoa) {
        String sql = "SELECT COUNT(*) FROM invoices inv "
                   + "JOIN repair_orders ro ON inv.repair_order_id = ro.id "
                   + "JOIN users c ON ro.customer_id = c.id "
                   + "JOIN vehicles v ON ro.vehicle_id = v.id " + DIEU_KIEN_TIM;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ganTuKhoa(ps, tuKhoa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // tìm hóa đơn, limit = 0 là lấy hết
    public List<HoaDon> timKiem(String tuKhoa, int viTri, int soLuong) {
        String sql = CAU_LENH_CHUNG + DIEU_KIEN_TIM + " ORDER BY inv.paid_at DESC"
                   + (soLuong > 0 ? " LIMIT ? OFFSET ?" : "");
        List<HoaDon> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            int i = ganTuKhoa(ps, tuKhoa);
            if (soLuong > 0) {
                ps.setInt(i++, soLuong);
                ps.setInt(i, viTri);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // đếm tất cả hóa đơn
    public int demTatCa() throws SQLException {
        return demKetQua("");
    }

    // doanh thu các tháng gần nhất
    public Map<String, BigDecimal> layDoanhThuCacThang(int soThang) {
        Map<String, BigDecimal> ketQua = new LinkedHashMap<>();
        YearMonth thangNay = YearMonth.now();
        for (int k = soThang - 1; k >= 0; k--) {
            YearMonth ym = thangNay.minusMonths(k);
            ketQua.put(String.format("%02d/%d", ym.getMonthValue(), ym.getYear()), BigDecimal.ZERO);
        }
        String sql = "SELECT YEAR(paid_at) AS y, MONTH(paid_at) AS m, COALESCE(SUM(total_amount), 0) AS revenue "
                   + "FROM invoices WHERE payment_status = 'PAID' AND paid_at >= ? "
                   + "GROUP BY YEAR(paid_at), MONTH(paid_at)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setDate(1, java.sql.Date.valueOf(thangNay.minusMonths(soThang - 1L).atDay(1)));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String khoa = String.format("%02d/%d", rs.getInt("m"), rs.getInt("y"));
                if (ketQua.containsKey(khoa)) {
                    ketQua.put(khoa, rs.getBigDecimal("revenue"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }
}
