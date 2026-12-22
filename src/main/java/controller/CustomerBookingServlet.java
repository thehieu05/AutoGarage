package controller;

import dal.AppointmentDAO;
import dal.ServiceDAO;
import dal.VehicleDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/customer/booking", "/customer/appointments"})
public class CustomerBookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        VehicleDAO vehicleDAO = new VehicleDAO();
        ServiceDAO serviceDAO = new ServiceDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        String path = request.getServletPath();
        try {
            if ("/customer/booking".equals(path)) {
                request.setAttribute("vehicles", vehicleDAO.getByCustomerId(user.getId()));
                request.setAttribute("services", serviceDAO.getAllActive());
                request.setAttribute("minDate", LocalDate.now().toString());
                String preServiceId = request.getParameter("serviceId");
                if (preServiceId != null && !preServiceId.isEmpty()) {
                    try {
                        request.setAttribute("preselectedServiceId", Integer.parseInt(preServiceId));
                    } catch (NumberFormatException ignored) {
                    }
                }
                // Dat lich 1 cham tu nhac bao duong / chatbot: dien san xe va mo ta trieu chung
                String preVehicleId = request.getParameter("vehicleId");
                if (preVehicleId != null && preVehicleId.matches("\\d+")) {
                    request.setAttribute("preselectedVehicleId", Integer.parseInt(preVehicleId));
                }
                String preNotes = request.getParameter("notes");
                if (preNotes != null && !preNotes.isBlank()) {
                    request.setAttribute("prefilledNotes", preNotes.length() > 500 ? preNotes.substring(0, 500) : preNotes);
                }
                request.getRequestDispatcher("/WEB-INF/views/customer/booking.jsp").forward(request, response);
            } else {
                request.setAttribute("appointments", appointmentDAO.getByCustomerId(user.getId()));
                request.getRequestDispatcher("/WEB-INF/views/customer/my-appointments.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/customer/my-appointments.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        String action = request.getParameter("action");

        try {
            if ("cancel".equals(action)) {
                int appointmentId = Integer.parseInt(request.getParameter("appointmentId"));
                String error = appointmentDAO.cancelByCustomer(appointmentId, user.getId());
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess", "Đã hủy lịch hẹn thành công.");
                }
                response.sendRedirect(request.getContextPath() + "/customer/appointments");
                return;
            }

            int vehicleId = Integer.parseInt(request.getParameter("vehicleId"));
            Date appointmentDate = Date.valueOf(request.getParameter("appointmentDate"));
            String timeSlot = request.getParameter("timeSlot");
            String notes = request.getParameter("notes");
            String[] serviceParamValues = request.getParameterValues("serviceIds");

            List<Integer> serviceIds = new ArrayList<>();
            if (serviceParamValues != null) {
                for (String s : serviceParamValues) {
                    serviceIds.add(Integer.parseInt(s));
                }
            }

            String error = appointmentDAO.bookAppointment(
                    user.getId(), vehicleId, appointmentDate, timeSlot, notes, serviceIds);
            if (error != null) {
                request.getSession().setAttribute("flashError", error);
                response.sendRedirect(request.getContextPath() + "/customer/booking");
            } else {
                request.getSession().setAttribute("flashSuccess", "Đặt lịch sửa chữa thành công! Gara sẽ sớm xác nhận.");
                response.sendRedirect(request.getContextPath() + "/customer/appointments");
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Thông tin đặt lịch không hợp lệ: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/customer/booking");
        }
    }
}
