package dal;

import model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;

public class RepairOrderDAO extends DBContext {

    private static final String BASE_SELECT =
            "SELECT ro.*, c.full_name AS customer_name, c.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model, ' (', v.manufacture_year, ')') AS vehicle_info, "
          + "m.full_name AS mechanic_name "
          + "FROM repair_orders ro "
          + "JOIN users c ON ro.customer_id = c.id "
          + "JOIN vehicles v ON ro.vehicle_id = v.id "
          + "LEFT JOIN users m ON ro.mechanic_id = m.id ";

    private RepairOrder mapRow(ResultSet rs) throws SQLException {
        RepairOrder ro = new RepairOrder();
        ro.setId(rs.getInt("id"));
        ro.setOrderCode(rs.getString("order_code"));
        int appId = rs.getInt("appointment_id");
        ro.setAppointmentId(rs.wasNull() ? null : appId);
        ro.setCustomerId(rs.getInt("customer_id"));
        ro.setCustomerName(rs.getString("customer_name"));
        ro.setCustomerPhone(rs.getString("customer_phone"));
        ro.setVehicleId(rs.getInt("vehicle_id"));
        ro.setLicensePlate(rs.getString("license_plate"));
        ro.setVehicleInfo(rs.getString("vehicle_info"));
        int mechId = rs.getInt("mechanic_id");
        ro.setMechanicId(rs.wasNull() ? null : mechId);
        ro.setMechanicName(rs.getString("mechanic_name"));
        ro.setDiagnosis(rs.getString("diagnosis"));
        ro.setStatus(rs.getString("status"));
        ro.setTotalServiceCost(rs.getBigDecimal("total_service_cost"));
        ro.setTotalPartCost(rs.getBigDecimal("total_part_cost"));
        ro.setTotalAmount(rs.getBigDecimal("total_amount"));
        ro.setReceivedAt(rs.getTimestamp("received_at"));
        ro.setCompletedAt(rs.getTimestamp("completed_at"));
        return ro;
    }

    public List<RepairOrder> getAll(String statusFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        boolean hasFilter = statusFilter != null && !statusFilter.isEmpty() && !"ALL".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append(" WHERE ro.status = ? ");
        }
        sql.append(" ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC");

        List<RepairOrder> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            if (hasFilter) {
                ps.setString(1, statusFilter);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<RepairOrder> getByMechanicId(int mechanicId) {
        String sql = BASE_SELECT + " WHERE ro.mechanic_id = ? "
                   + "ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC";
        List<RepairOrder> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, mechanicId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<RepairOrder> getByCustomerId(int customerId) {
        String sql = BASE_SELECT + " WHERE ro.customer_id = ? ORDER BY ro.received_at DESC";
        List<RepairOrder> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public RepairOrder getByIdWithDetails(int id) {
        String sql = BASE_SELECT + " WHERE ro.id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                RepairOrder ro = mapRow(rs);
                ro.setServices(getOrderServices(id));
                ro.setParts(getOrderParts(id));
                return ro;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public RepairOrder getByAppointmentId(int appointmentId) {
        String sql = BASE_SELECT + " WHERE ro.appointment_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, appointmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int countActiveOrders() {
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

    private List<RepairOrderService> getOrderServices(int orderId) {
        String sql = "SELECT ros.*, s.service_code, s.name AS service_name "
                   + "FROM repair_order_services ros JOIN services s ON ros.service_id = s.id "
                   + "WHERE ros.repair_order_id = ? ORDER BY ros.id ASC";
        List<RepairOrderService> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RepairOrderService item = new RepairOrderService();
                item.setId(rs.getInt("id"));
                item.setRepairOrderId(rs.getInt("repair_order_id"));
                item.setServiceId(rs.getInt("service_id"));
                item.setServiceCode(rs.getString("service_code"));
                item.setServiceName(rs.getString("service_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getBigDecimal("unit_price"));
                item.setSubtotal(rs.getBigDecimal("subtotal"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<RepairOrderPart> getOrderParts(int orderId) {
        String sql = "SELECT rop.*, p.part_code, p.name AS part_name, p.unit "
                   + "FROM repair_order_parts rop JOIN parts p ON rop.part_id = p.id "
                   + "WHERE rop.repair_order_id = ? ORDER BY rop.id ASC";
        List<RepairOrderPart> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RepairOrderPart item = new RepairOrderPart();
                item.setId(rs.getInt("id"));
                item.setRepairOrderId(rs.getInt("repair_order_id"));
                item.setPartId(rs.getInt("part_id"));
                item.setPartCode(rs.getString("part_code"));
                item.setPartName(rs.getString("part_name"));
                item.setUnit(rs.getString("unit"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getBigDecimal("unit_price"));
                item.setSubtotal(rs.getBigDecimal("subtotal"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int createOrder(RepairOrder ro, List<Service> initialServices) throws SQLException {
        String insertOrder = "INSERT INTO repair_orders (order_code, appointment_id, customer_id, vehicle_id, mechanic_id, diagnosis, status) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertSrv = "INSERT INTO repair_order_services (repair_order_id, service_id, quantity, unit_price, subtotal) "
                         + "VALUES (?, ?, 1, ?, ?)";
        String updateApp = "UPDATE appointments SET status = 'IN_PROGRESS' WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            int newOrderId = 0;
            PreparedStatement ps = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, ro.getOrderCode());
            if (ro.getAppointmentId() != null) {
                ps.setInt(2, ro.getAppointmentId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, ro.getCustomerId());
            ps.setInt(4, ro.getVehicleId());
            if (ro.getMechanicId() != null && ro.getMechanicId() > 0) {
                ps.setInt(5, ro.getMechanicId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setString(6, ro.getDiagnosis());
            ps.setString(7, ro.getStatus());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                newOrderId = keys.getInt(1);
                ro.setId(newOrderId);
            }

            if (initialServices != null && !initialServices.isEmpty()) {
                PreparedStatement psSrv = connection.prepareStatement(insertSrv);
                for (Service s : initialServices) {
                    psSrv.setInt(1, newOrderId);
                    psSrv.setInt(2, s.getId());
                    psSrv.setBigDecimal(3, s.getPrice());
                    psSrv.setBigDecimal(4, s.getPrice());
                    psSrv.addBatch();
                }
                psSrv.executeBatch();
            }

            if (ro.getAppointmentId() != null) {
                PreparedStatement psApp = connection.prepareStatement(updateApp);
                psApp.setInt(1, ro.getAppointmentId());
                psApp.executeUpdate();
            }

            recalculateTotals(newOrderId);
            connection.commit();
            return newOrderId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public int createFromAppointment(int appointmentId, Integer mechanicId) throws SQLException {
        RepairOrder existing = getByAppointmentId(appointmentId);
        if (existing != null) {
            return existing.getId();
        }
        Appointment a = new AppointmentDAO().getById(appointmentId);
        if (a == null) {
            throw new IllegalArgumentException("Không tìm thấy lịch hẹn.");
        }
        RepairOrder ro = new RepairOrder();
        ro.setOrderCode(generateCode("RO"));
        ro.setAppointmentId(a.getId());
        ro.setCustomerId(a.getCustomerId());
        ro.setVehicleId(a.getVehicleId());
        ro.setMechanicId(mechanicId);
        ro.setDiagnosis(a.getNotes() != null && !a.getNotes().isEmpty()
                ? "Ghi chú từ lịch hẹn: " + a.getNotes()
                : "Tiếp nhận xe theo lịch hẹn.");
        ro.setStatus("RECEIVED");
        return createOrder(ro, a.getServices());
    }

    public int createWalkInOrder(int vehicleId, Integer mechanicId, String diagnosis) throws SQLException {
        Vehicle v = new VehicleDAO().getById(vehicleId);
        if (v == null) {
            throw new IllegalArgumentException("Không tìm thấy xe trong hệ thống.");
        }
        RepairOrder ro = new RepairOrder();
        ro.setOrderCode(generateCode("RO"));
        ro.setAppointmentId(null);
        ro.setCustomerId(v.getCustomerId());
        ro.setVehicleId(v.getId());
        ro.setMechanicId(mechanicId);
        ro.setDiagnosis(diagnosis != null ? diagnosis.trim() : "Tiếp nhận sửa chữa trực tiếp tại gara.");
        ro.setStatus("RECEIVED");
        return createOrder(ro, null);
    }

    public String updateProgress(int orderId, Integer mechanicId, String diagnosis, String status) throws SQLException {
        RepairOrder ro = getByIdWithDetails(orderId);
        if (ro == null) {
            return "Không tìm thấy phiếu sửa chữa.";
        }
        if ("PAID".equals(ro.getStatus())) {
            return "Phiếu sửa chữa đã thanh toán, không thể chỉnh sửa.";
        }
        // PAID chi duoc dat khi lap hoa don, khong cho dat qua form cap nhat tien do
        if (status == null || !java.util.Set.of("RECEIVED", "DIAGNOSING", "REPAIRING", "COMPLETED").contains(status)) {
            return "Trạng thái phiếu không hợp lệ.";
        }
        String sql = "UPDATE repair_orders SET mechanic_id = COALESCE(?, mechanic_id), diagnosis = ?, status = ?, "
                   + "completed_at = CASE WHEN ? = 'COMPLETED' AND completed_at IS NULL THEN CURRENT_TIMESTAMP ELSE completed_at END "
                   + "WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        if (mechanicId != null && mechanicId > 0) {
            ps.setInt(1, mechanicId);
        } else {
            ps.setNull(1, Types.INTEGER);
        }
        ps.setString(2, diagnosis);
        ps.setString(3, status);
        ps.setString(4, status);
        ps.setInt(5, orderId);
        ps.executeUpdate();
        // Dong bo trang thai lich hen cua khach theo tien do phieu (truoc day khach van thay "Dang sua")
        String syncApp = "UPDATE appointments SET status = ? WHERE id = (SELECT appointment_id FROM repair_orders WHERE id = ?) "
                       + "AND status <> 'CANCELLED'";
        PreparedStatement ps2 = connection.prepareStatement(syncApp);
        ps2.setString(1, "COMPLETED".equals(status) ? "COMPLETED" : "IN_PROGRESS");
        ps2.setInt(2, orderId);
        ps2.executeUpdate();
        return null;
    }

    public String addService(int orderId, int serviceId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return "Số lượng dịch vụ phải lớn hơn 0.";
        }
        RepairOrder ro = getByIdWithDetails(orderId);
        if (ro == null || "PAID".equals(ro.getStatus())) {
            return "Không thể thêm dịch vụ vào phiếu đã thanh toán.";
        }
        Service s = new ServiceDAO().getById(serviceId);
        if (s == null) {
            return "Dịch vụ không tồn tại.";
        }
        String sql = "INSERT INTO repair_order_services (repair_order_id, service_id, quantity, unit_price, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            BigDecimal subtotal = s.getPrice().multiply(BigDecimal.valueOf(quantity));
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderId);
            ps.setInt(2, serviceId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, s.getPrice());
            ps.setBigDecimal(5, subtotal);
            ps.executeUpdate();
            recalculateTotals(orderId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public String removeService(int orderServiceId, int orderId) throws SQLException {
        RepairOrder ro = getByIdWithDetails(orderId);
        if (ro == null || "PAID".equals(ro.getStatus())) {
            return "Không thể xóa dịch vụ của phiếu đã thanh toán.";
        }
        String sql = "DELETE FROM repair_order_services WHERE id = ? AND repair_order_id = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, orderServiceId);
            ps.setInt(2, orderId);
            ps.executeUpdate();
            recalculateTotals(orderId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public String addPart(int orderId, int partId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return "Số lượng phụ tùng phải lớn hơn 0.";
        }
        RepairOrder ro = getByIdWithDetails(orderId);
        if (ro == null || "PAID".equals(ro.getStatus())) {
            return "Không thể xuất phụ tùng cho phiếu đã thanh toán.";
        }
        Part p = new PartDAO().getById(partId);
        if (p == null) {
            return "Phụ tùng không tồn tại.";
        }
        if (p.getStockQuantity() < quantity) {
            return "Tồn kho không đủ! Phụ tùng \"" + p.getName() + "\" chỉ còn " + p.getStockQuantity() + " " + p.getUnit() + ".";
        }

        String deductStock = "UPDATE parts SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?";
        String insertPart = "INSERT INTO repair_order_parts (repair_order_id, part_id, quantity, unit_price, subtotal) "
                          + "VALUES (?, ?, ?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement psStock = connection.prepareStatement(deductStock);
            psStock.setInt(1, quantity);
            psStock.setInt(2, partId);
            psStock.setInt(3, quantity);
            if (psStock.executeUpdate() == 0) {
                connection.rollback();
                return "Không thể trừ kho phụ tùng, vui lòng thử lại.";
            }
            BigDecimal subtotal = p.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
            PreparedStatement ps = connection.prepareStatement(insertPart);
            ps.setInt(1, orderId);
            ps.setInt(2, partId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, p.getUnitPrice());
            ps.setBigDecimal(5, subtotal);
            ps.executeUpdate();
            recalculateTotals(orderId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public String removePart(int orderPartId, int orderId) throws SQLException {
        RepairOrder ro = getByIdWithDetails(orderId);
        if (ro == null || "PAID".equals(ro.getStatus())) {
            return "Không thể hoàn trả phụ tùng của phiếu đã thanh toán.";
        }
        String findPart = "SELECT part_id, quantity FROM repair_order_parts WHERE id = ? AND repair_order_id = ?";
        String deletePart = "DELETE FROM repair_order_parts WHERE id = ? AND repair_order_id = ?";
        String restoreStock = "UPDATE parts SET stock_quantity = stock_quantity + ? WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            int partId;
            int qty;
            PreparedStatement ps = connection.prepareStatement(findPart);
            ps.setInt(1, orderPartId);
            ps.setInt(2, orderId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                connection.rollback();
                return "Không tìm thấy phụ tùng trong phiếu.";
            }
            partId = rs.getInt("part_id");
            qty = rs.getInt("quantity");
            PreparedStatement ps2 = connection.prepareStatement(deletePart);
            ps2.setInt(1, orderPartId);
            ps2.setInt(2, orderId);
            ps2.executeUpdate();
            PreparedStatement ps3 = connection.prepareStatement(restoreStock);
            ps3.setInt(1, qty);
            ps3.setInt(2, partId);
            ps3.executeUpdate();
            recalculateTotals(orderId);
            connection.commit();
            return null;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void recalculateTotals(int orderId) throws SQLException {
        String sql = "UPDATE repair_orders ro SET "
                   + "total_service_cost = COALESCE((SELECT SUM(subtotal) FROM repair_order_services WHERE repair_order_id = ro.id), 0), "
                   + "total_part_cost    = COALESCE((SELECT SUM(subtotal) FROM repair_order_parts    WHERE repair_order_id = ro.id), 0), "
                   + "total_amount       = COALESCE((SELECT SUM(subtotal) FROM repair_order_services WHERE repair_order_id = ro.id), 0) "
                   + "                   + COALESCE((SELECT SUM(subtotal) FROM repair_order_parts    WHERE repair_order_id = ro.id), 0) "
                   + "WHERE ro.id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, orderId);
        ps.executeUpdate();
    }

    // =====================================================================
    // TIM KIEM + PHAN TRANG (LIMIT/OFFSET) CHO TRANG QUAN LY PHIEU SUA CHUA
    // =====================================================================
    private static final String ORDER_SEARCH_WHERE =
            " WHERE (? = 'ALL' OR ro.status = ?) "
          + " AND (? = '' OR ro.order_code LIKE ? OR c.full_name LIKE ? OR c.phone LIKE ? "
          + "      OR v.license_plate LIKE ? OR m.full_name LIKE ?) ";

    private int bindOrderSearch(PreparedStatement ps, String status, String keyword) throws SQLException {
        String st = (status == null || status.isEmpty()) ? "ALL" : status;
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        int i = 1;
        ps.setString(i++, st);
        ps.setString(i++, st);
        ps.setString(i++, kw);
        for (int k = 0; k < 5; k++) {
            ps.setString(i++, like);
        }
        return i;
    }

    public int countSearch(String status, String keyword) {
        String sql = "SELECT COUNT(*) FROM repair_orders ro "
                   + "JOIN users c ON ro.customer_id = c.id "
                   + "JOIN vehicles v ON ro.vehicle_id = v.id "
                   + "LEFT JOIN users m ON ro.mechanic_id = m.id " + ORDER_SEARCH_WHERE;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            bindOrderSearch(ps, status, keyword);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<RepairOrder> search(String status, String keyword, int offset, int limit) {
        String sql = BASE_SELECT + ORDER_SEARCH_WHERE
                   + " ORDER BY FIELD(ro.status, 'RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID'), ro.received_at DESC "
                   + " LIMIT ? OFFSET ?";
        List<RepairOrder> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            int i = bindOrderSearch(ps, status, keyword);
            ps.setInt(i++, limit);
            ps.setInt(i, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Thong ke so phieu sua chua (so luot xe) theo nhom dich vu - dung cho bieu do Dashboard. */
    public Map<String, Integer> countOrdersByServiceCategory() {
        String sql = "SELECT s.category, COUNT(DISTINCT ros.repair_order_id) AS total "
                   + "FROM repair_order_services ros JOIN services s ON ros.service_id = s.id "
                   + "GROUP BY s.category ORDER BY total DESC";
        Map<String, Integer> result = new LinkedHashMap<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.put(rs.getString("category"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /** Tim phieu theo ma (dung cho trang tra cuu QR), kem dich vu & phu tung. */
    public RepairOrder getByCode(String orderCode) {
        String sql = "SELECT id FROM repair_orders WHERE order_code = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, orderCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return getByIdWithDetails(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
