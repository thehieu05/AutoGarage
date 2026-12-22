package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// phiếu sửa chữa
public class PhieuSua implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String maPhieu;
    private Integer lichHenId;
    private int khachHangId;
    private String tenKhachHang;
    private String sdtKhachHang;
    private int xeId;
    private String bienSo;
    private String thongTinXe;
    private Integer kyThuatVienId;
    private String tenKyThuatVien;
    private String chanDoan;
    private String trangThai; // RECEIVED, DIAGNOSING, REPAIRING, COMPLETED, PAID
    private BigDecimal tongTienCong = BigDecimal.ZERO;
    private BigDecimal tongTienPhuTung = BigDecimal.ZERO;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private Timestamp ngayTiepNhan;
    private Timestamp ngayHoanThanh;

    private List<DichVuPhieu> dsDichVu = new ArrayList<>();
    private List<PhuTungPhieu> dsPhuTung = new ArrayList<>();

    public PhieuSua() {
    }

    public PhieuSua(int id, String maPhieu, Integer lichHenId, int khachHangId, int xeId,
            Integer kyThuatVienId, String chanDoan, String trangThai, BigDecimal tongTienCong,
            BigDecimal tongTienPhuTung, BigDecimal tongTien, Timestamp ngayTiepNhan, Timestamp ngayHoanThanh) {
        this.id = id;
        this.maPhieu = maPhieu;
        this.lichHenId = lichHenId;
        this.khachHangId = khachHangId;
        this.xeId = xeId;
        this.kyThuatVienId = kyThuatVienId;
        this.chanDoan = chanDoan;
        this.trangThai = trangThai;
        this.tongTienCong = tongTienCong;
        this.tongTienPhuTung = tongTienPhuTung;
        this.tongTien = tongTien;
        this.ngayTiepNhan = ngayTiepNhan;
        this.ngayHoanThanh = ngayHoanThanh;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaPhieu() {
        return maPhieu;
    }

    public void setMaPhieu(String maPhieu) {
        this.maPhieu = maPhieu;
    }

    public Integer getLichHenId() {
        return lichHenId;
    }

    public void setLichHenId(Integer lichHenId) {
        this.lichHenId = lichHenId;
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

    public Integer getKyThuatVienId() {
        return kyThuatVienId;
    }

    public void setKyThuatVienId(Integer kyThuatVienId) {
        this.kyThuatVienId = kyThuatVienId;
    }

    public String getTenKyThuatVien() {
        return tenKyThuatVien;
    }

    public void setTenKyThuatVien(String tenKyThuatVien) {
        this.tenKyThuatVien = tenKyThuatVien;
    }

    public String getChanDoan() {
        return chanDoan;
    }

    public void setChanDoan(String chanDoan) {
        this.chanDoan = chanDoan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public BigDecimal getTongTienCong() {
        return tongTienCong;
    }

    public void setTongTienCong(BigDecimal tongTienCong) {
        this.tongTienCong = tongTienCong;
    }

    public BigDecimal getTongTienPhuTung() {
        return tongTienPhuTung;
    }

    public void setTongTienPhuTung(BigDecimal tongTienPhuTung) {
        this.tongTienPhuTung = tongTienPhuTung;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public Timestamp getNgayTiepNhan() {
        return ngayTiepNhan;
    }

    public void setNgayTiepNhan(Timestamp ngayTiepNhan) {
        this.ngayTiepNhan = ngayTiepNhan;
    }

    public Timestamp getNgayHoanThanh() {
        return ngayHoanThanh;
    }

    public void setNgayHoanThanh(Timestamp ngayHoanThanh) {
        this.ngayHoanThanh = ngayHoanThanh;
    }

    public List<DichVuPhieu> getDsDichVu() {
        return dsDichVu;
    }

    public void setDsDichVu(List<DichVuPhieu> dsDichVu) {
        this.dsDichVu = dsDichVu;
    }

    public List<PhuTungPhieu> getDsPhuTung() {
        return dsPhuTung;
    }

    public void setDsPhuTung(List<PhuTungPhieu> dsPhuTung) {
        this.dsPhuTung = dsPhuTung;
    }

    public String getTenTrangThai() {
        if (trangThai == null) {
            return "";
        }
        switch (trangThai) {
            case "RECEIVED": return "Đã tiếp nhận";
            case "DIAGNOSING": return "Đang kiểm tra";
            case "REPAIRING": return "Đang sửa chữa";
            case "COMPLETED": return "Chờ thanh toán";
            case "PAID": return "Đã thanh toán";
            default: return trangThai;
        }
    }

    @Override
    public String toString() {
        return "PhieuSua [id=" + id + ", maPhieu=" + maPhieu + ", lichHenId=" + lichHenId
                + ", khachHangId=" + khachHangId + ", xeId=" + xeId + ", kyThuatVienId=" + kyThuatVienId
                + ", chanDoan=" + chanDoan + ", trangThai=" + trangThai + ", tongTienCong=" + tongTienCong
                + ", tongTienPhuTung=" + tongTienPhuTung + ", tongTien=" + tongTien
                + ", ngayTiepNhan=" + ngayTiepNhan + ", ngayHoanThanh=" + ngayHoanThanh + "]";
    }
}
