package controller;

import dal.VehicleDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import model.Vehicle;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/customer/vehicles")
public class CustomerVehicleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final VehicleDAO vehicleDAO = new VehicleDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("currentUser");
        try {
            request.setAttribute("vehicles", vehicleDAO.findByCustomerId(user.getId()));
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải danh sách xe: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/vehicles.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("currentUser");
        String action = request.getParameter("action");

        try {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                vehicleDAO.delete(id, user.getId());
                request.getSession().setAttribute("flashSuccess", "Đã xóa xe khỏi danh sách.");
            } else {
                Vehicle v = new Vehicle();
                v.setCustomerId(user.getId());
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    v.setId(Integer.parseInt(idStr));
                }
                v.setLicensePlate(request.getParameter("licensePlate"));
                v.setBrand(request.getParameter("brand"));
                v.setModel(request.getParameter("model"));
                v.setManufactureYear(Integer.parseInt(request.getParameter("manufactureYear")));
                v.setColor(request.getParameter("color"));
                String mileageStr = request.getParameter("mileage");
                v.setMileage((mileageStr != null && !mileageStr.isEmpty()) ? Integer.parseInt(mileageStr) : 0);

                String error = (v.getId() > 0) ? vehicleDAO.updateVehicle(v) : vehicleDAO.addVehicle(v);
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess",
                            v.getId() > 0 ? "Cập nhật thông tin xe thành công!" : "Thêm xe mới thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Không thể thực hiện thao tác: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/customer/vehicles");
    }
}
