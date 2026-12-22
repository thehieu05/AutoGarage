package dal;

import model.MechanicRating;
import model.Review;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Danh gia sao sau sua chua + thong ke diem trung binh tung ky thuat vien. */
public class ReviewDAO extends DBContext {

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setRepairOrderId(rs.getInt("repair_order_id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setOrderCode(rs.getString("order_code"));
        return r;
    }

    private static final String BASE = "SELECT rv.*, u.full_name AS customer_name, ro.order_code FROM reviews rv "
            + "JOIN users u ON rv.customer_id = u.id JOIN repair_orders ro ON rv.repair_order_id = ro.id ";

    public Review getByOrderId(int orderId) {
        try {
            PreparedStatement ps = connection.prepareStatement(BASE + "WHERE rv.repair_order_id = ?");
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Review> getRecent(int limit) {
        List<Review> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(BASE + "ORDER BY rv.created_at DESC LIMIT ?");
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Chi chu xe duoc danh gia, chi phieu da thanh toan, moi phieu 1 lan. */
    public String create(int orderId, int customerId, int rating, String comment) throws SQLException {
        if (rating < 1 || rating > 5) {
            return "Vui lòng chọn từ 1 đến 5 sao.";
        }
        String sql = "INSERT INTO reviews (repair_order_id, customer_id, rating, comment) "
                   + "SELECT ro.id, ro.customer_id, ?, ? FROM repair_orders ro "
                   + "WHERE ro.id = ? AND ro.customer_id = ? AND ro.status = 'PAID' "
                   + "AND NOT EXISTS (SELECT 1 FROM reviews r WHERE r.repair_order_id = ro.id)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, rating);
        ps.setString(2, comment == null || comment.isBlank() ? null : comment.trim());
        ps.setInt(3, orderId);
        ps.setInt(4, customerId);
        return ps.executeUpdate() == 1 ? null : "Phiếu này chưa thanh toán hoặc đã được đánh giá.";
    }

    /** Diem trung binh theo ky thuat vien (ca KTV chua co danh gia), sap xep diem giam dan. */
    public List<MechanicRating> getRatingsByMechanic() {
        String sql = "SELECT m.id, m.full_name, COALESCE(AVG(rv.rating), 0) AS avg_rating, COUNT(rv.id) AS cnt "
                   + "FROM users m LEFT JOIN repair_orders ro ON ro.mechanic_id = m.id "
                   + "LEFT JOIN reviews rv ON rv.repair_order_id = ro.id "
                   + "WHERE m.role = 'MECHANIC' GROUP BY m.id, m.full_name ORDER BY avg_rating DESC, cnt DESC";
        List<MechanicRating> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MechanicRating mr = new MechanicRating();
                mr.setMechanicId(rs.getInt("id"));
                mr.setMechanicName(rs.getString("full_name"));
                mr.setAverageRating(Math.round(rs.getDouble("avg_rating") * 10) / 10.0);
                mr.setReviewCount(rs.getInt("cnt"));
                list.add(mr);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** {diem trung binh toan gara, tong so danh gia}. */
    public double[] getOverall() {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT COALESCE(AVG(rating), 0), COUNT(*) FROM reviews");
            ResultSet rs = ps.executeQuery();
            rs.next();
            return new double[]{Math.round(rs.getDouble(1) * 10) / 10.0, rs.getInt(2)};
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new double[]{0, 0};
    }
}
