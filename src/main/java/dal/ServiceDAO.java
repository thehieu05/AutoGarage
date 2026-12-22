package dal;

import model.Service;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO extends DBContext {

    private Service mapRow(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setId(rs.getInt("id"));
        s.setServiceCode(rs.getString("service_code"));
        s.setName(rs.getString("name"));
        s.setCategory(rs.getString("category"));
        s.setDescription(rs.getString("description"));
        s.setPrice(rs.getBigDecimal("price"));
        s.setEstimatedMinutes(rs.getInt("estimated_minutes"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }

    public List<Service> getAllActive() {
        String sql = "SELECT * FROM services WHERE is_active = 1 ORDER BY category, service_code";
        List<Service> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Service> getAll() {
        String sql = "SELECT * FROM services ORDER BY service_code ASC";
        List<Service> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Service getById(int id) {
        String sql = "SELECT * FROM services WHERE id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Service s) throws SQLException {
        String sql = "INSERT INTO services (service_code, name, category, description, price, estimated_minutes, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, s.getServiceCode().toUpperCase().trim());
        ps.setString(2, s.getName());
        ps.setString(3, s.getCategory());
        ps.setString(4, s.getDescription());
        ps.setBigDecimal(5, s.getPrice());
        ps.setInt(6, s.getEstimatedMinutes());
        ps.setBoolean(7, s.isActive());
        return ps.executeUpdate() > 0;
    }

    public boolean update(Service s) throws SQLException {
        String sql = "UPDATE services SET service_code = ?, name = ?, category = ?, description = ?, "
                   + "price = ?, estimated_minutes = ?, is_active = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, s.getServiceCode().toUpperCase().trim());
        ps.setString(2, s.getName());
        ps.setString(3, s.getCategory());
        ps.setString(4, s.getDescription());
        ps.setBigDecimal(5, s.getPrice());
        ps.setInt(6, s.getEstimatedMinutes());
        ps.setBoolean(7, s.isActive());
        ps.setInt(8, s.getId());
        return ps.executeUpdate() > 0;
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM services WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    public String saveService(Service s) throws SQLException {
        if (s.getServiceCode() == null || s.getServiceCode().trim().isEmpty()) {
            return "Mã dịch vụ không được để trống.";
        }
        if (s.getName() == null || s.getName().trim().isEmpty()) {
            return "Tên dịch vụ không được để trống.";
        }
        if (s.getPrice() == null || s.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return "Đơn giá phải lớn hơn hoặc bằng 0.";
        }
        if (s.getId() > 0) {
            update(s);
        } else {
            insert(s);
        }
        return null;
    }
}
