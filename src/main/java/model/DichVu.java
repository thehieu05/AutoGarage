package model;

import java.io.Serializable;
import java.math.BigDecimal;

// dịch vụ
public class DichVu implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String maDichVu;
    private String ten;
    private String nhom;
    private String moTa;
    private BigDecimal donGia;
    private int thoiGianDuKien;
    private boolean hoatDong;

    public DichVu() {
    }

    public DichVu(int id, String maDichVu, String ten, String nhom, String moTa, BigDecimal donGia,
            int thoiGianDuKien, boolean hoatDong) {
        this.id = id;
        this.maDichVu = maDichVu;
        this.ten = ten;
        this.nhom = nhom;
        this.moTa = moTa;
        this.donGia = donGia;
        this.thoiGianDuKien = thoiGianDuKien;
        this.hoatDong = hoatDong;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaDichVu() {
        return maDichVu;
    }

    public void setMaDichVu(String maDichVu) {
        this.maDichVu = maDichVu;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getNhom() {
        return nhom;
    }

    public void setNhom(String nhom) {
        this.nhom = nhom;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public int getThoiGianDuKien() {
        return thoiGianDuKien;
    }

    public void setThoiGianDuKien(int thoiGianDuKien) {
        this.thoiGianDuKien = thoiGianDuKien;
    }

    public boolean isHoatDong() {
        return hoatDong;
    }

    public void setHoatDong(boolean hoatDong) {
        this.hoatDong = hoatDong;
    }

    // ảnh theo nhóm dịch vụ
    public String getTenFileAnh() {
        if (nhom == null) {
            return "hero-garage.jpg";
        }
        String loaiDichVu = nhom.toLowerCase();
        if (loaiDichVu.contains("bảo dưỡng") || loaiDichVu.contains("bao duong")) {
            return "srv-maintenance.jpg";
        }
        if (loaiDichVu.contains("phanh") || loaiDichVu.contains("gầm") || loaiDichVu.contains("gam")) {
            return "srv-brake.jpg";
        }
        if (loaiDichVu.contains("điện") || loaiDichVu.contains("điều hòa") || loaiDichVu.contains("dien")) {
            return "srv-ac.jpg";
        }
        if (loaiDichVu.contains("động cơ") || loaiDichVu.contains("dong co")) {
            return "srv-engine.jpg";
        }
        if (loaiDichVu.contains("sơn") || loaiDichVu.contains("son")) {
            return "srv-paint.jpg";
        }
        return "hero-garage.jpg";
    }

    // ảnh riêng từng dịch vụ
    private static final java.util.Map<String, Integer> ANH_THEO_MA = java.util.Map.of(
            "DV01", 13065697,
            "DV02", 10490621,
            "DV03", 34277926,
            "DV04", 6074540,
            "DV05", 4116198,
            "DV06", 3806288,
            "DV07", 6473244,
            "DV08", 5233279
    );

    public String getLinkAnh() {
        Integer anhId = maDichVu == null ? null : ANH_THEO_MA.get(maDichVu.trim().toUpperCase());
        if (anhId == null) {
            return null;
        }
        return "https://images.pexels.com/photos/" + anhId + "/pexels-photo-" + anhId
                + ".jpeg?auto=compress&cs=tinysrgb&w=800";
    }

    @Override
    public String toString() {
        return "DichVu [id=" + id + ", maDichVu=" + maDichVu + ", ten=" + ten
                + ", nhom=" + nhom + ", moTa=" + moTa + ", donGia=" + donGia
                + ", thoiGianDuKien=" + thoiGianDuKien + ", hoatDong=" + hoatDong + "]";
    }
}
