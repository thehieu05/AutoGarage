package model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Service implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String serviceCode;
    private String name;
    private String category;
    private String description;
    private BigDecimal price;
    private int estimatedMinutes;
    private boolean active;

    public Service() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(int estimatedMinutes) {
        this.estimatedMinutes = estimatedMinutes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Tra ve ten file anh minh hoa tuong ung voi nhom dich vu trong thu muc /assets/images/.
     */
    public String getImageFileName() {
        if (category == null) {
            return "hero-garage.jpg";
        }
        String cat = category.toLowerCase();
        if (cat.contains("bảo dưỡng") || cat.contains("bao duong")) {
            return "srv-maintenance.jpg";
        }
        if (cat.contains("phanh") || cat.contains("gầm") || cat.contains("gam")) {
            return "srv-brake.jpg";
        }
        if (cat.contains("điện") || cat.contains("điều hòa") || cat.contains("dien")) {
            return "srv-ac.jpg";
        }
        if (cat.contains("động cơ") || cat.contains("dong co")) {
            return "srv-engine.jpg";
        }
        if (cat.contains("sơn") || cat.contains("son")) {
            return "srv-paint.jpg";
        }
        return "hero-garage.jpg";
    }
}
