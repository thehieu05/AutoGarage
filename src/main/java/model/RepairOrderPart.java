package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class RepairOrderPart implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int repairOrderId;
    private int partId;
    private String partCode;
    private String partName;
    private String unit;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public RepairOrderPart() {
    }

    public RepairOrderPart(int id, int repairOrderId, int partId, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.id = id;
        this.repairOrderId = repairOrderId;
        this.partId = partId;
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

    public int getPartId() {
        return partId;
    }

    public void setPartId(int partId) {
        this.partId = partId;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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
        return "RepairOrderPart [id=" + id + ", repairOrderId=" + repairOrderId + ", partId=" + partId
                + ", quantity=" + quantity + ", unitPrice=" + unitPrice + ", subtotal=" + subtotal + "]";
    }
}
