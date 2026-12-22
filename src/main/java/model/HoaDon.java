package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

// hóa đơn
public class HoaDon implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String maHoaDon;
    private int phieuSuaId;
    private String maPhieu;
    private String tenKhachHang;
    private String sdtKhachHang;
    private String bienSo;
    private String thongTinXe;
    private String phuongThuc; // CASH, BANK_TRANSFER, CARD
    private String trangThaiThanhToan; // UNPAID, PAID
    private BigDecimal giamGia = BigDecimal.ZERO;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private Timestamp ngayThanhToan;
    private Integer nguoiTao;
    private String tenNguoiTao;

    public HoaDon() {
    }

    public HoaDon(int id, String maHoaDon, int phieuSuaId, String phuongThuc, String trangThaiThanhToan,
            BigDecimal giamGia, BigDecimal tongTien, Timestamp ngayThanhToan, Integer nguoiTao) {
        this.id = id;
        this.maHoaDon = maHoaDon;
        this.phieuSuaId = phieuSuaId;
        this.phuongThuc = phuongThuc;
        this.trangThaiThanhToan = trangThaiThanhToan;
        this.giamGia = giamGia;
        this.tongTien = tongTien;
        this.ngayThanhToan = ngayThanhToan;
        this.nguoiTao = nguoiTao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public int getPhieuSuaId() {
        return phieuSuaId;
    }

    public void setPhieuSuaId(int phieuSuaId) {
        this.phieuSuaId = phieuSuaId;
    }

    public String getMaPhieu() {
        return maPhieu;
    }

    public void setMaPhieu(String maPhieu) {
        this.maPhieu = maPhieu;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getSdtKhachHang() {
        return sdtKhachHang;
    }

    public void setSdtKhachHang(String sdtKhachHang) {
        this.sdtKhachHang = sdtKhachHang;
    }

    public String getBienSo() {
        return bienSo;
    }

    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    public String getThongTinXe() {
        return thongTinXe;
    }

    public void setThongTinXe(String thongTinXe) {
        this.thongTinXe = thongTinXe;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public BigDecimal getGiamGia() {
        return giamGia;
    }

    public void setGiamGia(BigDecimal giamGia) {
        this.giamGia = giamGia;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public Timestamp getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(Timestamp ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public Integer getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(Integer nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    public String getTenNguoiTao() {
        return tenNguoiTao;
    }

    public void setTenNguoiTao(String tenNguoiTao) {
        this.tenNguoiTao = tenNguoiTao;
    }

    public String getTenPhuongThuc() {
        if (phuongThuc == null) {
            return "";
        }
        switch (phuongThuc) {
            case "CASH": return "Tiền mặt";
            case "BANK_TRANSFER": return "Chuyển khoản";
            case "CARD": return "Quẹt thẻ";
            default: return phuongThuc;
        }
    }

    @Override
    public String toString() {
        return "HoaDon [id=" + id + ", maHoaDon=" + maHoaDon + ", phieuSuaId=" + phieuSuaId
                + ", phuongThuc=" + phuongThuc + ", trangThaiThanhToan=" + trangThaiThanhToan
                + ", giamGia=" + giamGia + ", tongTien=" + tongTien + ", ngayThanhToan=" + ngayThanhToan
                + ", nguoiTao=" + nguoiTao + "]";
    }
}
