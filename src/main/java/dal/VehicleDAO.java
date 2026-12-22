package dal;

import model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO extends DBContext {

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setId(rs.getInt("id"));
        v.setCustomerId(rs.getInt("customer_id"));
        v.setLicensePlate(rs.getString("license_plate"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setManufactureYear(rs.getInt("manufacture_year"));
        v.setColor(rs.getString("color"));
        v.setMileage(rs.getInt("mileage"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            v.setCustomerName(rs.getString("customer_name"));
        } catch (SQLException ignored) {
        }
        return v;
    }

    public List<Vehicle> getByCustomerId(int customerId) {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "WHERE v.customer_id = ? ORDER BY v.created_at DESC";
        List<Vehicle> list = new ArrayList<>();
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

    public List<Vehicle> getAll() {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "ORDER BY v.created_at DESC";
        List<Vehicle> list = new ArrayList<>();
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

    public Vehicle getById(int id) {
        String sql = "SELECT v.*, u.full_name AS customer_name "
                   + "FROM vehicles v JOIN users u ON v.customer_id = u.id "
                   + "WHERE v.id = ?";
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

    public Vehicle getByLicensePlate(String licensePlate) {
        String sql = "SELECT * FROM vehicles WHERE UPPER(license_plate) = UPPER(?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, licensePlate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (customer_id, license_plate, brand, model, manufacture_year, color, mileage) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, v.getCustomerId());
        ps.setString(2, v.getLicensePlate().toUpperCase().trim());
        ps.setString(3, v.getBrand());
        ps.setString(4, v.getModel());
        ps.setInt(5, v.getManufactureYear());
        ps.setString(6, v.getColor());
        ps.setInt(7, v.getMileage());
        int affected = ps.executeUpdate();
        if (affected > 0) {
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                v.setId(keys.getInt(1));
            }
            return true;
        }
        return false;
    }

    public boolean update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET license_plate = ?, brand = ?, model = ?, manufacture_year = ?, color = ?, mileage = ? "
                   + "WHERE id = ? AND customer_id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, v.getLicensePlate().toUpperCase().trim());
        ps.setString(2, v.getBrand());
        ps.setString(3, v.getModel());
        ps.setInt(4, v.getManufactureYear());
        ps.setString(5, v.getColor());
        ps.setInt(6, v.getMileage());
        ps.setInt(7, v.getId());
        ps.setInt(8, v.getCustomerId());
        return ps.executeUpdate() > 0;
    }

    public boolean delete(int id, int customerId) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE id = ? AND customer_id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setInt(2, customerId);
        return ps.executeUpdate() > 0;
    }

    public String addVehicle(Vehicle v) throws SQLException {
        if (v.getLicensePlate() == null || v.getLicensePlate().trim().isEmpty()) {
            return "Vui lòng nhập biển số xe.";
        }
        if (v.getBrand() == null || v.getBrand().trim().isEmpty() || v.getModel() == null || v.getModel().trim().isEmpty()) {
            return "Vui lòng nhập đầy đủ hãng xe và dòng xe.";
        }
        if (v.getManufactureYear() < 1980 || v.getManufactureYear() > 2030) {
            return "Năm sản xuất không hợp lệ.";
        }
        if (getByLicensePlate(v.getLicensePlate().trim()) != null) {
            return "Biển số xe " + v.getLicensePlate().toUpperCase() + " đã tồn tại trong hệ thống.";
        }
        insert(v);
        return null;
    }

    public String updateVehicle(Vehicle v) throws SQLException {
        Vehicle existing = getByLicensePlate(v.getLicensePlate().trim());
        if (existing != null && existing.getId() != v.getId()) {
            return "Biển số xe đã thuộc về một xe khác.";
        }
        update(v);
        return null;
    }
}
