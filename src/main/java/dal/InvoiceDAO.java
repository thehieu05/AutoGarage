package dal;

import model.DashboardStats;
import model.Invoice;
import model.RepairOrder;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO extends DBContext {

    private static final String BASE_SELECT =
            "SELECT inv.*, ro.order_code, c.full_name AS customer_name, c.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model) AS vehicle_info, cr.full_name AS created_by_name "
          + "FROM invoices inv "
          + "JOIN repair_orders ro ON inv.repair_order_id = ro.id "
          + "JOIN users c ON ro.customer_id = c.id "
          + "JOIN vehicles v ON ro.vehicle_id = v.id "
          + "LEFT JOIN users cr ON inv.created_by = cr.id ";

    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setInvoiceCode(rs.getString("invoice_code"));
        inv.setRepairOrderId(rs.getInt("repair_order_id"));
        inv.setOrderCode(rs.getString("order_code"));
        inv.setCustomerName(rs.getString("customer_name"));
        inv.setCustomerPhone(rs.getString("customer_phone"));
        inv.setLicensePlate(rs.getString("license_plate"));
        inv.setVehicleInfo(rs.getString("vehicle_info"));
        inv.setPaymentMethod(rs.getString("payment_method"));
        inv.setPaymentStatus(rs.getString("payment_status"));
        inv.setDiscount(rs.getBigDecimal("discount"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        inv.setPaidAt(rs.getTimestamp("paid_at"));
        int creatorId = rs.getInt("created_by");
        inv.setCreatedBy(rs.wasNull() ? null : creatorId);
        inv.setCreatedByName(rs.getString("created_by_name"));
        return inv;
    }

    public List<Invoice> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY inv.paid_at DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Invoice findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE inv.id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Invoice findByRepairOrderId(int repairOrderId) throws SQLException {
        String sql = BASE_SELECT + " WHERE inv.repair_order_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, repairOrderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public BigDecimal getMonthlyRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices "
                   + "WHERE payment_status = 'PAID' AND YEAR(paid_at) = YEAR(CURDATE()) AND MONTH(paid_at) = MONTH(CURDATE())";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public BigDecimal getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE payment_status = 'PAID'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public int payAndCreateInvoice(int repairOrderId, String paymentMethod, BigDecimal discount, int adminUserId)
            throws SQLException {
        Invoice existing = findByRepairOrderId(repairOrderId);
        if (existing != null) {
            return existing.getId();
        }
        RepairOrder ro = new RepairOrderDAO().findByIdWithDetails(repairOrderId);
        if (ro == null) {
            throw new IllegalArgumentException("Không tìm thấy phiếu sửa chữa.");
        }
        if (discount == null || discount.compareTo(BigDecimal.ZERO) < 0) {
            discount = BigDecimal.ZERO;
        }
        BigDecimal finalAmount = ro.getTotalAmount().subtract(discount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        String insertInv = "INSERT INTO invoices (invoice_code, repair_order_id, payment_method, payment_status, discount, total_amount, created_by) "
                         + "VALUES (?, ?, ?, 'PAID', ?, ?, ?)";
        String updateOrder = "UPDATE repair_orders SET status = 'PAID', completed_at = COALESCE(completed_at, CURRENT_TIMESTAMP) WHERE id = ?";
        String updateApp = "UPDATE appointments a JOIN repair_orders ro ON ro.appointment_id = a.id "
                         + "SET a.status = 'COMPLETED' WHERE ro.id = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            int invoiceId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertInv, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, generateCode("HD"));
                ps.setInt(2, repairOrderId);
                ps.setString(3, paymentMethod != null ? paymentMethod : "CASH");
                ps.setBigDecimal(4, discount);
                ps.setBigDecimal(5, finalAmount);
                ps.setInt(6, adminUserId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        invoiceId = keys.getInt(1);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(updateOrder)) {
                ps.setInt(1, repairOrderId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(updateApp)) {
                ps.setInt(1, repairOrderId);
                ps.executeUpdate();
            }

            conn.commit();
            return invoiceId;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        stats.setPendingAppointments(new AppointmentDAO().countByStatus("PENDING"));
        stats.setActiveRepairOrders(new RepairOrderDAO().countActiveOrders());
        stats.setTotalCustomers(new UserDAO().countByRole("CUSTOMER"));
        stats.setLowStockPartsCount(new PartDAO().countLowStock());
        stats.setMonthlyRevenue(getMonthlyRevenue());
        stats.setTotalRevenue(getTotalRevenue());
        return stats;
    }

    // =====================================================================
    // TIM KIEM + PHAN TRANG HOA DON, XUAT EXCEL, BAO CAO DOANH THU THEO THANG
    // =====================================================================
    private static final String INVOICE_SEARCH_WHERE =
            " WHERE (? = '' OR inv.invoice_code LIKE ? OR ro.order_code LIKE ? OR c.full_name LIKE ? "
          + "      OR c.phone LIKE ? OR v.license_plate LIKE ?) ";

    private int bindInvoiceSearch(PreparedStatement ps, String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        int i = 1;
        ps.setString(i++, kw);
        for (int k = 0; k < 5; k++) {
            ps.setString(i++, like);
        }
        return i;
    }

    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM invoices inv "
                   + "JOIN repair_orders ro ON inv.repair_order_id = ro.id "
                   + "JOIN users c ON ro.customer_id = c.id "
                   + "JOIN vehicles v ON ro.vehicle_id = v.id " + INVOICE_SEARCH_WHERE;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindInvoiceSearch(ps, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** limit <= 0 nghia la lay tat ca (dung khi xuat Excel). */
    public List<Invoice> search(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + INVOICE_SEARCH_WHERE + " ORDER BY inv.paid_at DESC"
                   + (limit > 0 ? " LIMIT ? OFFSET ?" : "");
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = bindInvoiceSearch(ps, keyword);
            if (limit > 0) {
                ps.setInt(i++, limit);
                ps.setInt(i, offset);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        return countSearch("");
    }

    /**
     * Doanh thu (hoa don da thanh toan) cua N thang gan nhat, ke ca thang khong co doanh thu (= 0).
     * Key: "MM/yyyy" theo thu tu tu cu den moi.
     */
    public Map<String, BigDecimal> getRevenueLastMonths(int months) throws SQLException {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        YearMonth now = YearMonth.now();
        for (int k = months - 1; k >= 0; k--) {
            YearMonth ym = now.minusMonths(k);
            result.put(String.format("%02d/%d", ym.getMonthValue(), ym.getYear()), BigDecimal.ZERO);
        }
        String sql = "SELECT YEAR(paid_at) AS y, MONTH(paid_at) AS m, COALESCE(SUM(total_amount), 0) AS revenue "
                   + "FROM invoices WHERE payment_status = 'PAID' AND paid_at >= ? "
                   + "GROUP BY YEAR(paid_at), MONTH(paid_at)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(now.minusMonths(months - 1L).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String key = String.format("%02d/%d", rs.getInt("m"), rs.getInt("y"));
                    if (result.containsKey(key)) {
                        result.put(key, rs.getBigDecimal("revenue"));
                    }
                }
            }
        }
        return result;
    }
}
