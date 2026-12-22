package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

// đề xuất phát sinh
public class PhatSinh implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int phieuSuaId;
    private String tieuDe;
    private String lyDo;
    private BigDecimal chiPhiDuKien;
    private String trangThai; // PENDING, APPROVED, REJECTED
    private Integer nguoiTao;
    private String tenNguoiTao;
    private Timestamp ngayTao;
    private Timestamp ngayPhanHoi;
    private String ghiChuKhach;

    public PhatSinh() {
    }

    public PhatSinh(int id, int phieuSuaId, String tieuDe, String lyDo, BigDecimal chiPhiDuKien, String trangThai,
            Integer nguoiTao, Timestamp ngayTao, Timestamp ngayPhanHoi, String ghiChuKhach) {
        this.id = id;
        this.phieuSuaId = phieuSuaId;
        this.tieuDe = tieuDe;
        this.lyDo = lyDo;
        this.chiPhiDuKien = chiPhiDuKien;
        this.trangThai = trangThai;
        this.nguoiTao = nguoiTao;
        this.ngayTao = ngayTao;
        this.ngayPhanHoi = ngayPhanHoi;
        this.ghiChuKhach = ghiChuKhach;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPhieuSuaId() { return phieuSuaId; }
    public void setPhieuSuaId(int phieuSuaId) { this.phieuSuaId = phieuSuaId; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public BigDecimal getChiPhiDuKien() { return chiPhiDuKien; }
    public void setChiPhiDuKien(BigDecimal chiPhiDuKien) { this.chiPhiDuKien = chiPhiDuKien; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Integer getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(Integer nguoiTao) { this.nguoiTao = nguoiTao; }
    public String getTenNguoiTao() { return tenNguoiTao; }
    public void setTenNguoiTao(String tenNguoiTao) { this.tenNguoiTao = tenNguoiTao; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
    public Timestamp getNgayPhanHoi() { return ngayPhanHoi; }
    public void setNgayPhanHoi(Timestamp ngayPhanHoi) { this.ngayPhanHoi = ngayPhanHoi; }
    public String getGhiChuKhach() { return ghiChuKhach; }
    public void setGhiChuKhach(String ghiChuKhach) { this.ghiChuKhach = ghiChuKhach; }

    public boolean isChoDuyet() {
        return "PENDING".equals(trangThai);
    }

    public String getTenTrangThai() {
        if ("APPROVED".equals(trangThai)) {
            return "Khách đã đồng ý";
        }
        if ("REJECTED".equals(trangThai)) {
            return "Khách từ chối";
        }
        return "Chờ khách duyệt";
    }

    // màu badge
    public String getMauNhan() {
        if ("APPROVED".equals(trangThai)) {
            return "badge-PAID";
        }
        if ("REJECTED".equals(trangThai)) {
            return "badge-CANCELLED";
        }
        return "badge-PENDING";
    }

    @Override
    public String toString() {
        return "PhatSinh [id=" + id + ", phieuSuaId=" + phieuSuaId + ", tieuDe=" + tieuDe
                + ", lyDo=" + lyDo + ", chiPhiDuKien=" + chiPhiDuKien + ", trangThai=" + trangThai
                + ", nguoiTao=" + nguoiTao + ", ngayTao=" + ngayTao + ", ngayPhanHoi=" + ngayPhanHoi
                + ", ghiChuKhach=" + ghiChuKhach + "]";
    }
}
