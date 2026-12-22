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

    public Service(int id, String serviceCode, String name, String category, String description, BigDecimal price,
            int estimatedMinutes, boolean active) {
        this.id = id;
        this.serviceCode = serviceCode;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.estimatedMinutes = estimatedMinutes;
        this.active = active;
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

    /**
     * Anh minh hoa rieng cho tung dich vu (anh mien phi ban quyen tu Pexels - pexels.com/license).
     * Dich vu moi them (khong co trong danh sach) se dung anh theo nhom dich vu trong /assets/images/.
     */
    private static final java.util.Map<String, Integer> PEXELS_PHOTO_BY_CODE = java.util.Map.of(
            "DV01", 13065697,  // Thay dau dong co
            "DV02", 10490621,  // Bao duong tong the khoang may
            "DV03", 34277926,  // Cum phanh dia
            "DV04", 6074540,   // Dieu hoa trong xe
            "DV05", 4116198,   // Chan doan bang may tinh bang
            "DV06", 3806288,   // Can chinh banh xe
            "DV07", 6473244,   // Ac quy
            "DV08", 5233279    // Danh bong son
    );

    /** Link anh hien thi (anh online rieng cho dich vu, neu khong co thi dung anh cuc bo). */
    public String getImageUrl() {
        Integer photoId = serviceCode == null ? null : PEXELS_PHOTO_BY_CODE.get(serviceCode.trim().toUpperCase());
        if (photoId == null) {
            return null;
        }
        return "https://images.pexels.com/photos/" + photoId + "/pexels-photo-" + photoId
                + ".jpeg?auto=compress&cs=tinysrgb&w=800";
    }

    @Override
    public String toString() {
        return "Service [id=" + id + ", serviceCode=" + serviceCode + ", name=" + name
                + ", category=" + category + ", description=" + description + ", price=" + price
                + ", estimatedMinutes=" + estimatedMinutes + ", active=" + active + "]";
    }
}
