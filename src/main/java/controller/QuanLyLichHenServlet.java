package controller;

import dal.LichHenDAO;
import dal.PhieuSuaDAO;
import dal.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// quản lý lịch hẹn
@WebServlet("/admin/appointments")
public class QuanLyLichHenServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // hiển thị danh sách lịch hẹn
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LichHenDAO lichHenDAO = new LichHenDAO();
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        String trangThai = request.getParameter("status");
        if (trangThai == null || trangThai.isEmpty()) {
            trangThai = "ALL";
        }
        try {
            request.setAttribute("locTrangThai", trangThai);
            request.setAttribute("dsLichHen", lichHenDAO.layTatCa(trangThai));
            request.setAttribute("dsKyThuatVien", taiKhoanDAO.layTheoQuyen("MECHANIC"));
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải lịch hẹn: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/lichhen.jsp").forward(request, response);
    }

    // xác nhận, hủy, tiếp nhận xe
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LichHenDAO lichHenDAO = new LichHenDAO();
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        String hanhDong = request.getParameter("action");
        int lichHenId = Integer.parseInt(request.getParameter("appointmentId"));

        try {
            if ("confirm".equals(hanhDong)) {
                lichHenDAO.doiTrangThai(lichHenId, "CONFIRMED");
                request.getSession().setAttribute("thongBao", "Đã xác nhận lịch hẹn.");
            } else if ("cancel".equals(hanhDong)) {
                lichHenDAO.doiTrangThai(lichHenId, "CANCELLED");
                request.getSession().setAttribute("thongBao", "Đã hủy lịch hẹn.");
            } else if ("checkin".equals(hanhDong)) {
                String kyThuatVienStr = request.getParameter("mechanicId");
                Integer kyThuatVienId = (kyThuatVienStr != null && !kyThuatVienStr.isEmpty()) ? Integer.parseInt(kyThuatVienStr) : null;
                int phieuId = phieuSuaDAO.taoTuLichHen(lichHenId, kyThuatVienId);
                request.getSession().setAttribute("thongBao", "Đã tiếp nhận xe và lập phiếu sửa chữa thành công!");
                response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + phieuId);
                return;
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi xử lý lịch hẹn: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/appointments");
    }
}
