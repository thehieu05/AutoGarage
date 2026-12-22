package model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// lịch hẹn
public class LichHen implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String maLichHen;
    private int khachHangId;
    private String tenKhachHang;
    private String sdtKhachHang;
    private int xeId;
    private String bienSo;
    private String thongTinXe;
    private Date ngayHen;
    private String khungGio;
    private String ghiChu;
    private String trangThai; // PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED
    private Timestamp ngayTao;
    private List<DichVu> dsDichVu = new ArrayList<>();

    public LichHen() {
    }

    public LichHen(int id, String maLichHen, int khachHangId, int xeId, Date ngayHen,
            String khungGio, String ghiChu, String trangThai, Timestamp ngayTao) {
        this.id = id;
        this.maLichHen = maLichHen;
        this.khachHangId = khachHangId;
        this.xeId = xeId;
        this.ngayHen = ngayHen;
        this.khungGio = khungGio;
        this.ghiChu = ghiChu;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaLichHen() {
        return maLichHen;
    }

    public void setMaLichHen(String maLichHen) {
        this.maLichHen = maLichHen;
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

    public String getSdtKhachHang() {
        return sdtKhachHang;
    }

    public void setSdtKhachHang(String sdtKhachHang) {
        this.sdtKhachHang = sdtKhachHang;
    }

    public int getXeId() {
        return xeId;
    }

    public void setXeId(int xeId) {
        this.xeId = xeId;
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

    public Date getNgayHen() {
        return ngayHen;
    }

    public void setNgayHen(Date ngayHen) {
        this.ngayHen = ngayHen;
    }

    public String getKhungGio() {
        return khungGio;
    }

    public void setKhungGio(String khungGio) {
        this.khungGio = khungGio;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Timestamp getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Timestamp ngayTao) {
        this.ngayTao = ngayTao;
    }

    public List<DichVu> getDsDichVu() {
        return dsDichVu;
    }

    public void setDsDichVu(List<DichVu> dsDichVu) {
        this.dsDichVu = dsDichVu;
    }

    public String getTenTrangThai() {
        if (trangThai == null) {
            return "";
        }
        switch (trangThai) {
            case "PENDING": return "Chờ xác nhận";
            case "CONFIRMED": return "Đã xác nhận";
            case "IN_PROGRESS": return "Đang sửa tại xưởng";
            case "COMPLETED": return "Hoàn thành";
            case "CANCELLED": return "Đã hủy";
            default: return trangThai;
        }
    }

    // phiếu sửa của lịch hẹn
    private Integer phieuId;
    private String trangThaiPhieu;

    public Integer getPhieuId() { return phieuId; }
    public void setPhieuId(Integer phieuId) { this.phieuId = phieuId; }
    public String getTrangThaiPhieu() { return trangThaiPhieu; }
    public void setTrangThaiPhieu(String trangThaiPhieu) { this.trangThaiPhieu = trangThaiPhieu; }

    // trạng thái hiển thị, ưu tiên theo phiếu sửa
    public String getTrangThaiHienThi() {
        return trangThaiPhieu != null ? trangThaiPhieu : trangThai;
    }

    public String getTenTrangThaiHienThi() {
        if (trangThaiPhieu == null) {
            return getTenTrangThai();
        }
        switch (trangThaiPhieu) {
            case "RECEIVED": return "Đã tiếp nhận xe";
            case "DIAGNOSING": return "Đang kiểm tra";
            case "REPAIRING": return "Đang sửa chữa";
            case "COMPLETED": return "Sửa xong – chờ thanh toán";
            case "PAID": return "Đã thanh toán";
            default: return trangThaiPhieu;
        }
    }

    @Override
    public String toString() {
        return "LichHen [id=" + id + ", maLichHen=" + maLichHen + ", khachHangId=" + khachHangId
                + ", xeId=" + xeId + ", ngayHen=" + ngayHen + ", khungGio=" + khungGio
                + ", ghiChu=" + ghiChu + ", trangThai=" + trangThai + ", ngayTao=" + ngayTao + "]";
    }
}
