package controller;

import dal.XeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.TaiKhoan;
import model.Xe;

import java.io.IOException;

// quản lý xe của khách
@WebServlet("/customer/vehicles")
public class XeCuaToiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // hiển thị danh sách xe
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        XeDAO xeDAO = new XeDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        try {
            request.setAttribute("dsXe", xeDAO.layTheoKhachHang(nguoiDung.getId()));
            // lấy id gói bảo dưỡng nhỏ và lớn
            for (model.DichVu s : new dal.DichVuDAO().layDangHoatDong()) {
                String ten = s.getTen() == null ? "" : s.getTen();
                if (ten.contains("40.000")) {
                    request.setAttribute("dichVuLonId", s.getId());
                } else if (ten.contains("5.000")) {
                    request.setAttribute("dichVuNhoId", s.getId());
                }
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải danh sách xe: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/xecuatoi.jsp").forward(request, response);
    }

    // thêm, sửa, xóa xe
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        XeDAO xeDAO = new XeDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String hanhDong = request.getParameter("action");

        try {
            if ("delete".equals(hanhDong)) {
                int id = Integer.parseInt(request.getParameter("id"));
                xeDAO.xoa(id, nguoiDung.getId());
                request.getSession().setAttribute("thongBao", "Đã xóa xe khỏi danh sách.");
            } else {
                Xe v = new Xe();
                v.setKhachHangId(nguoiDung.getId());
                String idChuoi = request.getParameter("id");
                if (idChuoi != null && !idChuoi.isEmpty()) {
                    v.setId(Integer.parseInt(idChuoi));
                }
                v.setBienSo(request.getParameter("licensePlate"));
                v.setHangXe(request.getParameter("brand"));
                v.setDongXe(request.getParameter("model"));
                v.setNamSanXuat(Integer.parseInt(request.getParameter("manufactureYear")));
                v.setMauSac(request.getParameter("color"));
                String soKmStr = request.getParameter("mileage");
                v.setSoKm((soKmStr != null && !soKmStr.isEmpty()) ? Integer.parseInt(soKmStr) : 0);

                boolean laSua = v.getId() > 0;
                String loi = laSua ? xeDAO.suaXe(v) : xeDAO.themXe(v);
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao",
                            laSua ? "Cập nhật thông tin xe thành công!" : "Thêm xe mới thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Không thể thực hiện thao tác: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/customer/vehicles");
    }
}
