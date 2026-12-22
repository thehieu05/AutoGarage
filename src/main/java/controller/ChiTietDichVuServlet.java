package controller;

import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DichVu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// chi tiết dịch vụ
@WebServlet("/service-detail")
public class ChiTietDichVuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // lấy thông tin dịch vụ và dịch vụ liên quan
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DichVuDAO dichVuDAO = new DichVuDAO();
        String idChuoi = request.getParameter("id");
        if (idChuoi == null || idChuoi.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        try {
            int id = Integer.parseInt(idChuoi);
            DichVu dichVu = dichVuDAO.layTheoId(id);
            if (dichVu == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            List<DichVu> dangHoatDong = dichVuDAO.layDangHoatDong();
            List<DichVu> lienQuan = new ArrayList<>();
            for (DichVu s : dangHoatDong) {
                if (s.getId() != dichVu.getId()) {
                    lienQuan.add(s);
                }
            }

            request.setAttribute("dichVu", dichVu);
            request.setAttribute("dichVuLienQuan", lienQuan);
            request.setAttribute("cacBuoc", taoCacBuoc(dichVu));
            request.setAttribute("baoHanh", layBaoHanh(dichVu));
            request.setAttribute("chuKy", layChuKy(dichVu));
            request.getRequestDispatcher("/WEB-INF/views/chitietdichvu.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }

    // các bước thực hiện theo nhóm dịch vụ
    private List<String> taoCacBuoc(DichVu s) {
        String loaiDichVu = s.getNhom() != null ? s.getNhom().toLowerCase() : "";
        if (loaiDichVu.contains("bảo dưỡng")) {
            return Arrays.asList(
                "Tiếp nhận xe, kiểm tra tổng quan ngoại thất, bảng đồng hồ taplo và ghi nhận số km (ODO).",
                "Xả dầu động cơ cũ, thay lọc dầu (nếu đến mốc) và châm dầu tổng hợp đúng cấp độ nhớt khuyến cáo.",
                "Kiểm tra & vệ sinh lọc gió động cơ, lọc gió điều hòa, nước làm mát, dầu phanh và nước rửa kính.",
                "Kiểm tra áp suất 4 lốp, độ mòn hoa lốp, hệ thống chiếu sáng, còi và cần gạt mưa.",
                "Chạy thử nghiệm thu, cài đặt lại nhắc lịch bảo dưỡng và bàn giao xe sạch sẽ cho khách hàng."
            );
        }
        if (loaiDichVu.contains("phanh") || loaiDichVu.contains("gầm")) {
            return Arrays.asList(
                "Đưa xe lên cầu nâng thủy lực, tháo kiểm tra 4 bánh xe và hệ thống treo gầm.",
                "Đo độ dày má phanh, kiểm tra độ đảo đĩa phanh, ống dẫn dầu phanh và pít-tông heo phanh.",
                "Vệ sinh cụm phanh bằng dung dịch chuyên dụng, tra mỡ chịu nhiệt chốt trượt phanh.",
                "Cân bằng động bánh xe hoặc căn chỉnh góc đặt bánh xe bằng thiết bị đo laser chính xác.",
                "Kiểm tra lực phanh thực tế và chạy thử trên đường đảm bảo vận hành êm ái, an toàn."
            );
        }
        if (loaiDichVu.contains("điện") || loaiDichVu.contains("điều hòa")) {
            return Arrays.asList(
                "Đo nhiệt độ cửa gió điều hòa, kiểm tra áp suất cao áp & hạ áp trên đường ống gas.",
                "Kiểm tra tình trạng ắc quy (điện áp nguội, dòng khởi động CCA) và dòng sạc máy phát điện.",
                "Vệ sinh giàn lạnh nội soi không cần tháo taplo, khử khuẩn nấm mốc và thay lọc gió cabin.",
                "Hút chân không hệ thống lạnh, kiểm tra rò rỉ và nạp bổ sung gas lạnh R134a tinh khiết đúng định lượng.",
                "Vận hành kiểm tra độ lạnh sâu và kiểm tra toàn bộ hệ thống điện phụ trợ trước khi bàn giao."
            );
        }
        if (loaiDichVu.contains("động cơ")) {
            return Arrays.asList(
                "Kết nối máy chẩn đoán chuyên dụng OBD-II đọc toàn bộ mã lỗi lưu trong hộp điều khiển ECU.",
                "Phân tích dữ liệu cảm biến trực tiếp (Live Data): cảm biến oxy, lưu lượng khí nạp, áp suất nhiên liệu.",
                "Kiểm tra thực tế bugi đánh lửa, bô-bin, họng ga, kim phun và đường ống chân không.",
                "Đưa ra phương án khắc phục triệt để, báo giá minh bạch nếu cần thay thế linh kiện.",
                "Xóa mã lỗi, reset ECU và chạy thử kiểm tra hiệu suất vận hành ổn định của động cơ."
            );
        }
        if (loaiDichVu.contains("sơn")) {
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

    // thời gian bảo hành
    private String layBaoHanh(DichVu s) {
        String loaiDichVu = s.getNhom() != null ? s.getNhom().toLowerCase() : "";
        if (loaiDichVu.contains("sơn")) {
            return "Bảo hành màu sơn 12 tháng không bong tróc, phai màu";
        }
        if (loaiDichVu.contains("điện") || loaiDichVu.contains("điều hòa")) {
            return "Bảo hành kỹ thuật 06 tháng (12 tháng với bình ắc quy thay mới)";
        }
        return "Bảo hành dịch vụ & phụ tùng chính hãng 06 – 12 tháng hoặc 10.000 km";
    }

    // khi nào nên làm lại dịch vụ
    private String layChuKy(DichVu s) {
        String loaiDichVu = s.getNhom() != null ? s.getNhom().toLowerCase() : "";
        if (loaiDichVu.contains("bảo dưỡng")) {
            return "Khuyến nghị mỗi 5.000 km hoặc 6 tháng sử dụng";
        }
        if (loaiDichVu.contains("phanh") || loaiDichVu.contains("gầm")) {
            return "Khuyến nghị kiểm tra mỗi 10.000 – 20.000 km";
        }
        if (loaiDichVu.contains("điều hòa")) {
            return "Khuyến nghị vệ sinh mỗi 12 tháng hoặc trước mùa nắng nóng";
        }
        return "Thực hiện ngay khi có dấu hiệu bất thường hoặc theo khuyến cáo hãng";
    }
}
