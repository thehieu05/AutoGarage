package model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String appointmentCode;
    private int customerId;
    private String customerName;
    private String customerPhone;
    private int vehicleId;
    private String licensePlate;
    private String vehicleInfo;
    private Date appointmentDate;
    private String timeSlot;
    private String notes;
    private String status; // PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED
    private Timestamp createdAt;
    private List<Service> services = new ArrayList<>();

    public Appointment() {
    }

    public Appointment(int id, String appointmentCode, int customerId, int vehicleId, Date appointmentDate,
            String timeSlot, String notes, String status, Timestamp createdAt) {
        this.id = id;
        this.appointmentCode = appointmentCode;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.appointmentDate = appointmentDate;
        this.timeSlot = timeSlot;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAppointmentCode() {
        return appointmentCode;
    }

    public void setAppointmentCode(String appointmentCode) {
        this.appointmentCode = appointmentCode;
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

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public List<Service> getServices() {
        return services;
    }

    public void setServices(List<Service> services) {
        this.services = services;
    }

    /** Ten trang thai tieng Viet de hien thi tren giao dien. */
    public String getStatusLabel() {
        if (status == null) {
            return "";
        }
        switch (status) {
            case "PENDING": return "Chờ xác nhận";
            case "CONFIRMED": return "Đã xác nhận";
            case "IN_PROGRESS": return "Đang sửa tại xưởng";
            case "COMPLETED": return "Hoàn thành";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }

    // ===== Phieu sua chua lien ket (neu xe da duoc tiep nhan) =====
    private Integer orderId;
    private String orderStatus;

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    /** Trang thai hien thi cho khach: uu tien tien do thuc te cua phieu sua chua. */
    public String getDisplayStatus() {
        return orderStatus != null ? orderStatus : status;
    }

    public String getDisplayStatusLabel() {
        if (orderStatus == null) {
            return getStatusLabel();
        }
        switch (orderStatus) {
            case "RECEIVED": return "Đã tiếp nhận xe";
            case "DIAGNOSING": return "Đang kiểm tra";
            case "REPAIRING": return "Đang sửa chữa";
            case "COMPLETED": return "Sửa xong – chờ thanh toán";
            case "PAID": return "Đã thanh toán";
            default: return orderStatus;
        }
    }

    @Override
    public String toString() {
        return "Appointment [id=" + id + ", appointmentCode=" + appointmentCode + ", customerId=" + customerId
                + ", vehicleId=" + vehicleId + ", appointmentDate=" + appointmentDate + ", timeSlot=" + timeSlot
                + ", notes=" + notes + ", status=" + status + ", createdAt=" + createdAt + "]";
    }
}
