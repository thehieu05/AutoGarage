package model;

import java.io.Serializable;

// hạng mục kiểm tra xe
public class HangMucKiemTra implements Serializable {
    private static final long serialVersionUID = 1L;

    // các hạng mục kiểm tra
    public static final String[] HANG_MUC_MAC_DINH = {
        "Lốp xe & áp suất lốp",
        "Hệ thống phanh (má, đĩa, dầu phanh)",
        "Đèn chiếu sáng & xi nhan",
        "Ắc quy & hệ thống sạc",
        "Dầu động cơ",
        "Nước làm mát",
        "Hệ thống treo & giảm xóc",
        "Gạt mưa & nước rửa kính",
        "Điều hòa & lọc gió cabin"
    };

    private int id;
    private int phieuSuaId;
    private String tenHangMuc;
    private String trangThai; // GOOD, WARNING, CRITICAL
    private String ghiChu;

    public HangMucKiemTra() {
    }

    public HangMucKiemTra(int id, int phieuSuaId, String tenHangMuc, String trangThai, String ghiChu) {
        this.id = id;
        this.phieuSuaId = phieuSuaId;
        this.tenHangMuc = tenHangMuc;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public HangMucKiemTra(String tenHangMuc, String trangThai, String ghiChu) {
        this.tenHangMuc = tenHangMuc;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPhieuSuaId() { return phieuSuaId; }
    public void setPhieuSuaId(int phieuSuaId) { this.phieuSuaId = phieuSuaId; }
    public String getTenHangMuc() { return tenHangMuc; }
    public void setTenHangMuc(String tenHangMuc) { this.tenHangMuc = tenHangMuc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getTenTrangThai() {
        if ("CRITICAL".equals(trangThai)) {
            return "Cần thay ngay";
        }
        if ("WARNING".equals(trangThai)) {
            return "Cần lưu ý";
        }
        return "Tốt";
    }

    @Override
    public String toString() {
        return "HangMucKiemTra [id=" + id + ", phieuSuaId=" + phieuSuaId + ", tenHangMuc=" + tenHangMuc
                + ", trangThai=" + trangThai + ", ghiChu=" + ghiChu + "]";
    }
}
