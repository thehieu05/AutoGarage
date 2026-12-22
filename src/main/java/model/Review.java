package model;

import java.io.Serializable;
import java.sql.Timestamp;

/** Danh gia sao (1-5) cua khach hang cho phieu sua chua da thanh toan. */
public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int repairOrderId;
    private int customerId;
    private int rating;
    private String comment;
    private Timestamp createdAt;
    private String customerName;
    private String orderCode;

    public Review() {
    }

    public Review(int id, int repairOrderId, int customerId, int rating, String comment, Timestamp createdAt) {
        this.id = id;
        this.repairOrderId = repairOrderId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRepairOrderId() { return repairOrderId; }
    public void setRepairOrderId(int repairOrderId) { this.repairOrderId = repairOrderId; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    /** Chuoi sao hien thi, VD 4 sao -> "★★★★☆". */
    public String getStars() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? '★' : '☆');
        }
        return sb.toString();
    }
}
