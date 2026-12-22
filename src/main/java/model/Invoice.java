package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String invoiceCode;
    private int repairOrderId;
    private String orderCode;
    private String customerName;
    private String customerPhone;
    private String licensePlate;
    private String vehicleInfo;
    private String paymentMethod; // CASH, BANK_TRANSFER, CARD
    private String paymentStatus; // UNPAID, PAID
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private Timestamp paidAt;
    private Integer createdBy;
    private String createdByName;

    public Invoice() {
    }

    public Invoice(int id, String invoiceCode, int repairOrderId, String paymentMethod, String paymentStatus,
            BigDecimal discount, BigDecimal totalAmount, Timestamp paidAt, Integer createdBy) {
        this.id = id;
        this.invoiceCode = invoiceCode;
        this.repairOrderId = repairOrderId;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.discount = discount;
        this.totalAmount = totalAmount;
        this.paidAt = paidAt;
        this.createdBy = createdBy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getInvoiceCode() {
        return invoiceCode;
    }

    public void setInvoiceCode(String invoiceCode) {
        this.invoiceCode = invoiceCode;
    }

    public int getRepairOrderId() {
        return repairOrderId;
    }

    public void setRepairOrderId(int repairOrderId) {
        this.repairOrderId = repairOrderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getVehicleInfo() {
        return vehicleInfo;
    }

    public void setVehicleInfo(String vehicleInfo) {
        this.vehicleInfo = vehicleInfo;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Timestamp getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Timestamp paidAt) {
        this.paidAt = paidAt;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    /** Ten phuong thuc thanh toan tieng Viet. */
    public String getPaymentMethodLabel() {
        if (paymentMethod == null) {
            return "";
        }
        switch (paymentMethod) {
            case "CASH": return "Tiền mặt";
            case "BANK_TRANSFER": return "Chuyển khoản";
            case "CARD": return "Quẹt thẻ";
            default: return paymentMethod;
        }
    }

    @Override
    public String toString() {
        return "Invoice [id=" + id + ", invoiceCode=" + invoiceCode + ", repairOrderId=" + repairOrderId
                + ", paymentMethod=" + paymentMethod + ", paymentStatus=" + paymentStatus
                + ", discount=" + discount + ", totalAmount=" + totalAmount + ", paidAt=" + paidAt
                + ", createdBy=" + createdBy + "]";
    }
}
