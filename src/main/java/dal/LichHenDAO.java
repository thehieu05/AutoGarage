package dal;

import model.LichHen;
import model.DichVu;
import model.Xe;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// xử lý bảng lịch hẹn
public class LichHenDAO extends DBContext {

    public static final int SO_XE_TOI_DA = 3;

    private static final String CAU_LENH_CHUNG =
            "SELECT a.*, u.full_name AS customer_name, u.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model, ' (', v.manufacture_year, ')') AS vehicle_info, "
          + "ro.id AS order_id, ro.status AS order_status "
          + "FROM appointments a "
          + "JOIN users u ON a.customer_id = u.id "
          + "JOIN vehicles v ON a.vehicle_id = v.id "
          + "LEFT JOIN repair_orders ro ON ro.appointment_id = a.id ";

    // chuyển dòng dữ liệu thành đối tượng
    private LichHen taoDoiTuong(ResultSet rs) throws SQLException {
        LichHen a = new LichHen();
        a.setId(rs.getInt("id"));
        a.setMaLichHen(rs.getString("appointment_code"));
        a.setKhachHangId(rs.getInt("customer_id"));
        a.setTenKhachHang(rs.getString("customer_name"));
        a.setSdtKhachHang(rs.getString("customer_phone"));
        a.setXeId(rs.getInt("vehicle_id"));
        a.setBienSo(rs.getString("license_plate"));
        a.setThongTinXe(rs.getString("vehicle_info"));
        a.setNgayHen(rs.getDate("appointment_date"));
        a.setKhungGio(rs.getString("time_slot"));
        a.setGhiChu(rs.getString("notes"));
        a.setTrangThai(rs.getString("status"));
        a.setNgayTao(rs.getTimestamp("created_at"));
        int phieuId = rs.getInt("order_id");
        if (!rs.wasNull()) {
            a.setPhieuId(phieuId);
            a.setTrangThaiPhieu(rs.getString("order_status"));
        }
        return a;
    }

    // lấy dịch vụ của lịch hẹn
    public List<DichVu> layDichVuCuaLichHen(int lichHenId) {
        String sql = "SELECT s.* FROM appointment_services aps "
                   + "JOIN services s ON aps.service_id = s.id "
                   + "WHERE aps.appointment_id = ?";
        List<DichVu> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, lichHenId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DichVu s = new DichVu();
                s.setId(rs.getInt("id"));
                s.setMaDichVu(rs.getString("service_code"));
                s.setTen(rs.getString("name"));
                s.setNhom(rs.getString("category"));
                s.setDonGia(rs.getBigDecimal("price"));
                s.setThoiGianDuKien(rs.getInt("estimated_minutes"));
                danhSach.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy lịch hẹn, lọc theo trạng thái
    public List<LichHen> layTatCa(String locTrangThai) {
        StringBuilder sql = new StringBuilder(CAU_LENH_CHUNG);
        boolean coLoc = locTrangThai != null && !locTrangThai.isEmpty() && !"ALL".equalsIgnoreCase(locTrangThai);
        if (coLoc) {
            sql.append(" WHERE a.status = ? ");
        }
        sql.append(" ORDER BY FIELD(a.status, 'PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'), "
                 + "a.appointment_date ASC, a.time_slot ASC");

        List<LichHen> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            if (coLoc) {
                ps.setString(1, locTrangThai);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LichHen a = taoDoiTuong(rs);
                a.setDsDichVu(layDichVuCuaLichHen(a.getId()));
                danhSach.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy lịch hẹn của khách
    public List<LichHen> layTheoKhachHang(int khachHangId) {
        String sql = CAU_LENH_CHUNG + " WHERE a.customer_id = ? ORDER BY a.created_at DESC";
        List<LichHen> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, khachHangId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LichHen a = taoDoiTuong(rs);
                a.setDsDichVu(layDichVuCuaLichHen(a.getId()));
                danhSach.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy lịch hẹn theo id
    public LichHen layTheoId(int id) {
        String sql = CAU_LENH_CHUNG + " WHERE a.id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                LichHen a = taoDoiTuong(rs);
                a.setDsDichVu(layDichVuCuaLichHen(a.getId()));
                return a;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // đếm số xe đã đặt trong khung giờ
    public int demTrongKhungGio(Date date, String khungGio) {
        String sql = "SELECT COUNT(*) FROM appointments "
                   + "WHERE appointment_date = ? AND time_slot = ? AND status NOT IN ('CANCELLED', 'COMPLETED')";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setDate(1, date);
            ps.setString(2, khungGio);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // đếm lịch hẹn theo trạng thái
    public int demTheoTrangThai(String trangThai) {
        String sql = "SELECT COUNT(*) FROM appointments WHERE status = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // thêm lịch hẹn và dịch vụ đi kèm
    public boolean them(LichHen a, List<Integer> dsDichVuId) throws SQLException {
        String lenhThemLich = "INSERT INTO appointments (appointment_code, customer_id, vehicle_id, appointment_date, time_slot, notes, status) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String lenhThemDichVu = "INSERT INTO appointment_services (appointment_id, service_id) VALUES (?, ?)";

        try {
            connection.setAutoCommit(false);

            PreparedStatement ps = connection.prepareStatement(lenhThemLich, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, a.getMaLichHen());
            ps.setInt(2, a.getKhachHangId());
            ps.setInt(3, a.getXeId());
            ps.setDate(4, a.getNgayHen());
            ps.setString(5, a.getKhungGio());
            ps.setString(6, a.getGhiChu());
            ps.setString(7, a.getTrangThai());
            ps.executeUpdate();
            ResultSet dsKhoa = ps.getGeneratedKeys();
            if (dsKhoa.next()) {
                a.setId(dsKhoa.getInt(1));
            }

            if (dsDichVuId != null && !dsDichVuId.isEmpty()) {
                PreparedStatement psSrv = connection.prepareStatement(lenhThemDichVu);
                for (Integer sid : dsDichVuId) {
                    psSrv.setInt(1, a.getId());
                    psSrv.setInt(2, sid);
                    psSrv.addBatch();
                }
                psSrv.executeBatch();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // đổi trạng thái lịch hẹn
    public boolean doiTrangThai(int id, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, trangThaiMoi);
        ps.setInt(2, id);
        return ps.executeUpdate() > 0;
    }

    // kiểm tra dữ liệu rồi đặt lịch
    public String datLich(int khachHangId, int xeId, Date ngayHen,
                                  String khungGio, String ghiChu, List<Integer> dsDichVuId) throws SQLException {
        Xe v = new XeDAO().layTheoId(xeId);
        if (v == null || v.getKhachHangId() != khachHangId) {
            return "Xe được chọn không hợp lệ hoặc không thuộc quyền sở hữu của bạn.";
        }
        if (ngayHen == null || ngayHen.toLocalDate().isBefore(LocalDate.now())) {
            return "Ngày hẹn không thể nằm trong quá khứ.";
        }
        if (khungGio == null || khungGio.trim().isEmpty()) {
            return "Vui lòng chọn khung giờ hẹn.";
        }
        if (dsDichVuId == null || dsDichVuId.isEmpty()) {
            return "Vui lòng chọn ít nhất một dịch vụ cần thực hiện.";
        }

        int soXeDaDat = demTrongKhungGio(ngayHen, khungGio);
        if (soXeDaDat >= SO_XE_TOI_DA) {
            return "Khung giờ " + khungGio + " ngày " + ngayHen + " đã kín lịch (tối đa "
                    + SO_XE_TOI_DA + " xe). Vui lòng chọn khung giờ khác.";
        }

        LichHen a = new LichHen();
        a.setMaLichHen(taoMa("LH"));
        a.setKhachHangId(khachHangId);
        a.setXeId(xeId);
        a.setNgayHen(ngayHen);
        a.setKhungGio(khungGio);
        a.setGhiChu(ghiChu != null ? ghiChu.trim() : "");
        a.setTrangThai("PENDING");

        them(a, dsDichVuId);
        return null;
    }

    // khách hủy lịch hẹn
    public String khachHuyLich(int lichHenId, int khachHangId) throws SQLException {
        LichHen a = layTheoId(lichHenId);
        if (a == null || a.getKhachHangId() != khachHangId) {
            return "Không tìm thấy lịch hẹn.";
        }
        if (!"PENDING".equals(a.getTrangThai()) && !"CONFIRMED".equals(a.getTrangThai())) {
            return "Chỉ có thể hủy lịch hẹn khi chưa đưa xe vào xưởng sửa chữa.";
        }
        doiTrangThai(lichHenId, "CANCELLED");
        return null;
    }
}
