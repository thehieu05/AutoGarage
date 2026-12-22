package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RepairOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String orderCode;
    private Integer appointmentId;
    private int customerId;
    private String customerName;
    private String customerPhone;
    private int vehicleId;
    private String licensePlate;
    private String vehicleInfo;
    private Integer mechanicId;
    private String mechanicName;
    private String diagnosis;
    private String status; // RECEIVED, DIAGNOSING, REPAIRING, COMPLETED, PAID
    private BigDecimal totalServiceCost = BigDecimal.ZERO;
    private BigDecimal totalPartCost = BigDecimal.ZERO;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private Timestamp receivedAt;
    private Timestamp completedAt;

    private List<RepairOrderService> services = new ArrayList<>();
    private List<RepairOrderPart> parts = new ArrayList<>();

    public RepairOrder() {
    }

    public RepairOrder(int id, String orderCode, Integer appointmentId, int customerId, int vehicleId,
            Integer mechanicId, String diagnosis, String status, BigDecimal totalServiceCost,
            BigDecimal totalPartCost, BigDecimal totalAmount, Timestamp receivedAt, Timestamp completedAt) {
        this.id = id;
        this.orderCode = orderCode;
        this.appointmentId = appointmentId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.mechanicId = mechanicId;
        this.diagnosis = diagnosis;
        this.status = status;
        this.totalServiceCost = totalServiceCost;
        this.totalPartCost = totalPartCost;
        this.totalAmount = totalAmount;
        this.receivedAt = receivedAt;
        this.completedAt = completedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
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

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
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

    public Integer getMechanicId() {
        return mechanicId;
    }

    public void setMechanicId(Integer mechanicId) {
        this.mechanicId = mechanicId;
    }

    public String getMechanicName() {
        return mechanicName;
    }

    public void setMechanicName(String mechanicName) {
        this.mechanicName = mechanicName;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalServiceCost() {
        return totalServiceCost;
    }

    public void setTotalServiceCost(BigDecimal totalServiceCost) {
        this.totalServiceCost = totalServiceCost;
    }

    public BigDecimal getTotalPartCost() {
        return totalPartCost;
    }

    public void setTotalPartCost(BigDecimal totalPartCost) {
        this.totalPartCost = totalPartCost;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Timestamp getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Timestamp receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public List<RepairOrderService> getServices() {
        return services;
    }

    public void setServices(List<RepairOrderService> services) {
        this.services = services;
    }

    public List<RepairOrderPart> getParts() {
        return parts;
    }

    public void setParts(List<RepairOrderPart> parts) {
        this.parts = parts;
    }

    /** Ten trang thai tieng Viet de hien thi tren giao dien. */
    public String getStatusLabel() {
        if (status == null) {
            return "";
        }
        switch (status) {
            case "RECEIVED": return "Đã tiếp nhận";
            case "DIAGNOSING": return "Đang kiểm tra";
            case "REPAIRING": return "Đang sửa chữa";
            case "COMPLETED": return "Chờ thanh toán";
            case "PAID": return "Đã thanh toán";
            default: return status;
        }
    }

    @Override
    public String toString() {
        return "RepairOrder [id=" + id + ", orderCode=" + orderCode + ", appointmentId=" + appointmentId
                + ", customerId=" + customerId + ", vehicleId=" + vehicleId + ", mechanicId=" + mechanicId
                + ", diagnosis=" + diagnosis + ", status=" + status + ", totalServiceCost=" + totalServiceCost
                + ", totalPartCost=" + totalPartCost + ", totalAmount=" + totalAmount
                + ", receivedAt=" + receivedAt + ", completedAt=" + completedAt + "]";
    }
}
