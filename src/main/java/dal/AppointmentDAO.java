package dal;

import model.Appointment;
import model.Service;
import model.Vehicle;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO extends DBContext {

    public static final int MAX_BOOKINGS_PER_SLOT = 3;

    private static final String BASE_SELECT =
            "SELECT a.*, u.full_name AS customer_name, u.phone AS customer_phone, "
          + "v.license_plate, CONCAT(v.brand, ' ', v.model, ' (', v.manufacture_year, ')') AS vehicle_info "
          + "FROM appointments a "
          + "JOIN users u ON a.customer_id = u.id "
          + "JOIN vehicles v ON a.vehicle_id = v.id ";

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setAppointmentCode(rs.getString("appointment_code"));
        a.setCustomerId(rs.getInt("customer_id"));
        a.setCustomerName(rs.getString("customer_name"));
        a.setCustomerPhone(rs.getString("customer_phone"));
        a.setVehicleId(rs.getInt("vehicle_id"));
        a.setLicensePlate(rs.getString("license_plate"));
        a.setVehicleInfo(rs.getString("vehicle_info"));
        a.setAppointmentDate(rs.getDate("appointment_date"));
        a.setTimeSlot(rs.getString("time_slot"));
        a.setNotes(rs.getString("notes"));
        a.setStatus(rs.getString("status"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }

    public List<Service> findServicesByAppointmentId(Connection conn, int appointmentId) throws SQLException {
        String sql = "SELECT s.* FROM appointment_services aps "
                   + "JOIN services s ON aps.service_id = s.id "
                   + "WHERE aps.appointment_id = ?";
        List<Service> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Service s = new Service();
                    s.setId(rs.getInt("id"));
                    s.setServiceCode(rs.getString("service_code"));
                    s.setName(rs.getString("name"));
                    s.setCategory(rs.getString("category"));
                    s.setPrice(rs.getBigDecimal("price"));
                    s.setEstimatedMinutes(rs.getInt("estimated_minutes"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public List<Appointment> findAll(String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        boolean hasFilter = statusFilter != null && !statusFilter.isEmpty() && !"ALL".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append(" WHERE a.status = ? ");
        }
        sql.append(" ORDER BY FIELD(a.status, 'PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'), "
                 + "a.appointment_date ASC, a.time_slot ASC");

        List<Appointment> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasFilter) {
                ps.setString(1, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Appointment a = mapRow(rs);
                    a.setServices(findServicesByAppointmentId(conn, a.getId()));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public List<Appointment> findByCustomerId(int customerId) throws SQLException {
        String sql = BASE_SELECT + " WHERE a.customer_id = ? ORDER BY a.created_at DESC";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Appointment a = mapRow(rs);
                    a.setServices(findServicesByAppointmentId(conn, a.getId()));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public Appointment findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE a.id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Appointment a = mapRow(rs);
                    a.setServices(findServicesByAppointmentId(conn, a.getId()));
                    return a;
                }
                return null;
            }
        }
    }

    public int countActiveInSlot(Date date, String timeSlot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments "
                   + "WHERE appointment_date = ? AND time_slot = ? AND status NOT IN ('CANCELLED', 'COMPLETED')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            ps.setString(2, timeSlot);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE status = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean insert(Appointment a, List<Integer> serviceIds) throws SQLException {
        String insertApp = "INSERT INTO appointments (appointment_code, customer_id, vehicle_id, appointment_date, time_slot, notes, status) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertAppSrv = "INSERT INTO appointment_services (appointment_id, service_id) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(insertApp, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, a.getAppointmentCode());
                ps.setInt(2, a.getCustomerId());
                ps.setInt(3, a.getVehicleId());
                ps.setDate(4, a.getAppointmentDate());
                ps.setString(5, a.getTimeSlot());
                ps.setString(6, a.getNotes());
                ps.setString(7, a.getStatus());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        a.setId(keys.getInt(1));
                    }
                }
            }

            if (serviceIds != null && !serviceIds.isEmpty()) {
                try (PreparedStatement psSrv = conn.prepareStatement(insertAppSrv)) {
                    for (Integer sid : serviceIds) {
                        psSrv.setInt(1, a.getId());
                        psSrv.setInt(2, sid);
                        psSrv.addBatch();
                    }
                    psSrv.executeBatch();
                }
            }

            conn.commit();
            return true;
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

    public boolean updateStatus(int id, String newStatus) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public String bookAppointment(int customerId, int vehicleId, Date appointmentDate,
                                  String timeSlot, String notes, List<Integer> serviceIds) throws SQLException {
        Vehicle v = new VehicleDAO().findById(vehicleId);
        if (v == null || v.getCustomerId() != customerId) {
            return "Xe được chọn không hợp lệ hoặc không thuộc quyền sở hữu của bạn.";
        }
        if (appointmentDate == null || appointmentDate.toLocalDate().isBefore(LocalDate.now())) {
            return "Ngày hẹn không thể nằm trong quá khứ.";
        }
        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            return "Vui lòng chọn khung giờ hẹn.";
        }
        if (serviceIds == null || serviceIds.isEmpty()) {
            return "Vui lòng chọn ít nhất một dịch vụ cần thực hiện.";
        }

        int bookedCount = countActiveInSlot(appointmentDate, timeSlot);
        if (bookedCount >= MAX_BOOKINGS_PER_SLOT) {
            return "Khung giờ " + timeSlot + " ngày " + appointmentDate + " đã kín lịch (tối đa "
                    + MAX_BOOKINGS_PER_SLOT + " xe). Vui lòng chọn khung giờ khác.";
        }

        Appointment a = new Appointment();
        a.setAppointmentCode(generateCode("LH"));
        a.setCustomerId(customerId);
        a.setVehicleId(vehicleId);
        a.setAppointmentDate(appointmentDate);
        a.setTimeSlot(timeSlot);
        a.setNotes(notes != null ? notes.trim() : "");
        a.setStatus("PENDING");

        insert(a, serviceIds);
        return null;
    }

    public String cancelByCustomer(int appointmentId, int customerId) throws SQLException {
        Appointment a = findById(appointmentId);
        if (a == null || a.getCustomerId() != customerId) {
            return "Không tìm thấy lịch hẹn.";
        }
        if (!"PENDING".equals(a.getStatus()) && !"CONFIRMED".equals(a.getStatus())) {
            return "Chỉ có thể hủy lịch hẹn khi chưa đưa xe vào xưởng sửa chữa.";
        }
        updateStatus(appointmentId, "CANCELLED");
        return null;
    }
}
