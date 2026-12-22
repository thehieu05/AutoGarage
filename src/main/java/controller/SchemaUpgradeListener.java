package controller;

import dal.DBContext;
import dal.SchemaDAO;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.SQLException;

/**
 * Tu dong nang cap CSDL khi khoi dong web: tao cac bang moi (neu chua co).
 * Nho vay thanh vien nao da tao CSDL tu ban cu chi can pull code va chay lai Tomcat,
 * KHONG phai chay lai file garage_db.sql (khong mat du lieu dang co).
 * Noi dung giong file database/upgrade_v2.sql.
 */
@WebListener
public class SchemaUpgradeListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            new SchemaDAO().createMissingTables();
            sce.getServletContext().log("[AutoGarage] Kiem tra & nang cap CSDL: OK");
        } catch (SQLException | RuntimeException e) {
            // Khong lam sap web neu MySQL chua bat - chi ghi log de nguoi dung biet
            sce.getServletContext().log("[AutoGarage] Khong nang cap duoc CSDL: " + e.getMessage());
        } finally {
            DBContext.closeConnection();
        }
    }
}
