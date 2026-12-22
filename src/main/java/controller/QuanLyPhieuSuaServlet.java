package controller;

import dal.DanhGiaDAO;
import dal.SucKhoeXeDAO;
import dal.PhatSinhDAO;
import dal.HoaDonDAO;
import dal.PhuTungDAO;
import dal.DichVuDAO;
import dal.XeDAO;
import dal.TaiKhoanDAO;
import dal.PhieuSuaDAO;
import dal.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HoaDon;
import model.PhieuSua;

import java.io.IOException;

// quản lý phiếu sửa chữa
@WebServlet(urlPatterns = {"/admin/orders", "/admin/order-detail"})
public class QuanLyPhieuSuaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // danh sách và chi tiết phiếu
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        XeDAO xeDAO = new XeDAO();
        DichVuDAO dichVuDAO = new DichVuDAO();
        PhuTungDAO phuTungDAO = new PhuTungDAO();
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        SucKhoeXeDAO sucKhoeXeDAO = new SucKhoeXeDAO();
        DanhGiaDAO danhGiaDAO = new DanhGiaDAO();
        String duongDan = request.getServletPath();
        try {
            if ("/admin/order-detail".equals(duongDan)) {
                int phieuId = Integer.parseInt(request.getParameter("id"));
                PhieuSua phieu = phieuSuaDAO.layChiTiet(phieuId);
                if (phieu == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/orders");
                    return;
                }
                HoaDon hoaDon = hoaDonDAO.layTheoPhieuSua(phieuId);
                request.setAttribute("phieu", phieu);
                request.setAttribute("hoaDon", hoaDon);
                request.setAttribute("linkQr", MaQRThanhToan.linkAnh(phieu.getTongTien(), phieu.getMaPhieu()));
                request.setAttribute("linkQrCoBan", MaQRThanhToan.linkCoBan(phieu.getMaPhieu()));
                request.setAttribute("dsPhatSinh", phatSinhDAO.layTheoPhieu(phieu.getId()));
                if (sucKhoeXeDAO.daKiemTra(phieu.getId())) {
                    request.setAttribute("sucKhoeXe", sucKhoeXeDAO.layTheoPhieu(phieu.getId()));
                }
                request.setAttribute("danhGia", danhGiaDAO.layTheoPhieu(phieu.getId()));
                MaQRTheoDoi.ganVaoTrang(request, phieu.getMaPhieu());
                request.setAttribute("nganHang", MaQRThanhToan.NGAN_HANG);
                request.setAttribute("soTaiKhoan", MaQRThanhToan.SO_TAI_KHOAN);
                request.setAttribute("tenTaiKhoan", MaQRThanhToan.TEN_TAI_KHOAN);
                request.setAttribute("dsKyThuatVien", taiKhoanDAO.layTheoQuyen("MECHANIC"));
                request.setAttribute("tatCaDichVu", dichVuDAO.layDangHoatDong());
                request.setAttribute("tatCaPhuTung", phuTungDAO.layTatCa());
                request.getRequestDispatcher("/WEB-INF/views/admin/chitietphieu.jsp").forward(request, response);
            } else {
                String trangThai = request.getParameter("status");
                if (trangThai == null || !java.util.Set.of("ALL", "RECEIVED", "DIAGNOSING", "REPAIRING", "COMPLETED", "PAID")
                        .contains(trangThai)) {
                    trangThai = "ALL";
                }
                String q = PhanTrang.tuKhoa(request);
                int tong = phieuSuaDAO.demKetQua(trangThai, q);
                int trang = Math.min(PhanTrang.trangHienTai(request), PhanTrang.tongSoTrang(tong));
                request.setAttribute("locTrangThai", trangThai);
                request.setAttribute("q", q);
                request.setAttribute("dsPhieu",
                        phieuSuaDAO.timKiem(trangThai, q, PhanTrang.viTri(trang), PhanTrang.SO_DONG_MOI_TRANG));
                PhanTrang.ganVaoTrang(request, trang, tong, request.getContextPath() + "/admin/orders?status="
                        + PhanTrang.maHoa(trangThai) + "&q=" + PhanTrang.maHoa(q));
                request.setAttribute("dsXe", xeDAO.layTatCa());
                request.setAttribute("dsKyThuatVien", taiKhoanDAO.layTheoQuyen("MECHANIC"));
                request.getRequestDispatcher("/WEB-INF/views/admin/phieusua.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải phiếu sửa chữa: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/phieusua.jsp").forward(request, response);
        }
    }

    // tạo phiếu, cập nhật tiến độ, dịch vụ, phụ tùng
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        String hanhDong = request.getParameter("action");
        try {
            if ("createWalkIn".equals(hanhDong)) {
                int xeId = Integer.parseInt(request.getParameter("vehicleId"));
                String kyThuatVienStr = request.getParameter("mechanicId");
                Integer kyThuatVienId = (kyThuatVienStr != null && !kyThuatVienStr.isEmpty()) ? Integer.parseInt(kyThuatVienStr) : null;
                String chanDoan = request.getParameter("diagnosis");
                int idMoi = phieuSuaDAO.taoPhieuTrucTiep(xeId, kyThuatVienId, chanDoan);
                request.getSession().setAttribute("thongBao", "Tạo phiếu sửa chữa mới thành công!");
                response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + idMoi);
                return;
            }

            int phieuId = Integer.parseInt(request.getParameter("orderId"));
            String loi = null;

            if ("proposeExtra".equals(hanhDong)) {
                java.math.BigDecimal chiPhi = new java.math.BigDecimal(request.getParameter("estimatedCost").trim());
                model.TaiKhoan quanTri = (model.TaiKhoan) request.getSession().getAttribute("nguoiDung");
                loi = phatSinhDAO.themMoi(phieuId, request.getParameter("title"), request.getParameter("reason"), chiPhi, quanTri.getId());
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã gửi đề xuất phát sinh tới khách hàng.");
                }
            } else if ("updateProgress".equals(hanhDong)) {
                String kyThuatVienStr = request.getParameter("mechanicId");
                Integer kyThuatVienId = (kyThuatVienStr != null && !kyThuatVienStr.isEmpty()) ? Integer.parseInt(kyThuatVienStr) : null;
                String chanDoan = request.getParameter("diagnosis");
                String trangThai = request.getParameter("status");
                loi = phieuSuaDAO.capNhatTienDo(phieuId, kyThuatVienId, chanDoan, trangThai);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã cập nhật phiếu sửa chữa.");
                }
            } else if ("addService".equals(hanhDong)) {
                int dichVuId = Integer.parseInt(request.getParameter("serviceId"));
                int soLuong = Integer.parseInt(request.getParameter("quantity"));
                loi = phieuSuaDAO.themDichVu(phieuId, dichVuId, soLuong);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã thêm dịch vụ vào phiếu.");
                }
            } else if ("removeService".equals(hanhDong)) {
                int mucId = Integer.parseInt(request.getParameter("itemId"));
                loi = phieuSuaDAO.xoaDichVu(mucId, phieuId);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã xóa dịch vụ.");
                }
            } else if ("addPart".equals(hanhDong)) {
                int phuTungId = Integer.parseInt(request.getParameter("partId"));
                int soLuong = Integer.parseInt(request.getParameter("quantity"));
                loi = phieuSuaDAO.themPhuTung(phieuId, phuTungId, soLuong);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã xuất phụ tùng và cập nhật tồn kho.");
                }
            } else if ("removePart".equals(hanhDong)) {
                int mucId = Integer.parseInt(request.getParameter("itemId"));
                loi = phieuSuaDAO.xoaPhuTung(mucId, phieuId);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã hoàn trả phụ tùng về kho.");
                }
            }

            if (loi != null) {
                request.getSession().setAttribute("thongBaoLoi", loi);
            }
            response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + phieuId);
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi xử lý: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }
}
