package model;

import java.io.Serializable;
import java.sql.Timestamp;

// tài khoản người dùng
public class TaiKhoan implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String tenDangNhap;
    private String matKhauMaHoa;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private String diaChi;
    private String quyen; // ADMIN, MECHANIC, CUSTOMER
    private boolean hoatDong;
    private Timestamp ngayTao;

    public TaiKhoan() {
    }

    public TaiKhoan(int id, String tenDangNhap, String matKhauMaHoa, String hoTen, String soDienThoai, String email,
            String diaChi, String quyen, boolean hoatDong, Timestamp ngayTao) {
        this.id = id;
        this.tenDangNhap = tenDangNhap;
        this.matKhauMaHoa = matKhauMaHoa;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.quyen = quyen;
        this.hoatDong = hoatDong;
        this.ngayTao = ngayTao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhauMaHoa() {
        return matKhauMaHoa;
    }

    public void setMatKhauMaHoa(String matKhauMaHoa) {
        this.matKhauMaHoa = matKhauMaHoa;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getQuyen() {
        return quyen;
    }

    public void setQuyen(String quyen) {
        this.quyen = quyen;
    }

    public boolean isHoatDong() {
        return hoatDong;
    }

    public void setHoatDong(boolean hoatDong) {
        this.hoatDong = hoatDong;
    }

    public Timestamp getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Timestamp ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getTenQuyen() {
        if (quyen == null) {
            return "";
        }
        switch (quyen) {
            case "ADMIN": return "Quản trị viên";
            case "MECHANIC": return "Kỹ thuật viên";
            case "CUSTOMER": return "Khách hàng";
            default: return quyen;
        }
    }

    @Override
    public String toString() {
        return "TaiKhoan [id=" + id + ", tenDangNhap=" + tenDangNhap + ", hoTen=" + hoTen + ", soDienThoai=" + soDienThoai
                + ", email=" + email + ", diaChi=" + diaChi + ", quyen=" + quyen + ", hoatDong=" + hoatDong
                + ", ngayTao=" + ngayTao + "]";
    }
}
