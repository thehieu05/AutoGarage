package model;

import java.io.Serializable;
import java.math.BigDecimal;

// dịch vụ trong phiếu
public class DichVuPhieu implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int phieuSuaId;
    private int dichVuId;
    private String maDichVu;
    private String tenDichVu;
    private int soLuong;
    private BigDecimal donGia;
    private BigDecimal thanhTien;

    public DichVuPhieu() {
    }

    public DichVuPhieu(int id, int phieuSuaId, int dichVuId, int soLuong, BigDecimal donGia,
            BigDecimal thanhTien) {
        this.id = id;
        this.phieuSuaId = phieuSuaId;
        this.dichVuId = dichVuId;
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

    public int getDichVuId() {
        return dichVuId;
    }

    public void setDichVuId(int dichVuId) {
        this.dichVuId = dichVuId;
    }

    public String getMaDichVu() {
        return maDichVu;
    }

    public void setMaDichVu(String maDichVu) {
        this.maDichVu = maDichVu;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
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
        return "DichVuPhieu [id=" + id + ", phieuSuaId=" + phieuSuaId + ", dichVuId=" + dichVuId
                + ", soLuong=" + soLuong + ", donGia=" + donGia + ", thanhTien=" + thanhTien + "]";
    }
}
