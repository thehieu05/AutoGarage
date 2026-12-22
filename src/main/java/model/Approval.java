package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

/** De xuat phat sinh (bao gia them) do ky thuat vien gui, khach hang dong y / tu choi truc tuyen. */
public class Approval implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int repairOrderId;
    private String title;
    private String reason;
    private BigDecimal estimatedCost;
    private String status; // PENDING, APPROVED, REJECTED
    private Integer createdBy;
    private String createdByName;
    private Timestamp createdAt;
    private Timestamp respondedAt;
    private String customerNote;

    public Approval() {
    }

    public Approval(int id, int repairOrderId, String title, String reason, BigDecimal estimatedCost, String status,
            Integer createdBy, Timestamp createdAt, Timestamp respondedAt, String customerNote) {
        this.id = id;
        this.repairOrderId = repairOrderId;
        this.title = title;
        this.reason = reason;
        this.estimatedCost = estimatedCost;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
        this.customerNote = customerNote;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRepairOrderId() { return repairOrderId; }
    public void setRepairOrderId(int repairOrderId) { this.repairOrderId = repairOrderId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getRespondedAt() { return respondedAt; }
    public void setRespondedAt(Timestamp respondedAt) { this.respondedAt = respondedAt; }
    public String getCustomerNote() { return customerNote; }
    public void setCustomerNote(String customerNote) { this.customerNote = customerNote; }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public String getStatusLabel() {
        if ("APPROVED".equals(status)) {
            return "Khách đã đồng ý";
        }
        if ("REJECTED".equals(status)) {
            return "Khách từ chối";
        }
        return "Chờ khách duyệt";
    }

    /** Dung lai mau badge co san: cho = vang, dong y = xanh, tu choi = do. */
    public String getBadgeClass() {
        if ("APPROVED".equals(status)) {
            return "badge-PAID";
        }
        if ("REJECTED".equals(status)) {
            return "badge-CANCELLED";
        }
        return "badge-PENDING";
    }

    @Override
    public String toString() {
        return "Approval [id=" + id + ", repairOrderId=" + repairOrderId + ", title=" + title
                + ", reason=" + reason + ", estimatedCost=" + estimatedCost + ", status=" + status
                + ", createdBy=" + createdBy + ", createdAt=" + createdAt + ", respondedAt=" + respondedAt
                + ", customerNote=" + customerNote + "]";
    }
}
