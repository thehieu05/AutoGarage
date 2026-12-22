package model;

import java.io.Serializable;

// điểm đánh giá kỹ thuật viên
public class DiemKyThuatVien implements Serializable {
    private static final long serialVersionUID = 1L;

    private int kyThuatVienId;
    private String tenKyThuatVien;
    private double diemTrungBinh;
    private int soDanhGia;

    public DiemKyThuatVien() {
    }

    public DiemKyThuatVien(int kyThuatVienId, String tenKyThuatVien, double diemTrungBinh, int soDanhGia) {
        this.kyThuatVienId = kyThuatVienId;
        this.tenKyThuatVien = tenKyThuatVien;
        this.diemTrungBinh = diemTrungBinh;
        this.soDanhGia = soDanhGia;
    }

    public int getKyThuatVienId() { return kyThuatVienId; }
    public void setKyThuatVienId(int kyThuatVienId) { this.kyThuatVienId = kyThuatVienId; }
    public String getTenKyThuatVien() { return tenKyThuatVien; }
    public void setTenKyThuatVien(String tenKyThuatVien) { this.tenKyThuatVien = tenKyThuatVien; }
    public double getDiemTrungBinh() { return diemTrungBinh; }
    public void setDiemTrungBinh(double diemTrungBinh) { this.diemTrungBinh = diemTrungBinh; }
    public int getSoDanhGia() { return soDanhGia; }
    public void setSoDanhGia(int soDanhGia) { this.soDanhGia = soDanhGia; }

    // đổi ra % để vẽ thanh
    public int getPhanTram() {
        return (int) Math.round(diemTrungBinh * 20);
    }

    @Override
    public String toString() {
        return "DiemKyThuatVien [kyThuatVienId=" + kyThuatVienId + ", tenKyThuatVien=" + tenKyThuatVien
                + ", diemTrungBinh=" + diemTrungBinh + ", soDanhGia=" + soDanhGia + "]";
    }
}
