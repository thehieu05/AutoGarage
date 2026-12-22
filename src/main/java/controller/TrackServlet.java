package controller;

import dal.InspectionDAO;
import dal.RepairOrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RepairOrder;

import java.io.IOException;

/**
 * Trang tra cuu tien do sua chua cong khai (mo bang ma QR tren phieu / hoa don).
 * Khong can dang nhap nhung bat buoc dung token -> chi nguoi cam phieu moi xem duoc.
 * GET /track?code=RO-...&t=token
 */
@WebServlet("/track")
public class TrackServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        InspectionDAO inspectionDAO = new InspectionDAO();
        String code = request.getParameter("code");
        String token = request.getParameter("t");
        try {
            if (!TrackingHelper.isValid(code, token)) {
                request.setAttribute("trackError", "Mã tra cứu không hợp lệ. Vui lòng quét lại mã QR trên phiếu sửa chữa.");
            } else {
                RepairOrder order = repairOrderDAO.getByCode(code);
                if (order == null) {
                    request.setAttribute("trackError", "Không tìm thấy phiếu sửa chữa " + code + ".");
                } else {
                    request.setAttribute("order", order);
                    if (inspectionDAO.hasInspection(order.getId())) {
                        request.setAttribute("inspection", inspectionDAO.getByOrderId(order.getId()));
                    }
                }
            }
        } catch (RuntimeException e) {
            request.setAttribute("trackError", "Hệ thống đang bận, vui lòng thử lại sau.");
        }
        request.getRequestDispatcher("/WEB-INF/views/track.jsp").forward(request, response);
    }
}
