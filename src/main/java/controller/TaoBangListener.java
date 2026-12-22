package controller;

import dal.DBContext;
import dal.TaoBangDAO;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.SQLException;

// tự tạo bảng còn thiếu khi chạy web
@WebListener
public class TaoBangListener implements ServletContextListener {

    // chạy khi web khởi động
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            new TaoBangDAO().taoBangConThieu();
            sce.getServletContext().log("[AutoGarage] Kiem tra & nang cap CSDL: OK");
        } catch (SQLException | RuntimeException e) {
            sce.getServletContext().log("[AutoGarage] Khong nang cap duoc CSDL: " + e.getMessage());
        } finally {
            DBContext.closeConnection();
        }
    }
}
