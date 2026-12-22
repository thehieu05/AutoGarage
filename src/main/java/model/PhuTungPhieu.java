package model;

import java.io.Serializable;
import java.math.BigDecimal;

// phụ tùng trong phiếu
public class PhuTungPhieu implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int phieuSuaId;
    private int phuTungId;
    private String maPhuTung;
    private String tenPhuTung;
    private String donViTinh;
    private int soLuong;
    private BigDecimal donGia;
    private BigDecimal thanhTien;

    public PhuTungPhieu() {
    }

    public PhuTungPhieu(int id, int phieuSuaId, int phuTungId, int soLuong, BigDecimal donGia, BigDecimal thanhTien) {
        this.id = id;
        this.phieuSuaId = phieuSuaId;
        this.phuTungId = phuTungId;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = thanhTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPhieuSuaId() {
        return phieuSuaId;
    }

    public void setPhieuSuaId(int phieuSuaId) {
        this.phieuSuaId = phieuSuaId;
    }

    public int getPhuTungId() {
        return phuTungId;
    }

    public void setPhuTungId(int phuTungId) {
        this.phuTungId = phuTungId;
    }

    public String getMaPhuTung() {
        return maPhuTung;
    }

    public void setMaPhuTung(String maPhuTung) {
        this.maPhuTung = maPhuTung;
    }

    public String getTenPhuTung() {
        return tenPhuTung;
    }

    public void setTenPhuTung(String tenPhuTung) {
        this.tenPhuTung = tenPhuTung;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }

    @Override
    public String toString() {
        return "PhuTungPhieu [id=" + id + ", phieuSuaId=" + phieuSuaId + ", phuTungId=" + phuTungId
                + ", soLuong=" + soLuong + ", donGia=" + donGia + ", thanhTien=" + thanhTien + "]";
    }
}
