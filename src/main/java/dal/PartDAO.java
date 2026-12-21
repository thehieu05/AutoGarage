package dal;

import model.Part;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PartDAO extends DBContext {

    private Part mapRow(ResultSet rs) throws SQLException {
        Part p = new Part();
        p.setId(rs.getInt("id"));
        p.setPartCode(rs.getString("part_code"));
        p.setName(rs.getString("name"));
        p.setBrand(rs.getString("brand"));
        p.setUnit(rs.getString("unit"));
        p.setUnitPrice(rs.getBigDecimal("unit_price"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setMinStock(rs.getInt("min_stock"));
        p.setDescription(rs.getString("description"));
        return p;
    }

    public List<Part> findAll() throws SQLException {
        String sql = "SELECT * FROM parts ORDER BY part_code ASC";
        List<Part> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Part> findLowStock() throws SQLException {
        String sql = "SELECT * FROM parts WHERE stock_quantity <= min_stock ORDER BY stock_quantity ASC";
        List<Part> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int countLowStock() throws SQLException {
        String sql = "SELECT COUNT(*) FROM parts WHERE stock_quantity <= min_stock";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public Part findById(int id) throws SQLException {
        String sql = "SELECT * FROM parts WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean insert(Part p) throws SQLException {
        String sql = "INSERT INTO parts (part_code, name, brand, unit, unit_price, stock_quantity, min_stock, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPartCode().toUpperCase().trim());
            ps.setString(2, p.getName());
            ps.setString(3, p.getBrand());
            ps.setString(4, p.getUnit());
            ps.setBigDecimal(5, p.getUnitPrice());
            ps.setInt(6, p.getStockQuantity());
            ps.setInt(7, p.getMinStock());
            ps.setString(8, p.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Part p) throws SQLException {
        String sql = "UPDATE parts SET part_code = ?, name = ?, brand = ?, unit = ?, unit_price = ?, "
                   + "stock_quantity = ?, min_stock = ?, description = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPartCode().toUpperCase().trim());
            ps.setString(2, p.getName());
            ps.setString(3, p.getBrand());
            ps.setString(4, p.getUnit());
            ps.setBigDecimal(5, p.getUnitPrice());
            ps.setInt(6, p.getStockQuantity());
            ps.setInt(7, p.getMinStock());
            ps.setString(8, p.getDescription());
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean adjustStock(int partId, int delta) throws SQLException {
        String sql = "UPDATE parts SET stock_quantity = stock_quantity + ? WHERE id = ? AND (stock_quantity + ?) >= 0";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, partId);
            ps.setInt(3, delta);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM parts WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public String savePart(Part p) throws SQLException {
        if (p.getPartCode() == null || p.getPartCode().trim().isEmpty()) {
            return "Mã phụ tùng không được để trống.";
        }
        if (p.getName() == null || p.getName().trim().isEmpty()) {
            return "Tên phụ tùng không được để trống.";
        }
        if (p.getUnitPrice() == null || p.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            return "Đơn giá phụ tùng không hợp lệ.";
        }
        if (p.getStockQuantity() < 0) {
            return "Số lượng tồn kho không thể âm.";
        }
        if (p.getId() > 0) {
            update(p);
        } else {
            insert(p);
        }
        return null;
    }

    public String importStock(int partId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return "Số lượng nhập kho phải lớn hơn 0.";
        }
        adjustStock(partId, quantity);
        return null;
    }

    // =====================================================================
    // TIM KIEM + PHAN TRANG KHO PHU TUNG (onlyLowStock = chi hien phu tung sap het)
    // =====================================================================
    private static final String PART_SEARCH_WHERE =
            " WHERE (? = '' OR part_code LIKE ? OR name LIKE ? OR brand LIKE ?) "
          + " AND (? = 0 OR stock_quantity <= min_stock) ";

    private int bindPartSearch(PreparedStatement ps, String keyword, boolean onlyLowStock) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        int i = 1;
        ps.setString(i++, kw);
        ps.setString(i++, like);
        ps.setString(i++, like);
        ps.setString(i++, like);
        ps.setInt(i++, onlyLowStock ? 1 : 0);
        return i;
    }

    public int countSearch(String keyword, boolean onlyLowStock) throws SQLException {
        String sql = "SELECT COUNT(*) FROM parts" + PART_SEARCH_WHERE;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindPartSearch(ps, keyword, onlyLowStock);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Part> search(String keyword, boolean onlyLowStock, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM parts" + PART_SEARCH_WHERE + " ORDER BY part_code ASC LIMIT ? OFFSET ?";
        List<Part> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = bindPartSearch(ps, keyword, onlyLowStock);
            ps.setInt(i++, limit);
            ps.setInt(i, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }
}
