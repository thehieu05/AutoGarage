package controller;

import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DichVu;

import java.io.IOException;
import java.math.BigDecimal;

// quản lý dịch vụ
@WebServlet("/admin/services")
public class QuanLyDichVuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // hiển thị danh sách dịch vụ
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DichVuDAO dichVuDAO = new DichVuDAO();
        try {
            request.setAttribute("dsDichVu", dichVuDAO.layTatCa());
            String suaId = request.getParameter("editId");
            if (suaId != null && !suaId.isEmpty()) {
                request.setAttribute("dichVuSua", dichVuDAO.layTheoId(Integer.parseInt(suaId)));
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải danh mục dịch vụ: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/dichvu.jsp").forward(request, response);
    }

    // thêm, sửa, xóa dịch vụ
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DichVuDAO dichVuDAO = new DichVuDAO();
        String hanhDong = request.getParameter("action");
        try {
            if ("delete".equals(hanhDong)) {
                int id = Integer.parseInt(request.getParameter("id"));
                dichVuDAO.xoa(id);
                request.getSession().setAttribute("thongBao", "Đã xóa dịch vụ.");
            } else {
                DichVu s = new DichVu();
                String idChuoi = request.getParameter("id");
                if (idChuoi != null && !idChuoi.isEmpty()) {
                    s.setId(Integer.parseInt(idChuoi));
                }
                s.setMaDichVu(request.getParameter("serviceCode"));
                s.setTen(request.getParameter("name"));
                s.setNhom(request.getParameter("category"));
                s.setMoTa(request.getParameter("description"));
                s.setDonGia(new BigDecimal(request.getParameter("price")));
                s.setThoiGianDuKien(Integer.parseInt(request.getParameter("estimatedMinutes")));
                s.setHoatDong("1".equals(request.getParameter("isActive")) || "on".equals(request.getParameter("isActive")));

                String loi = dichVuDAO.luuDichVu(s);
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao", "Lưu thông tin dịch vụ thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Không thể thực hiện (có thể mã bị trùng hoặc đang được sử dụng): " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/services");
    }
}
