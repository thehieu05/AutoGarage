package model;

import java.io.Serializable;
import java.sql.Timestamp;

// đánh giá của khách
public class DanhGia implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int phieuSuaId;
    private int khachHangId;
    private int soSao;
    private String nhanXet;
    private Timestamp ngayTao;
    private String tenKhachHang;
    private String maPhieu;

    public DanhGia() {
    }

    public DanhGia(int id, int phieuSuaId, int khachHangId, int soSao, String nhanXet, Timestamp ngayTao) {
        this.id = id;
        this.phieuSuaId = phieuSuaId;
        this.khachHangId = khachHangId;
        this.soSao = soSao;
        this.nhanXet = nhanXet;
        this.ngayTao = ngayTao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPhieuSuaId() { return phieuSuaId; }
    public void setPhieuSuaId(int phieuSuaId) { this.phieuSuaId = phieuSuaId; }
    public int getKhachHangId() { return khachHangId; }
    public void setKhachHangId(int khachHangId) { this.khachHangId = khachHangId; }
    public int getSoSao() { return soSao; }
    public void setSoSao(int soSao) { this.soSao = soSao; }
    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }
    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }

    public String getChuoiSao() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= soSao ? '★' : '☆');
        }
        return sb.toString();
    }
}
