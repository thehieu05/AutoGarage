package controller;

import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DichVu;

import java.io.IOException;
import java.util.List;

// trang chủ
@WebServlet(urlPatterns = {"", "/home"})
public class TrangChuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // lấy dịch vụ hiển thị trang chủ
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            DichVuDAO dichVuDAO = new DichVuDAO();
            List<DichVu> dsDichVu = dichVuDAO.layDangHoatDong();
            request.setAttribute("dsDichVu", dsDichVu);
        } catch (Exception e) {
            request.setAttribute("loiKetNoi", e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/trangchu.jsp").forward(request, response);
    }
}
