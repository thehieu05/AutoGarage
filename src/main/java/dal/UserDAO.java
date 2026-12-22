package dal;

import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO extends DBContext {

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setEmail(rs.getString("email"));
        u.setAddress(rs.getString("address"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("is_active"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }

    public User getByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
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

    public List<User> getAll() {
        String sql = "SELECT * FROM users ORDER BY FIELD(role, 'ADMIN', 'MECHANIC', 'CUSTOMER'), created_at DESC";
        List<User> list = new ArrayList<>();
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

    public List<User> getByRole(String role) {
        String sql = "SELECT * FROM users WHERE role = ? AND is_active = 1 ORDER BY full_name ASC";
        List<User> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countByRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND is_active = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean insert(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, phone, email, address, role, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, user.getUsername());
        ps.setString(2, user.getPasswordHash());
        ps.setString(3, user.getFullName());
        ps.setString(4, user.getPhone());
        ps.setString(5, user.getEmail());
        ps.setString(6, user.getAddress());
        ps.setString(7, user.getRole());
        ps.setBoolean(8, user.isActive());
        int affected = ps.executeUpdate();
        if (affected > 0) {
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                user.setId(keys.getInt(1));
            }
            return true;
        }
        return false;
    }

    public boolean toggleActive(int id, boolean active) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setBoolean(1, active);
        ps.setInt(2, id);
        return ps.executeUpdate() > 0;
    }

    public User login(String username, String rawPassword) throws SQLException {
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        User u = getByUsername(username.trim());
        if (u != null && u.isActive() && matchesPassword(rawPassword, u.getPasswordHash())) {
            return u;
        }
        return null;
    }

    public String registerCustomer(String username, String password, String confirmPassword,
                                   String fullName, String phone, String email, String address) throws SQLException {
        if (username == null || username.trim().length() < 3) {
            return "Tên đăng nhập phải có ít nhất 3 ký tự.";
        }
        if (password == null || password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (!password.equals(confirmPassword)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        if (fullName == null || fullName.trim().isEmpty() || phone == null || phone.trim().isEmpty()) {
            return "Vui lòng nhập đầy đủ họ tên và số điện thoại.";
        }
        if (getByUsername(username.trim()) != null) {
            return "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.";
        }

        User u = new User();
        u.setUsername(username.trim());
        u.setPasswordHash(hashPassword(password));
        u.setFullName(fullName.trim());
        u.setPhone(phone.trim());
        u.setEmail(email != null ? email.trim() : "");
        u.setAddress(address != null ? address.trim() : "");
        u.setRole("CUSTOMER");
        u.setActive(true);
        insert(u);
        return null;
    }

    public String createAccountByAdmin(String username, String password, String fullName,
                                       String phone, String email, String address, String role) throws SQLException {
        if (username == null || username.trim().length() < 3) {
            return "Tên đăng nhập phải có ít nhất 3 ký tự.";
        }
        if (password == null || password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (getByUsername(username.trim()) != null) {
            return "Tên đăng nhập đã tồn tại.";
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPasswordHash(hashPassword(password));
        u.setFullName(fullName.trim());
        u.setPhone(phone.trim());
        u.setEmail(email != null ? email.trim() : "");
        u.setAddress(address != null ? address.trim() : "");
        u.setRole(role);
        u.setActive(true);
        insert(u);
        return null;
    }
}
