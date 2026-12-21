package controller;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Tien ich dung chung cho phan trang (LIMIT/OFFSET) va o tim kiem tren cac trang quan ly.
 * Servlet goi apply(...) de dat san cac thuoc tinh ma common/pagination.jsp can dung.
 */
public final class PageHelper {

    public static final int PAGE_SIZE = 10;

    private PageHelper() {
    }

    /** Lay tu khoa tim kiem (q) da cat khoang trang, khong bao gio null. */
    public static String keyword(HttpServletRequest request) {
        String q = request.getParameter("q");
        q = q == null ? "" : q.trim();
        request.setAttribute("qParam", encode(q)); // dung trong href, da URL-encode an toan
        return q;
    }

    /** Lay so trang hien tai tu tham so ?page=, mac dinh la 1. */
    public static int requestedPage(HttpServletRequest request) {
        try {
            int p = Integer.parseInt(request.getParameter("page"));
            return Math.max(p, 1);
        } catch (Exception e) {
            return 1;
        }
    }

    /** Tinh tong so trang va ep trang hien tai nam trong khoang hop le. */
    public static int totalPages(int totalItems) {
        return Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
    }

    public static int offset(int page) {
        return (page - 1) * PAGE_SIZE;
    }

    public static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    /**
     * Dat cac thuoc tinh cho thanh phan trang.
     * @param baseUrl duong dan da kem cac tham so loc (khong co page), vd: /AutoGarage/admin/orders?status=ALL&q=
     */
    public static void apply(HttpServletRequest request, int page, int totalItems, String baseUrl) {
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages(totalItems));
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("pageBaseUrl", baseUrl);
    }
}
