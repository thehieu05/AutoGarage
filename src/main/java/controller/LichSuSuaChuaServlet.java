package controller;

import dal.DanhGiaDAO;
import dal.SucKhoeXeDAO;
import dal.PhatSinhDAO;
import dal.HoaDonDAO;
import dal.PhieuSuaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HoaDon;
import model.PhieuSua;
import model.TaiKhoan;

import java.io.IOException;
import java.sql.SQLException;

// lịch sử sửa chữa của khách
@WebServlet("/customer/history")
public class LichSuSuaChuaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // danh sách và chi tiết phiếu của khách
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        SucKhoeXeDAO sucKhoeXeDAO = new SucKhoeXeDAO();
        DanhGiaDAO danhGiaDAO = new DanhGiaDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String phieuIdStr = request.getParameter("orderId");

        try {
            if (phieuIdStr != null && !phieuIdStr.isEmpty()) {
                int phieuId = Integer.parseInt(phieuIdStr);
                PhieuSua chiTiet = phieuSuaDAO.layChiTiet(phieuId);
                if (chiTiet != null && chiTiet.getKhachHangId() == nguoiDung.getId()) {
                    request.setAttribute("phieuDangXem", chiTiet);
                    HoaDon inv = hoaDonDAO.layTheoPhieuSua(phieuId);
                    request.setAttribute("hoaDonDangXem", inv);
                    request.setAttribute("dsPhatSinh", phatSinhDAO.layTheoPhieu(phieuId));
                    if (sucKhoeXeDAO.daKiemTra(phieuId)) {
                        request.setAttribute("sucKhoeXe", sucKhoeXeDAO.layTheoPhieu(phieuId));
                    }
                    request.setAttribute("danhGia", danhGiaDAO.layTheoPhieu(phieuId));
                    MaQRTheoDoi.ganVaoTrang(request, chiTiet.getMaPhieu());
                    // chưa thanh toán thì hiện QR
                    if ("COMPLETED".equals(chiTiet.getTrangThai())) {
                        request.setAttribute("linkQr", MaQRThanhToan.linkAnh(chiTiet.getTongTien(), chiTiet.getMaPhieu()));
                        request.setAttribute("nganHang", MaQRThanhToan.NGAN_HANG);
                        request.setAttribute("soTaiKhoan", MaQRThanhToan.SO_TAI_KHOAN);
                        request.setAttribute("tenTaiKhoan", MaQRThanhToan.TEN_TAI_KHOAN);
                    }
                }
            }
            request.setAttribute("dsPhieu", phieuSuaDAO.layTheoKhachHang(nguoiDung.getId()));
            request.setAttribute("soChoDuyet", phatSinhDAO.demChoDuyet(nguoiDung.getId()));
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải lịch sử sửa chữa: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/lichsu.jsp").forward(request, response);
    }

    // duyệt phát sinh, gửi đánh giá
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        DanhGiaDAO danhGiaDAO = new DanhGiaDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String hanhDong = request.getParameter("action");
        String phieuId = request.getParameter("orderId");
        try {
            String loi;
            String thanhCong;
            if ("approve".equals(hanhDong) || "reject".equals(hanhDong)) {
                int phatSinhId = Integer.parseInt(request.getParameter("approvalId"));
                boolean ok = "approve".equals(hanhDong);
                loi = phatSinhDAO.phanHoi(phatSinhId, nguoiDung.getId(), ok, request.getParameter("note"));
                thanhCong = ok ? "Đã đồng ý hạng mục phát sinh. Kỹ thuật viên sẽ tiến hành sửa."
                             : "Đã từ chối hạng mục phát sinh. Gara sẽ không thực hiện hạng mục này.";
            } else if ("review".equals(hanhDong)) {
                int soSao = Integer.parseInt(request.getParameter("rating"));
                loi = danhGiaDAO.themMoi(Integer.parseInt(phieuId), nguoiDung.getId(), soSao, request.getParameter("comment"));
                thanhCong = "Cảm ơn bạn đã đánh giá dịch vụ! ⭐";
            } else {
                loi = "Thao tác không hợp lệ.";
                thanhCong = null;
            }
            request.getSession().setAttribute(loi == null ? "thongBao" : "thongBaoLoi", loi == null ? thanhCong : loi);
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("thongBaoLoi", "Dữ liệu gửi lên không hợp lệ.");
        } catch (SQLException e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi xử lý: " + e.getMessage());
        }
        String back = request.getContextPath() + "/customer/history"
                + (phieuId != null && phieuId.matches("\\d+") ? "?orderId=" + phieuId : "");
        response.sendRedirect(back);
    }
}
