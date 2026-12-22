package dal;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

// gọi Gemini API
public class GeminiClient {

    private static final String DUONG_DAN_API = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    // thử lần lượt từng model
    private static final String[] DANH_SACH_MODEL = {"gemini-flash-lite-latest", "gemini-flash-latest", "gemini-2.5-flash-lite", "gemini-2.5-flash"};

    private final String khoaApi;
    private final List<String> dsModel = new ArrayList<>();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    // 1 lượt chat
    public static class Turn {
        public final String vaiTro;
        public final String noiDung;

        public Turn(String vaiTro, String noiDung) {
            this.vaiTro = "model".equals(vaiTro) ? "model" : "user";
            this.noiDung = noiDung == null ? "" : noiDung;
        }
    }

    public GeminiClient(InputStream fileCauHinh) {
        Properties props = new Properties();
        if (fileCauHinh != null) {
            try (InputStream in = fileCauHinh) {
                props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException boQua) {
            }
        }
        String khoaMoiTruong = System.getenv("GEMINI_API_KEY");
        String khoa = (khoaMoiTruong != null && !khoaMoiTruong.isBlank()) ? khoaMoiTruong : props.getProperty("gemini.api.key", "");
        this.khoaApi = khoa.trim();

        String modelCauHinh = props.getProperty("gemini.model", "").trim();
        if (!modelCauHinh.isEmpty()) {
            dsModel.add(modelCauHinh);
        }
        for (String m : DANH_SACH_MODEL) {
            if (!dsModel.contains(m)) {
                dsModel.add(m);
            }
        }
    }

    // kiểm tra đã có API key chưa
    public boolean daCauHinh() {
        return !khoaApi.isEmpty() && !khoaApi.startsWith("DAN_API_KEY");
    }

    // gửi câu hỏi và nhận câu trả lời
    public String traLoi(String duLieuGara, List<Turn> lichSu) throws IOException, InterruptedException {
        IOException loiCuoi = null;
        for (String tenModel : dsModel) {
            // model 2.5 mới tắt được thinking
            // lỗi 400 thì gửi bản rút gọn
            HttpResponse<String> res = guiYeuCau(tenModel, taoJson(duLieuGara, lichSu, true, tenModel.contains("2.5")));
            if (res.statusCode() == 400) {
                res = guiYeuCau(tenModel, taoJson(duLieuGara, lichSu, false, false));
            }
            if (res.statusCode() == 200) {
                String noiDung = layNoiDung(res.body());
                if (noiDung != null && !noiDung.isBlank()) {
                    return noiDung.trim();
                }
                loiCuoi = new IOException("Gemini tra ve noi dung rong (model " + tenModel + ")");
            } else {
                loiCuoi = new IOException("Gemini HTTP " + res.statusCode() + " (model " + tenModel + "): " + rutGon(res.body()));
                if (res.statusCode() == 401 || res.statusCode() == 403) {
                    break;   // key sai thì dừng
                }
            }
        }
        throw loiCuoi != null ? loiCuoi : new IOException("Khong goi duoc Gemini");
    }

    // gửi request đến Gemini
    private HttpResponse<String> guiYeuCau(String tenModel, String body) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(String.format(DUONG_DAN_API, tenModel)))
                .timeout(Duration.ofSeconds(25))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", khoaApi)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    // tạo nội dung JSON gửi đi
    private static String taoJson(String duLieuGara, List<Turn> lichSu,
                                           boolean coCauHinh, boolean tatSuyNghi) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\"system_instruction\":{\"parts\":[{\"text\":").append(boDauNhay(duLieuGara)).append("}]},");
        sb.append("\"contents\":[");
        boolean dauTien = true;
        for (Turn t : lichSu) {
            if (t.noiDung.isBlank()) {
                continue;
            }
            if (!dauTien) {
                sb.append(',');
            }
            dauTien = false;
            sb.append("{\"role\":\"").append(t.vaiTro).append("\",\"parts\":[{\"text\":").append(boDauNhay(t.noiDung)).append("}]}");
        }
        sb.append(']');
        if (coCauHinh) {
            sb.append(",\"generationConfig\":{\"temperature\":0.4,\"maxOutputTokens\":2048");
            if (tatSuyNghi) {
                sb.append(",\"thinkingConfig\":{\"thinkingBudget\":0}");
            }
            sb.append('}');
        }
        sb.append('}');
        return sb.toString();
    }

    // xử lý ký tự đặc biệt trong JSON
    public static String boDauNhay(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16).append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '<': sb.append("\\u003c"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    // lấy nội dung trả lời từ JSON
    @SuppressWarnings("unchecked")
    static String layNoiDung(String json) {
        Object root = new Parser(json).docGiaTri();
        if (!(root instanceof Map)) {
            return null;
        }
        Object cands = ((Map<String, Object>) root).get("candidates");
        if (!(cands instanceof List) || ((List<?>) cands).isEmpty()) {
            return null;
        }
        Object noiDung = ((Map<String, Object>) ((List<?>) cands).get(0)).get("content");
        if (!(noiDung instanceof Map)) {
            return null;
        }
        Object dsPhuTung = ((Map<String, Object>) noiDung).get("parts");
        if (!(dsPhuTung instanceof List)) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (Object p : (List<?>) dsPhuTung) {
            if (p instanceof Map && ((Map<?, ?>) p).get("text") instanceof String
                    && !Boolean.TRUE.equals(((Map<?, ?>) p).get("thought"))) {
                out.append((String) ((Map<?, ?>) p).get("text"));
            }
        }
        return out.toString();
    }

    // cắt ngắn thông báo lỗi
    private static String rutGon(String s) {
        s = s == null ? "" : s.replaceAll("\\s+", " ");
        return s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }

    // đọc JSON
    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        Object docGiaTri() {
            skip();
            if (i >= s.length()) {
                return null;
            }
            char c = s.charAt(i);
            if (c == '{') {
                return docDoiTuong();
            }
            if (c == '[') {
                return docMang();
            }
            if (c == '"') {
                return docChuoi();
            }
            if (s.startsWith("true", i)) {
                i += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", i)) {
                i += 5;
                return Boolean.FALSE;
            }
            if (s.startsWith("null", i)) {
                i += 4;
                return null;
            }
            int batDau = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            return s.substring(batDau, i);
        }

        private Map<String, Object> docDoiTuong() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            skip();
            if (kyTuHienTai() == '}') {
                i++;
                return m;
            }
            while (i < s.length()) {
                skip();
                String khoa = docChuoi();
                skip();
                i++;
                m.put(khoa, docGiaTri());
                skip();
                char c = s.charAt(i++);
                if (c == '}') {
                    break;
                }
            }
            return m;
        }

        private List<Object> docMang() {
            List<Object> danhSach = new ArrayList<>();
            i++;
            skip();
            if (kyTuHienTai() == ']') {
                i++;
                return danhSach;
            }
            while (i < s.length()) {
                danhSach.add(docGiaTri());
                skip();
                char c = s.charAt(i++);
                if (c == ']') {
                    break;
                }
            }
            return danhSach;
        }

        private String docChuoi() {
            StringBuilder sb = new StringBuilder();
            i++;
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') {
                    break;
                }
                if (c == '\\') {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u':
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                            break;
                        default: sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private char kyTuHienTai() {
            return i < s.length() ? s.charAt(i) : '\0';
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }
    }
}
