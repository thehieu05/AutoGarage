package model;

import java.io.Serializable;
import java.math.BigDecimal;

// phụ tùng
public class PhuTung implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String maPhuTung;
    private String ten;
    private String hangXe;
    private String donViTinh;
    private BigDecimal donGia;
    private int soLuongTon;
    private int tonToiThieu;
    private String moTa;

    public PhuTung() {
    }

    public PhuTung(int id, String maPhuTung, String ten, String hangXe, String donViTinh, BigDecimal donGia,
            int soLuongTon, int tonToiThieu, String moTa) {
        this.id = id;
        this.maPhuTung = maPhuTung;
        this.ten = ten;
        this.hangXe = hangXe;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.soLuongTon = soLuongTon;
        this.tonToiThieu = tonToiThieu;
        this.moTa = moTa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaPhuTung() {
        return maPhuTung;
    }

    public void setMaPhuTung(String maPhuTung) {
        this.maPhuTung = maPhuTung;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getHangXe() {
        return hangXe;
    }

    public void setHangXe(String hangXe) {
        this.hangXe = hangXe;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public int getTonToiThieu() {
        return tonToiThieu;
    }

    public void setTonToiThieu(int tonToiThieu) {
        this.tonToiThieu = tonToiThieu;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public boolean isSapHet() {
        return soLuongTon <= tonToiThieu;
    }

    @Override
    public String toString() {
        return "PhuTung [id=" + id + ", maPhuTung=" + maPhuTung + ", ten=" + ten + ", hangXe=" + hangXe
                + ", donViTinh=" + donViTinh + ", donGia=" + donGia + ", soLuongTon=" + soLuongTon
                + ", tonToiThieu=" + tonToiThieu + ", moTa=" + moTa + "]";
    }
}
