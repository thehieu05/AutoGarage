package model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int customerId;
    private String customerName;
    private String licensePlate;
    private String brand;
    private String model;
    private int manufactureYear;
    private String color;
    private int mileage;
    private Timestamp createdAt;

    public Vehicle() {
    }

    public Vehicle(int id, int customerId, String licensePlate, String brand, String model, int manufactureYear,
            String color, int mileage, Timestamp createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.manufactureYear = manufactureYear;
        this.color = color;
        this.mileage = mileage;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(int manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getDisplayName() {
        return licensePlate + " - " + brand + " " + model + " (" + manufactureYear + ")";
    }

    // ===== Nhac lich bao duong thong minh theo so km =====
    /** Chu ky bao duong dinh ky (km). */
    public static final int SERVICE_INTERVAL_KM = 5000;
    /** Moc bao duong lon (km). */
    public static final int MAJOR_SERVICE_KM = 40000;

    /** Moc bao duong tiep theo, VD dang 23.400 km -> 25.000 km. */
    public int getNextServiceKm() {
        return (mileage / SERVICE_INTERVAL_KM + 1) * SERVICE_INTERVAL_KM;
    }

    public int getKmToNextService() {
        return getNextServiceKm() - mileage;
    }

    /** Phan tram quang duong da di trong chu ky hien tai (0-100), dung ve thanh tien do. */
    public int getServiceProgress() {
        return (int) Math.round((mileage % SERVICE_INTERVAL_KM) * 100.0 / SERVICE_INTERVAL_KM);
    }

    /** Moc sap toi la moc bao duong lon (40.000, 80.000 km...). */
    public boolean isMajorServiceNext() {
        return getNextServiceKm() % MAJOR_SERVICE_KM == 0;
    }

    /** ok: con xa | soon: con duoi 1.000 km | due: con duoi 300 km - nen dat lich ngay. */
    public String getServiceUrgency() {
        int left = getKmToNextService();
        if (left <= 300) {
            return "due";
        }
        if (left <= 1000) {
            return "soon";
        }
        return "ok";
    }

    @Override
    public String toString() {
        return "Vehicle [id=" + id + ", customerId=" + customerId + ", licensePlate=" + licensePlate
                + ", brand=" + brand + ", model=" + model + ", manufactureYear=" + manufactureYear
                + ", color=" + color + ", mileage=" + mileage + ", createdAt=" + createdAt + "]";
    }
}
