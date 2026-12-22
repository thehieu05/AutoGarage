package model;

import java.io.Serializable;
import java.sql.Timestamp;

// xe của khách
public class Xe implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int khachHangId;
    private String tenKhachHang;
    private String bienSo;
    private String hangXe;
    private String dongXe;
    private int namSanXuat;
    private String mauSac;
    private int soKm;
    private Timestamp ngayTao;

    public Xe() {
    }

    public Xe(int id, int khachHangId, String bienSo, String hangXe, String dongXe, int namSanXuat,
            String mauSac, int soKm, Timestamp ngayTao) {
        this.id = id;
        this.khachHangId = khachHangId;
        this.bienSo = bienSo;
        this.hangXe = hangXe;
        this.dongXe = dongXe;
        this.namSanXuat = namSanXuat;
        this.mauSac = mauSac;
        this.soKm = soKm;
        this.ngayTao = ngayTao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKhachHangId() {
        return khachHangId;
    }

    public void setKhachHangId(int khachHangId) {
        this.khachHangId = khachHangId;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getBienSo() {
        return bienSo;
    }

    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    public String getHangXe() {
        return hangXe;
    }

    public void setHangXe(String hangXe) {
        this.hangXe = hangXe;
    }

    public String getDongXe() {
        return dongXe;
    }

    public void setDongXe(String dongXe) {
        this.dongXe = dongXe;
    }

    public int getNamSanXuat() {
        return namSanXuat;
    }

    public void setNamSanXuat(int namSanXuat) {
        this.namSanXuat = namSanXuat;
    }

    public String getMauSac() {
        return mauSac;
    }

    public void setMauSac(String mauSac) {
        this.mauSac = mauSac;
    }

    public int getSoKm() {
        return soKm;
    }

    public void setSoKm(int soKm) {
        this.soKm = soKm;
    }

    public Timestamp getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Timestamp ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getTenHienThi() {
        return bienSo + " - " + hangXe + " " + dongXe + " (" + namSanXuat + ")";
    }

    // nhắc bảo dưỡng theo km
    public static final int KM_BAO_DUONG = 5000;
    public static final int KM_BAO_DUONG_LON = 40000;

    // mốc km bảo dưỡng tiếp theo
    public int getMocBaoDuong() {
        return (soKm / KM_BAO_DUONG + 1) * KM_BAO_DUONG;
    }

    // số km còn lại đến mốc
    public int getKmConLai() {
        return getMocBaoDuong() - soKm;
    }

    // % quãng đường đã đi đến mốc
    public int getPhanTramBaoDuong() {
        return (int) Math.round((soKm % KM_BAO_DUONG) * 100.0 / KM_BAO_DUONG);
    }

    // mốc tới có phải bảo dưỡng lớn không
    public boolean isBaoDuongLon() {
        return getMocBaoDuong() % KM_BAO_DUONG_LON == 0;
    }

    // mức cần bảo dưỡng: ok, soon, due
    public String getMucDoNhac() {
        int left = getKmConLai();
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
        return "Xe [id=" + id + ", khachHangId=" + khachHangId + ", bienSo=" + bienSo
                + ", hangXe=" + hangXe + ", dongXe=" + dongXe + ", namSanXuat=" + namSanXuat
                + ", mauSac=" + mauSac + ", soKm=" + soKm + ", ngayTao=" + ngayTao + "]";
    }
}
