package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Part implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String partCode;
    private String name;
    private String brand;
    private String unit;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private int minStock;
    private String description;

    public Part() {
    }

    public Part(int id, String partCode, String name, String brand, String unit, BigDecimal unitPrice,
            int stockQuantity, int minStock, String description) {
        this.id = id;
        this.partCode = partCode;
        this.name = name;
        this.brand = brand;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.minStock = minStock;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isLowStock() {
        return stockQuantity <= minStock;
    }

    @Override
    public String toString() {
        return "Part [id=" + id + ", partCode=" + partCode + ", name=" + name + ", brand=" + brand
                + ", unit=" + unit + ", unitPrice=" + unitPrice + ", stockQuantity=" + stockQuantity
                + ", minStock=" + minStock + ", description=" + description + "]";
    }
}
