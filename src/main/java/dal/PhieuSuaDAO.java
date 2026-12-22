package dal;

import model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;

// xử lý phiếu sửa chữa
public class PhieuSuaDAO extends DBContext {

    private static final String CAU_LENH_CHUNG =
            "SELECT ro.*, c.full_name AS customer_name, c.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model, ' (', v.manufacture_year, ')') AS vehicle_info, "
          + "m.full_name AS mechanic_name "
          + "FROM repair_orders ro "
          + "JOIN users c ON ro.customer_id = c.id "
          + "JOIN vehicles v ON ro.vehicle_id = v.id "
          + "LEFT JOIN users m ON ro.mechanic_id = m.id ";

    // chuyển dòng dữ liệu thành đối tượng
    private PhieuSua taoDoiTuong(ResultSet rs) throws SQLException {
        PhieuSua ro = new PhieuSua();
        ro.setId(rs.getInt("id"));
        ro.setMaPhieu(rs.getString("order_code"));
        int lichHenId = rs.getInt("appointment_id");
        ro.setLichHenId(rs.wasNull() ? null : lichHenId);
        ro.setKhachHangId(rs.getInt("customer_id"));
        ro.setTenKhachHang(rs.getString("customer_name"));
        ro.setSdtKhachHang(rs.getString("customer_phone"));
        ro.setXeId(rs.getInt("vehicle_id"));
        ro.setBienSo(rs.getString("license_plate"));
        ro.setThongTinXe(rs.getString("vehicle_info"));
        int kyThuatVienId = rs.getInt("mechanic_id");
        ro.setKyThuatVienId(rs.wasNull() ? null : kyThuatVienId);
        ro.setTenKyThuatVien(rs.getString("mechanic_name"));
        ro.setChanDoan(rs.getString("diagnosis"));
        ro.setTrangThai(rs.getString("status"));
        ro.setTongTienCong(rs.getBigDecimal("total_service_cost"));
        ro.setTongTienPhuTung(rs.getBigDecimal("total_part_cost"));
        ro.setTongTien(rs.getBigDecimal("total_amount"));
        ro.setNgayTiepNhan(rs.getTimestamp("received_at"));
        ro.setNgayHoanThanh(rs.getTimestamp("completed_at"));
        return ro;
    }

    // lấy phiếu, lọc theo trạng thái
    public List<PhieuSua> layTatCa(String locTrangThai) {
        StringBuilder sql = new StringBuilder(CAU_LENH_CHUNG);
        boolean coLoc = locTrangThai != null && !locTrangThai.isEmpty() && !"ALL".equalsIgnoreCase(locTrangThai);
        if (coLoc) {
            sql.append(" WHERE ro.status = ? ");
        }
        sql.append(" ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC");

        List<PhieuSua> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            if (coLoc) {
                ps.setString(1, locTrangThai);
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

    // lấy phiếu của kỹ thuật viên
    public List<PhieuSua> layTheoKyThuatVien(int kyThuatVienId) {
        String sql = CAU_LENH_CHUNG + " WHERE ro.mechanic_id = ? "
                   + "ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC";
        List<PhieuSua> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, kyThuatVienId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                danhSach.add(taoDoiTuong(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy phiếu của khách
    public List<PhieuSua> layTheoKhachHang(int khachHangId) {
        String sql = CAU_LENH_CHUNG + " WHERE ro.customer_id = ? ORDER BY ro.received_at DESC";
        List<PhieuSua> danhSach = new ArrayList<>();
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

    // lấy phiếu kèm dịch vụ và phụ tùng
    public PhieuSua layChiTiet(int id) {
        String sql = CAU_LENH_CHUNG + " WHERE ro.id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                PhieuSua ro = taoDoiTuong(rs);
                ro.setDsDichVu(layDichVuCuaPhieu(id));
                ro.setDsPhuTung(layPhuTungCuaPhieu(id));
                return ro;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // lấy phiếu theo lịch hẹn
    public PhieuSua layTheoLichHen(int lichHenId) {
        String sql = CAU_LENH_CHUNG + " WHERE ro.appointment_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, lichHenId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return taoDoiTuong(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // đếm xe đang sửa
    public int demXeDangSua() {
        String sql = "SELECT COUNT(*) FROM repair_orders WHERE status IN ('RECEIVED', 'DIAGNOSING', 'REPAIRING')";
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

    // lấy dịch vụ trong phiếu
    private List<DichVuPhieu> layDichVuCuaPhieu(int phieuId) {
        String sql = "SELECT ros.*, s.service_code, s.name AS service_name "
                   + "FROM repair_order_services ros JOIN services s ON ros.service_id = s.id "
                   + "WHERE ros.repair_order_id = ? ORDER BY ros.id ASC";
        List<DichVuPhieu> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DichVuPhieu muc = new DichVuPhieu();
                muc.setId(rs.getInt("id"));
                muc.setPhieuSuaId(rs.getInt("repair_order_id"));
                muc.setDichVuId(rs.getInt("service_id"));
                muc.setMaDichVu(rs.getString("service_code"));
                muc.setTenDichVu(rs.getString("service_name"));
                muc.setSoLuong(rs.getInt("quantity"));
                muc.setDonGia(rs.getBigDecimal("unit_price"));
                muc.setThanhTien(rs.getBigDecimal("subtotal"));
                danhSach.add(muc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // lấy phụ tùng trong phiếu
    private List<PhuTungPhieu> layPhuTungCuaPhieu(int phieuId) {
        String sql = "SELECT rop.*, p.part_code, p.name AS part_name, p.unit "
                   + "FROM repair_order_parts rop JOIN parts p ON rop.part_id = p.id "
                   + "WHERE rop.repair_order_id = ? ORDER BY rop.id ASC";
        List<PhuTungPhieu> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                PhuTungPhieu muc = new PhuTungPhieu();
                muc.setId(rs.getInt("id"));
                muc.setPhieuSuaId(rs.getInt("repair_order_id"));
                muc.setPhuTungId(rs.getInt("part_id"));
                muc.setMaPhuTung(rs.getString("part_code"));
                muc.setTenPhuTung(rs.getString("part_name"));
                muc.setDonViTinh(rs.getString("unit"));
                muc.setSoLuong(rs.getInt("quantity"));
                muc.setDonGia(rs.getBigDecimal("unit_price"));
                muc.setThanhTien(rs.getBigDecimal("subtotal"));
                danhSach.add(muc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return danhSach;
    }

    // thêm phiếu sửa và dịch vụ ban đầu
    public int taoPhieu(PhieuSua ro, List<DichVu> dichVuBanDau) throws SQLException {
        String lenhThemPhieu = "INSERT INTO repair_orders (order_code, appointment_id, customer_id, vehicle_id, mechanic_id, diagnosis, status) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String lenhThemDichVu = "INSERT INTO repair_order_services (repair_order_id, service_id, quantity, unit_price, subtotal) "
                         + "VALUES (?, ?, 1, ?, ?)";
        String lenhSuaLich = "UPDATE appointments SET status = 'IN_PROGRESS' WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            int phieuId = 0;
            PreparedStatement ps = connection.prepareStatement(lenhThemPhieu, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, ro.getMaPhieu());
            if (ro.getLichHenId() != null) {
                ps.setInt(2, ro.getLichHenId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, ro.getKhachHangId());
            ps.setInt(4, ro.getXeId());
            if (ro.getKyThuatVienId() != null && ro.getKyThuatVienId() > 0) {
                ps.setInt(5, ro.getKyThuatVienId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setString(6, ro.getChanDoan());
            ps.setString(7, ro.getTrangThai());
            ps.executeUpdate();
            ResultSet dsKhoa = ps.getGeneratedKeys();
            if (dsKhoa.next()) {
                phieuId = dsKhoa.getInt(1);
                ro.setId(phieuId);
            }

            if (dichVuBanDau != null && !dichVuBanDau.isEmpty()) {
                PreparedStatement psSrv = connection.prepareStatement(lenhThemDichVu);
                for (DichVu s : dichVuBanDau) {
                    psSrv.setInt(1, phieuId);
                    psSrv.setInt(2, s.getId());
                    psSrv.setBigDecimal(3, s.getDonGia());
                    psSrv.setBigDecimal(4, s.getDonGia());
                    psSrv.addBatch();
                }
                psSrv.executeBatch();
            }

            if (ro.getLichHenId() != null) {
                PreparedStatement psApp = connection.prepareStatement(lenhSuaLich);
                psApp.setInt(1, ro.getLichHenId());
                psApp.executeUpdate();
            }

            tinhLaiTongTien(phieuId);
            connection.commit();
            return phieuId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // tạo phiếu từ lịch hẹn
    public int taoTuLichHen(int lichHenId, Integer kyThuatVienId) throws SQLException {
        PhieuSua daCo = layTheoLichHen(lichHenId);
        if (daCo != null) {
            return daCo.getId();
        }
        LichHen a = new LichHenDAO().layTheoId(lichHenId);
        if (a == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch hẹn.");
        }
        PhieuSua ro = new PhieuSua();
        ro.setMaPhieu(taoMa("RO"));
        ro.setLichHenId(a.getId());
        ro.setKhachHangId(a.getKhachHangId());
        ro.setXeId(a.getXeId());
        ro.setKyThuatVienId(kyThuatVienId);
        ro.setChanDoan(a.getGhiChu() != null && !a.getGhiChu().isEmpty()
                ? "Ghi chú từ lịch hẹn: " + a.getGhiChu()
                : "Tiếp nhận xe theo lịch hẹn.");
        ro.setTrangThai("RECEIVED");
        return taoPhieu(ro, a.getDsDichVu());
    }

    // tạo phiếu cho khách không đặt lịch
    public int taoPhieuTrucTiep(int xeId, Integer kyThuatVienId, String chanDoan) throws SQLException {
        Xe v = new XeDAO().layTheoId(xeId);
        if (v == null) {
            throw new IllegalArgumentException("Không tìm thấy xe trong hệ thống.");
        }
        PhieuSua ro = new PhieuSua();
        ro.setMaPhieu(taoMa("RO"));
        ro.setLichHenId(null);
        ro.setKhachHangId(v.getKhachHangId());
        ro.setXeId(v.getId());
        ro.setKyThuatVienId(kyThuatVienId);
        ro.setChanDoan(chanDoan != null ? chanDoan.trim() : "Tiếp nhận sửa chữa trực tiếp tại gara.");
        ro.setTrangThai("RECEIVED");
        return taoPhieu(ro, null);
    }

    // cập nhật trạng thái phiếu và lịch hẹn
    public String capNhatTienDo(int phieuId, Integer kyThuatVienId, String chanDoan, String trangThai) throws SQLException {
        PhieuSua ro = layChiTiet(phieuId);
        if (ro == null) {
            return "Không tìm thấy phiếu sửa chữa.";
        }
        if ("PAID".equals(ro.getTrangThai())) {
            return "Phiếu sửa chữa đã thanh toán, không thể chỉnh sửa.";
        }
        // PAID chỉ đặt khi xuất hóa đơn
        if (trangThai == null || !java.util.Set.of("RECEIVED", "DIAGNOSING", "REPAIRING", "COMPLETED").contains(trangThai)) {
            return "Trạng thái phiếu không hợp lệ.";
        }
        String sql = "UPDATE repair_orders SET mechanic_id = COALESCE(?, mechanic_id), diagnosis = ?, status = ?, "
                   + "completed_at = CASE WHEN ? = 'COMPLETED' AND completed_at IS NULL THEN CURRENT_TIMESTAMP ELSE completed_at END "
                   + "WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        if (kyThuatVienId != null && kyThuatVienId > 0) {
            ps.setInt(1, kyThuatVienId);
        } else {
            ps.setNull(1, Types.INTEGER);
        }
        ps.setString(2, chanDoan);
        ps.setString(3, trangThai);
        ps.setString(4, trangThai);
        ps.setInt(5, phieuId);
        ps.executeUpdate();
        // cập nhật luôn trạng thái lịch hẹn
        String lenhDongBo = "UPDATE appointments SET status = ? WHERE id = (SELECT appointment_id FROM repair_orders WHERE id = ?) "
                       + "AND status <> 'CANCELLED'";
        PreparedStatement ps2 = connection.prepareStatement(lenhDongBo);
        ps2.setString(1, "COMPLETED".equals(trangThai) ? "COMPLETED" : "IN_PROGRESS");
        ps2.setInt(2, phieuId);
        ps2.executeUpdate();
        return null;
    }

    // thêm dịch vụ vào phiếu
    public String themDichVu(int phieuId, int dichVuId, int soLuong) throws SQLException {
        if (soLuong <= 0) {
            return "Số lượng dịch vụ phải lớn hơn 0.";
        }
        PhieuSua ro = layChiTiet(phieuId);
        if (ro == null || "PAID".equals(ro.getTrangThai())) {
            return "Không thể thêm dịch vụ vào phiếu đã thanh toán.";
        }
        DichVu s = new DichVuDAO().layTheoId(dichVuId);
        if (s == null) {
            return "Dịch vụ không tồn tại.";
        }
        String sql = "INSERT INTO repair_order_services (repair_order_id, service_id, quantity, unit_price, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            BigDecimal thanhTien = s.getDonGia().multiply(BigDecimal.valueOf(soLuong));
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, phieuId);
            ps.setInt(2, dichVuId);
            ps.setInt(3, soLuong);
            ps.setBigDecimal(4, s.getDonGia());
            ps.setBigDecimal(5, thanhTien);
            ps.executeUpdate();
            tinhLaiTongTien(phieuId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // xóa dịch vụ khỏi phiếu
    public String xoaDichVu(int mucId, int phieuId) throws SQLException {
        PhieuSua ro = layChiTiet(phieuId);
        if (ro == null || "PAID".equals(ro.getTrangThai())) {
            return "Không thể xóa dịch vụ của phiếu đã thanh toán.";
        }
        String sql = "DELETE FROM repair_order_services WHERE id = ? AND repair_order_id = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, mucId);
            ps.setInt(2, phieuId);
            ps.executeUpdate();
            tinhLaiTongTien(phieuId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // thêm phụ tùng và trừ kho
    public String themPhuTung(int phieuId, int phuTungId, int soLuong) throws SQLException {
        if (soLuong <= 0) {
            return "Số lượng phụ tùng phải lớn hơn 0.";
        }
        PhieuSua ro = layChiTiet(phieuId);
        if (ro == null || "PAID".equals(ro.getTrangThai())) {
            return "Không thể xuất phụ tùng cho phiếu đã thanh toán.";
        }
        PhuTung p = new PhuTungDAO().layTheoId(phuTungId);
        if (p == null) {
            return "Phụ tùng không tồn tại.";
        }
        if (p.getSoLuongTon() < soLuong) {
            return "Tồn kho không đủ! Phụ tùng \"" + p.getTen() + "\" chỉ còn " + p.getSoLuongTon() + " " + p.getDonViTinh() + ".";
        }

        String lenhTruKho = "UPDATE parts SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?";
        String lenhThemPhuTung = "INSERT INTO repair_order_parts (repair_order_id, part_id, quantity, unit_price, subtotal) "
                          + "VALUES (?, ?, ?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement psStock = connection.prepareStatement(lenhTruKho);
            psStock.setInt(1, soLuong);
            psStock.setInt(2, phuTungId);
            psStock.setInt(3, soLuong);
            if (psStock.executeUpdate() == 0) {
                connection.rollback();
                return "Không thể trừ kho phụ tùng, vui lòng thử lại.";
            }
            BigDecimal thanhTien = p.getDonGia().multiply(BigDecimal.valueOf(soLuong));
            PreparedStatement ps = connection.prepareStatement(lenhThemPhuTung);
            ps.setInt(1, phieuId);
            ps.setInt(2, phuTungId);
            ps.setInt(3, soLuong);
            ps.setBigDecimal(4, p.getDonGia());
            ps.setBigDecimal(5, thanhTien);
            ps.executeUpdate();
            tinhLaiTongTien(phieuId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // xóa phụ tùng và trả lại kho
    public String xoaPhuTung(int mucId, int phieuId) throws SQLException {
        PhieuSua ro = layChiTiet(phieuId);
        if (ro == null || "PAID".equals(ro.getTrangThai())) {
            return "Không thể hoàn trả phụ tùng của phiếu đã thanh toán.";
        }
        String lenhTim = "SELECT part_id, quantity FROM repair_order_parts WHERE id = ? AND repair_order_id = ?";
        String lenhXoa = "DELETE FROM repair_order_parts WHERE id = ? AND repair_order_id = ?";
        String lenhTraKho = "UPDATE parts SET stock_quantity = stock_quantity + ? WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            int phuTungId;
            int soLuong;
            PreparedStatement ps = connection.prepareStatement(lenhTim);
            ps.setInt(1, mucId);
            ps.setInt(2, phieuId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                connection.rollback();
                return "Không tìm thấy phụ tùng trong phiếu.";
            }
            phuTungId = rs.getInt("part_id");
            soLuong = rs.getInt("quantity");
            PreparedStatement ps2 = connection.prepareStatement(lenhXoa);
            ps2.setInt(1, mucId);
            ps2.setInt(2, phieuId);
            ps2.executeUpdate();
            PreparedStatement ps3 = connection.prepareStatement(lenhTraKho);
            ps3.setInt(1, soLuong);
            ps3.setInt(2, phuTungId);
            ps3.executeUpdate();
            tinhLaiTongTien(phieuId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // tính lại tổng tiền phiếu
    private void tinhLaiTongTien(int phieuId) throws SQLException {
        String sql = "UPDATE repair_orders ro SET "
                   + "total_service_cost = COALESCE((SELECT SUM(subtotal) FROM repair_order_services WHERE repair_order_id = ro.id), 0), "
                   + "total_part_cost    = COALESCE((SELECT SUM(subtotal) FROM repair_order_parts    WHERE repair_order_id = ro.id), 0), "
                   + "total_amount       = COALESCE((SELECT SUM(subtotal) FROM repair_order_services WHERE repair_order_id = ro.id), 0) "
                   + "                   + COALESCE((SELECT SUM(subtotal) FROM repair_order_parts    WHERE repair_order_id = ro.id), 0) "
                   + "WHERE ro.id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, phieuId);
        ps.executeUpdate();
    }

    // tìm kiếm, phân trang
    private static final String DIEU_KIEN_TIM =
            " WHERE (? = 'ALL' OR ro.status = ?) "
          + " AND (? = '' OR ro.order_code LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ? "
          + "      OR v.license_plate LIKE ? OR m.full_name LIKE ?) ";

    // gán từ khóa vào câu lệnh tìm kiếm
    private int ganTuKhoa(PreparedStatement ps, String trangThai, String tuKhoa) throws SQLException {
        String st = (trangThai == null || trangThai.isEmpty()) ? "ALL" : trangThai;
        String tuKhoaTim = tuKhoa == null ? "" : tuKhoa.trim();
        String mauTim = "%" + tuKhoaTim + "%";
        int i = 1;
        ps.setString(i++, st);
        ps.setString(i++, st);
        ps.setString(i++, tuKhoaTim);
        for (int k = 0; k < 5; k++) {
            ps.setString(i++, mauTim);
        }
        return i;
    }

    // đếm phiếu tìm được
    public int demKetQua(String trangThai, String tuKhoa) {
        String sql = "SELECT COUNT(*) FROM repair_orders ro "
                   + "JOIN users c ON ro.customer_id = c.id "
                   + "JOIN vehicles v ON ro.vehicle_id = v.id "
                   + "LEFT JOIN users m ON ro.mechanic_id = m.id " + DIEU_KIEN_TIM;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ganTuKhoa(ps, trangThai, tuKhoa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // tìm phiếu theo trang
    public List<PhieuSua> timKiem(String trangThai, String tuKhoa, int viTri, int soLuong) {
        String sql = CAU_LENH_CHUNG + DIEU_KIEN_TIM
                   + " ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC "
                   + " LIMIT ? OFFSET ?";
        List<PhieuSua> danhSach = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            int i = ganTuKhoa(ps, trangThai, tuKhoa);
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

    // đếm phiếu theo nhóm dịch vụ
    public Map<String, Integer> demTheoNhomDichVu() {
        String sql = "SELECT s.category, COUNT(DISTINCT ros.repair_order_id) AS total "
                   + "FROM repair_order_services ros JOIN services s ON ros.service_id = s.id "
                   + "GROUP BY s.category ORDER BY total DESC";
        Map<String, Integer> ketQua = new LinkedHashMap<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ketQua.put(rs.getString("category"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    // lấy phiếu theo mã
    public PhieuSua layTheoMa(String maPhieu) {
        String sql = "SELECT id FROM repair_orders WHERE order_code = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, maPhieu);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return layChiTiet(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
