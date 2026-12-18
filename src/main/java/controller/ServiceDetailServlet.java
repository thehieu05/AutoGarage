package controller;

import dal.ServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/service-detail")
public class ServiceDetailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ServiceDAO serviceDAO = new ServiceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Service service = serviceDAO.findById(id);
            if (service == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            List<Service> allActive = serviceDAO.findAllActive();
            List<Service> related = new ArrayList<>();
            for (Service s : allActive) {
                if (s.getId() != service.getId()) {
                    related.add(s);
                }
            }

            request.setAttribute("service", service);
            request.setAttribute("relatedServices", related);
            request.setAttribute("checklistSteps", buildChecklist(service));
            request.setAttribute("warrantyText", resolveWarranty(service));
            request.setAttribute("recommendedInterval", resolveInterval(service));
            request.getRequestDispatcher("/WEB-INF/views/service-detail.jsp").forward(request, response);
        } catch (NumberFormatException | SQLException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }

    private List<String> buildChecklist(Service s) {
        String cat = s.getCategory() != null ? s.getCategory().toLowerCase() : "";
        if (cat.contains("bảo dưỡng")) {
            return Arrays.asList(
                "Tiếp nhận xe, kiểm tra tổng quan ngoại thất, bảng đồng hồ taplo và ghi nhận số km (ODO).",
                "Xả dầu động cơ cũ, thay lọc dầu (nếu đến mốc) và châm dầu tổng hợp đúng cấp độ nhớt khuyến cáo.",
                "Kiểm tra & vệ sinh lọc gió động cơ, lọc gió điều hòa, nước làm mát, dầu phanh và nước rửa kính.",
                "Kiểm tra áp suất 4 lốp, độ mòn hoa lốp, hệ thống chiếu sáng, còi và cần gạt mưa.",
                "Chạy thử nghiệm thu, cài đặt lại nhắc lịch bảo dưỡng và bàn giao xe sạch sẽ cho khách hàng."
            );
        }
        if (cat.contains("phanh") || cat.contains("gầm")) {
            return Arrays.asList(
                "Đưa xe lên cầu nâng thủy lực, tháo kiểm tra 4 bánh xe và hệ thống treo gầm.",
                "Đo độ dày má phanh, kiểm tra độ đảo đĩa phanh, ống dẫn dầu phanh và pít-tông heo phanh.",
                "Vệ sinh cụm phanh bằng dung dịch chuyên dụng, tra mỡ chịu nhiệt chốt trượt phanh.",
                "Cân bằng động bánh xe hoặc căn chỉnh góc đặt bánh xe bằng thiết bị đo laser chính xác.",
                "Kiểm tra lực phanh thực tế và chạy thử trên đường đảm bảo vận hành êm ái, an toàn."
            );
        }
        if (cat.contains("điện") || cat.contains("điều hòa")) {
            return Arrays.asList(
                "Đo nhiệt độ cửa gió điều hòa, kiểm tra áp suất cao áp & hạ áp trên đường ống gas.",
                "Kiểm tra tình trạng ắc quy (điện áp nguội, dòng khởi động CCA) và dòng sạc máy phát điện.",
                "Vệ sinh giàn lạnh nội soi không cần tháo taplo, khử khuẩn nấm mốc và thay lọc gió cabin.",
                "Hút chân không hệ thống lạnh, kiểm tra rò rỉ và nạp bổ sung gas lạnh R134a tinh khiết đúng định lượng.",
                "Vận hành kiểm tra độ lạnh sâu và kiểm tra toàn bộ hệ thống điện phụ trợ trước khi bàn giao."
            );
        }
        if (cat.contains("động cơ")) {
            return Arrays.asList(
                "Kết nối máy chẩn đoán chuyên dụng OBD-II đọc toàn bộ mã lỗi lưu trong hộp điều khiển ECU.",
                "Phân tích dữ liệu cảm biến trực tiếp (Live Data): cảm biến oxy, lưu lượng khí nạp, áp suất nhiên liệu.",
                "Kiểm tra thực tế bugi đánh lửa, bô-bin, họng ga, kim phun và đường ống chân không.",
                "Đưa ra phương án khắc phục triệt để, báo giá minh bạch nếu cần thay thế linh kiện.",
                "Xóa mã lỗi, reset ECU và chạy thử kiểm tra hiệu suất vận hành ổn định của động cơ."
            );
        }
        if (cat.contains("sơn")) {
            return Arrays.asList(
                "Rửa sạch khu vực xử lý, đánh giá mức độ trầy xước hoặc móp méo bề mặt thân vỏ.",
                "Làm nền, gò phục hồi form chuẩn và bả matit phẳng mịn bằng công nghệ sấy hồng ngoại.",
                "Pha màu sơn vi tính chuẩn 100% theo mã màu nhà sản xuất ô tô.",
                "Phun sơn lót, sơn màu và phủ bóng 2K trong phòng sơn hấp kín chống bụi tiêu chuẩn.",
                "Đánh bóng hiệu chỉnh bề mặt sơn tạo độ bóng gương sâu và kiểm tra dưới đèn soi màu chuyên dụng."
            );
        }
        return Arrays.asList(
            "Tiếp nhận phương tiện và kiểm tra tình trạng thực tế cùng khách hàng.",
            "Chẩn đoán kỹ thuật chi tiết và tư vấn phương án tối ưu chi phí.",
            "Thực hiện sửa chữa theo đúng quy trình kỹ thuật tiêu chuẩn của xưởng.",
            "Kiểm tra chất lượng (KCS) và chạy thử nghiệm thu trước khi bàn giao xe."
        );
    }

    private String resolveWarranty(Service s) {
        String cat = s.getCategory() != null ? s.getCategory().toLowerCase() : "";
        if (cat.contains("sơn")) {
            return "Bảo hành màu sơn 12 tháng không bong tróc, phai màu";
        }
        if (cat.contains("điện") || cat.contains("điều hòa")) {
            return "Bảo hành kỹ thuật 06 tháng (12 tháng với bình ắc quy thay mới)";
        }
        return "Bảo hành dịch vụ & phụ tùng chính hãng 06 – 12 tháng hoặc 10.000 km";
    }

    private String resolveInterval(Service s) {
        String cat = s.getCategory() != null ? s.getCategory().toLowerCase() : "";
        if (cat.contains("bảo dưỡng")) {
            return "Khuyến nghị mỗi 5.000 km hoặc 6 tháng sử dụng";
        }
        if (cat.contains("phanh") || cat.contains("gầm")) {
            return "Khuyến nghị kiểm tra mỗi 10.000 – 20.000 km";
        }
        if (cat.contains("điều hòa")) {
            return "Khuyến nghị vệ sinh mỗi 12 tháng hoặc trước mùa nắng nóng";
        }
        return "Thực hiện ngay khi có dấu hiệu bất thường hoặc theo khuyến cáo hãng";
    }
}
