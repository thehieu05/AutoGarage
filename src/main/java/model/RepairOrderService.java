package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class RepairOrderService implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int repairOrderId;
    private int serviceId;
    private String serviceCode;
    private String serviceName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public RepairOrderService() {
    }

    public RepairOrderService(int id, int repairOrderId, int serviceId, int quantity, BigDecimal unitPrice,
            BigDecimal subtotal) {
        this.id = id;
        this.repairOrderId = repairOrderId;
        this.serviceId = serviceId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRepairOrderId() {
        return repairOrderId;
    }

    public void setRepairOrderId(int repairOrderId) {
        this.repairOrderId = repairOrderId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "RepairOrderService [id=" + id + ", repairOrderId=" + repairOrderId + ", serviceId=" + serviceId
                + ", quantity=" + quantity + ", unitPrice=" + unitPrice + ", subtotal=" + subtotal + "]";
    }
}
