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

/**
 * Ket noi Google Gemini API (goi REST truc tiep bang java.net.http - khong can them thu vien .jar).
 *
 * Cau hinh API key (lay mien phi tai https://aistudio.google.com/apikey) theo 1 trong 2 cach:
 *   1. File /WEB-INF/gemini.properties : gemini.api.key=AIza....
 *   2. Bien moi truong GEMINI_API_KEY (uu tien hon file).
 * Neu chua co key, chatbot tu chuyen sang che do tra loi offline tu du lieu CSDL.
 */
public class GeminiClient {

    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    /** Thu lan luot cac model; "latest" la ten tu dong tro toi ban Flash moi nhat cua Google. */
    private static final String[] DEFAULT_MODELS = {"gemini-flash-lite-latest", "gemini-flash-latest", "gemini-2.5-flash-lite", "gemini-2.5-flash"};

    private final String apiKey;
    private final List<String> models = new ArrayList<>();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    /** Mot luot hoi/dap trong lich su hoi thoai. role = "user" hoac "model". */
    public static class Turn {
        public final String role;
        public final String text;

        public Turn(String role, String text) {
            this.role = "model".equals(role) ? "model" : "user";
            this.text = text == null ? "" : text;
        }
    }

    public GeminiClient(InputStream propertiesStream) {
        Properties props = new Properties();
        if (propertiesStream != null) {
            try (InputStream in = propertiesStream) {
                props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException ignored) {
                // khong doc duoc file cau hinh -> dung che do offline
            }
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        String key = (envKey != null && !envKey.isBlank()) ? envKey : props.getProperty("gemini.api.key", "");
        this.apiKey = key.trim();

        String configured = props.getProperty("gemini.model", "").trim();
        if (!configured.isEmpty()) {
            models.add(configured);
        }
        for (String m : DEFAULT_MODELS) {
            if (!models.contains(m)) {
                models.add(m);
            }
        }
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty() && !apiKey.startsWith("DAN_API_KEY");
    }

    /**
     * Gui cau hoi kem "kien thuc nen" (system instruction) va lich su hoi thoai toi Gemini.
     * @return cau tra loi dang van ban
     * @throws IOException khi loi mang / het han muc / key sai (servlet se chuyen sang che do offline)
     */
    public String generate(String systemInstruction, List<Turn> history) throws IOException, InterruptedException {
        IOException last = null;
        for (String model : models) {
            // thinkingBudget = 0 (tat "suy nghi") chi dung cho dong 2.5; dong moi hon bao loi 400 neu gui kem.
            // Gap loi 400 thi gui lai ban toi gian, chi co cau hoi.
            HttpResponse<String> res = send(model, buildRequestJson(systemInstruction, history, true, model.contains("2.5")));
            if (res.statusCode() == 400) {
                res = send(model, buildRequestJson(systemInstruction, history, false, false));
            }
            if (res.statusCode() == 200) {
                String text = extractText(res.body());
                if (text != null && !text.isBlank()) {
                    return text.trim();
                }
                last = new IOException("Gemini tra ve noi dung rong (model " + model + ")");
            } else {
                last = new IOException("Gemini HTTP " + res.statusCode() + " (model " + model + "): " + shorten(res.body()));
                if (res.statusCode() == 401 || res.statusCode() == 403) {
                    break;   // key sai / bi khoa: thu model khac cung vo ich
                }
            }
        }
        throw last != null ? last : new IOException("Khong goi duoc Gemini");
    }

    private HttpResponse<String> send(String model, String body) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(String.format(ENDPOINT, model)))
                .timeout(Duration.ofSeconds(25))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    // ------------------------------------------------------------------ JSON

    private static String buildRequestJson(String systemInstruction, List<Turn> history,
                                           boolean withConfig, boolean noThinking) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\"system_instruction\":{\"parts\":[{\"text\":").append(quote(systemInstruction)).append("}]},");
        sb.append("\"contents\":[");
        boolean first = true;
        for (Turn t : history) {
            if (t.text.isBlank()) {
                continue;
            }
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"role\":\"").append(t.role).append("\",\"parts\":[{\"text\":").append(quote(t.text)).append("}]}");
        }
        sb.append(']');
        if (withConfig) {
            sb.append(",\"generationConfig\":{\"temperature\":0.4,\"maxOutputTokens\":2048");
            if (noThinking) {
                sb.append(",\"thinkingConfig\":{\"thinkingBudget\":0}");
            }
            sb.append('}');
        }
        sb.append('}');
        return sb.toString();
    }

    public static String quote(String s) {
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

    /** Lay candidates[0].content.parts[*].text tu JSON tra ve. */
    @SuppressWarnings("unchecked")
    static String extractText(String json) {
        Object root = new Parser(json).parseValue();
        if (!(root instanceof Map)) {
            return null;
        }
        Object cands = ((Map<String, Object>) root).get("candidates");
        if (!(cands instanceof List) || ((List<?>) cands).isEmpty()) {
            return null;
        }
        Object content = ((Map<String, Object>) ((List<?>) cands).get(0)).get("content");
        if (!(content instanceof Map)) {
            return null;
        }
        Object parts = ((Map<String, Object>) content).get("parts");
        if (!(parts instanceof List)) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (Object p : (List<?>) parts) {
            if (p instanceof Map && ((Map<?, ?>) p).get("text") instanceof String
                    && !Boolean.TRUE.equals(((Map<?, ?>) p).get("thought"))) {
                out.append((String) ((Map<?, ?>) p).get("text"));
            }
        }
        return out.toString();
    }

    private static String shorten(String s) {
        s = s == null ? "" : s.replaceAll("\\s+", " ");
        return s.length() > 300 ? s.substring(0, 300) + "..." : s;
    }

    /** Bo phan tich JSON toi gian (doi tuong, mang, chuoi, so, true/false/null). */
    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skip();
            if (i >= s.length()) {
                return null;
            }
            char c = s.charAt(i);
            if (c == '{') {
                return parseObject();
            }
            if (c == '[') {
                return parseArray();
            }
            if (c == '"') {
                return parseString();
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
            int start = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            return s.substring(start, i);
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            skip();
            if (peek() == '}') {
                i++;
                return m;
            }
            while (i < s.length()) {
                skip();
                String key = parseString();
                skip();
                i++; // ':'
                m.put(key, parseValue());
                skip();
                char c = s.charAt(i++);
                if (c == '}') {
                    break;
                }
            }
            return m;
        }

        private List<Object> parseArray() {
            List<Object> list = new ArrayList<>();
            i++;
            skip();
            if (peek() == ']') {
                i++;
                return list;
            }
            while (i < s.length()) {
                list.add(parseValue());
                skip();
                char c = s.charAt(i++);
                if (c == ']') {
                    break;
                }
            }
            return list;
        }

        private String parseString() {
            StringBuilder sb = new StringBuilder();
            i++; // mo ngoac kep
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

        private char peek() {
            return i < s.length() ? s.charAt(i) : '\0';
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }
    }
}
