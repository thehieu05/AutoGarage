package controller;

import dal.DBContext;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

// đóng kết nối sau mỗi request
@WebFilter("/*")
public class DongKetNoiFilter implements Filter {

    // xử lý request xong thì đóng kết nối
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } finally {
            DBContext.closeConnection();
        }
    }
}
