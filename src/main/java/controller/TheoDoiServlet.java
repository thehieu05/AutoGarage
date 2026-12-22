package controller;

import dal.SucKhoeXeDAO;
import dal.PhieuSuaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.PhieuSua;

import java.io.IOException;

// tra cứu tiến độ bằng mã QR
@WebServlet("/track")
public class TheoDoiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // kiểm tra mã rồi hiển thị tiến độ
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        SucKhoeXeDAO sucKhoeXeDAO = new SucKhoeXeDAO();
        String code = request.getParameter("code");
        String maBaoVe = request.getParameter("t");
        try {
            if (!MaQRTheoDoi.hopLe(code, maBaoVe)) {
                request.setAttribute("loiTraCuu", "Mã tra cứu không hợp lệ. Vui lòng quét lại mã QR trên phiếu sửa chữa.");
            } else {
                PhieuSua phieu = phieuSuaDAO.layTheoMa(code);
                if (phieu == null) {
                    request.setAttribute("loiTraCuu", "Không tìm thấy phiếu sửa chữa " + code + ".");
                } else {
                    request.setAttribute("phieu", phieu);
                    if (sucKhoeXeDAO.daKiemTra(phieu.getId())) {
                        request.setAttribute("sucKhoeXe", sucKhoeXeDAO.layTheoPhieu(phieu.getId()));
                    }
                }
            }
        } catch (RuntimeException e) {
            request.setAttribute("loiTraCuu", "Hệ thống đang bận, vui lòng thử lại sau.");
        }
        request.getRequestDispatcher("/WEB-INF/views/theodoi.jsp").forward(request, response);
    }
}
