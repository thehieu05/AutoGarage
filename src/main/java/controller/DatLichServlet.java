package controller;

import dal.LichHenDAO;
import dal.DichVuDAO;
import dal.XeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.TaiKhoan;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// khách đặt lịch và xem lịch hẹn
@WebServlet(urlPatterns = {"/customer/booking", "/customer/appointments"})
public class DatLichServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // mở form đặt lịch, danh sách lịch hẹn
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LichHenDAO lichHenDAO = new LichHenDAO();
        XeDAO xeDAO = new XeDAO();
        DichVuDAO dichVuDAO = new DichVuDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String duongDan = request.getServletPath();
        try {
            if ("/customer/booking".equals(duongDan)) {
                request.setAttribute("dsXe", xeDAO.layTheoKhachHang(nguoiDung.getId()));
                request.setAttribute("dsDichVu", dichVuDAO.layDangHoatDong());
                request.setAttribute("ngayNhoNhat", LocalDate.now().toString());
                String dichVuSan = request.getParameter("serviceId");
                if (dichVuSan != null && !dichVuSan.isEmpty()) {
                    try {
                        request.setAttribute("dichVuChonSan", Integer.parseInt(dichVuSan));
                    } catch (NumberFormatException boQua) {
                    }
                }
                // điền sẵn xe và mô tả
                String xeSan = request.getParameter("vehicleId");
                if (xeSan != null && xeSan.matches("\\d+")) {
                    request.setAttribute("xeChonSan", Integer.parseInt(xeSan));
                }
                String ghiChuSan = request.getParameter("notes");
                if (ghiChuSan != null && !ghiChuSan.isBlank()) {
                    request.setAttribute("ghiChuSan", ghiChuSan.length() > 500 ? ghiChuSan.substring(0, 500) : ghiChuSan);
                }
                request.getRequestDispatcher("/WEB-INF/views/customer/datlich.jsp").forward(request, response);
            } else {
                request.setAttribute("dsLichHen", lichHenDAO.layTheoKhachHang(nguoiDung.getId()));
                request.getRequestDispatcher("/WEB-INF/views/customer/lichhencuatoi.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/customer/lichhencuatoi.jsp").forward(request, response);
        }
    }

    // đặt lịch, hủy lịch
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LichHenDAO lichHenDAO = new LichHenDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String hanhDong = request.getParameter("action");

        try {
            if ("cancel".equals(hanhDong)) {
                int lichHenId = Integer.parseInt(request.getParameter("appointmentId"));
                String loi = lichHenDAO.khachHuyLich(lichHenId, nguoiDung.getId());
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao", "Đã hủy lịch hẹn thành công.");
                }
                response.sendRedirect(request.getContextPath() + "/customer/appointments");
                return;
            }

            int xeId = Integer.parseInt(request.getParameter("vehicleId"));
            Date ngayHen = Date.valueOf(request.getParameter("appointmentDate"));
            String khungGio = request.getParameter("timeSlot");
            String ghiChu = request.getParameter("notes");
            String[] dichVuChon = request.getParameterValues("serviceIds");

            List<Integer> dsDichVuId = new ArrayList<>();
            if (dichVuChon != null) {
                for (String s : dichVuChon) {
                    dsDichVuId.add(Integer.parseInt(s));
                }
            }

            String loi = lichHenDAO.datLich(
                    nguoiDung.getId(), xeId, ngayHen, khungGio, ghiChu, dsDichVuId);
            if (loi != null) {
                request.getSession().setAttribute("thongBaoLoi", loi);
                response.sendRedirect(request.getContextPath() + "/customer/booking");
            } else {
                request.getSession().setAttribute("thongBao", "Đặt lịch sửa chữa thành công! Gara sẽ sớm xác nhận.");
                response.sendRedirect(request.getContextPath() + "/customer/appointments");
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Thông tin đặt lịch không hợp lệ: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/customer/booking");
        }
    }
}
