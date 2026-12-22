package model;

import java.io.Serializable;
import java.math.BigDecimal;

// số liệu tổng quan
public class SoLieuThongKe implements Serializable {
    private static final long serialVersionUID = 1L;

    private int soLichChoDuyet;
    private int soXeDangSua;
    private int tongKhachHang;
    private int soPhuTungSapHet;
    private BigDecimal doanhThuThang = BigDecimal.ZERO;
    private BigDecimal tongDoanhThu = BigDecimal.ZERO;

    public SoLieuThongKe() {
    }

    public SoLieuThongKe(int soLichChoDuyet, int soXeDangSua, int tongKhachHang, int soPhuTungSapHet,
            BigDecimal doanhThuThang, BigDecimal tongDoanhThu) {
        this.soLichChoDuyet = soLichChoDuyet;
        this.soXeDangSua = soXeDangSua;
        this.tongKhachHang = tongKhachHang;
        this.soPhuTungSapHet = soPhuTungSapHet;
        this.doanhThuThang = doanhThuThang;
        this.tongDoanhThu = tongDoanhThu;
    }

    public int getSoLichChoDuyet() {
        return soLichChoDuyet;
    }

    public void setSoLichChoDuyet(int soLichChoDuyet) {
        this.soLichChoDuyet = soLichChoDuyet;
    }

    public int getSoXeDangSua() {
        return soXeDangSua;
    }

    public void setSoXeDangSua(int soXeDangSua) {
        this.soXeDangSua = soXeDangSua;
    }

    public int getTongKhachHang() {
        return tongKhachHang;
    }

    public void setTongKhachHang(int tongKhachHang) {
        this.tongKhachHang = tongKhachHang;
    }

    public int getSoPhuTungSapHet() {
        return soPhuTungSapHet;
    }

    public void setSoPhuTungSapHet(int soPhuTungSapHet) {
        this.soPhuTungSapHet = soPhuTungSapHet;
    }

    public BigDecimal getDoanhThuThang() {
        return doanhThuThang;
    }

    public void setDoanhThuThang(BigDecimal doanhThuThang) {
        this.doanhThuThang = doanhThuThang;
    }

    public BigDecimal getTongDoanhThu() {
        return tongDoanhThu;
    }

    public void setTongDoanhThu(BigDecimal tongDoanhThu) {
        this.tongDoanhThu = tongDoanhThu;
    }

    @Override
    public String toString() {
        return "SoLieuThongKe [soLichChoDuyet=" + soLichChoDuyet
                + ", soXeDangSua=" + soXeDangSua + ", tongKhachHang=" + tongKhachHang
                + ", soPhuTungSapHet=" + soPhuTungSapHet + ", doanhThuThang=" + doanhThuThang
                + ", tongDoanhThu=" + tongDoanhThu + "]";
    }
}
