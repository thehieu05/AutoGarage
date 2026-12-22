package model;

import java.io.Serializable;

/** Thong ke diem danh gia trung binh cua tung ky thuat vien (hien thi tren Dashboard). */
public class MechanicRating implements Serializable {
    private static final long serialVersionUID = 1L;

    private int mechanicId;
    private String mechanicName;
    private double averageRating;
    private int reviewCount;

    public MechanicRating() {
    }

    public MechanicRating(int mechanicId, String mechanicName, double averageRating, int reviewCount) {
        this.mechanicId = mechanicId;
        this.mechanicName = mechanicName;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }

    public int getMechanicId() { return mechanicId; }
    public void setMechanicId(int mechanicId) { this.mechanicId = mechanicId; }
    public String getMechanicName() { return mechanicName; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    /** Phan tram do rong thanh sao (0-100) de ve thanh tien do. */
    public int getPercent() {
        return (int) Math.round(averageRating * 20);
    }

    @Override
    public String toString() {
        return "MechanicRating [mechanicId=" + mechanicId + ", mechanicName=" + mechanicName
                + ", averageRating=" + averageRating + ", reviewCount=" + reviewCount + "]";
    }
}
