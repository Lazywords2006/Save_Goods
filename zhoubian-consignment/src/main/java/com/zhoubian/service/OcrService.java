package com.zhoubian.service;

import com.zhoubian.util.AppConfig;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 出库价签 OCR 识别：调用智谱 AI（GLM）视觉模型读取价签上的文字。
 * <p>
 * 在 db.properties 配置 {@code ocr.glm.api-key} 即生效（模型默认 {@code glm-4v-flash}，
 * 可用 {@code ocr.glm.model} 覆盖）；未配置或网络/识别失败时返回 null，调用方回退售货员
 * 人工录入价签文本，因此 OCR 不可用也不会阻断出库流程。
 */
public class OcrService {
    private static final String API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String DEFAULT_MODEL = "glm-4v-flash";
    private static final String PROMPT =
            "这是一张商品价签照片，请只输出价签上的文字内容（例如寄售人名和价格），不要添加任何解释、前后缀或多余标点。";

    // 抓取响应中 message.content 字段（容忍其中的转义字符）
    private static final Pattern CONTENT_PATTERN =
            Pattern.compile("\"content\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    /** 识别图片中的价签文本；不可用时返回 null。 */
    public String recognize(Path imageFile) {
        String apiKey = AppConfig.get("ocr.glm.api-key");
        if (isBlank(apiKey)) {
            return null; // 未配置密钥，回退人工录入
        }
        String model = AppConfig.get("ocr.glm.model", DEFAULT_MODEL);
        try {
            byte[] image = Files.readAllBytes(imageFile);
            String base64 = Base64.getEncoder().encodeToString(image);
            String json = postChat(apiKey.trim(), model, base64);
            return extractContent(json);
        } catch (IOException e) {
            return null; // 网络或识别失败则回退人工，不抛出阻断出库
        }
    }

    private String postChat(String apiKey, String model, String base64Image) throws IOException {
        String payload = "{\"model\":\"" + model + "\",\"messages\":[{\"role\":\"user\",\"content\":["
                + "{\"type\":\"image_url\",\"image_url\":{\"url\":\"" + base64Image + "\"}},"
                + "{\"type\":\"text\",\"text\":\"" + PROMPT + "\"}]}],\"temperature\":0.1}";

        HttpURLConnection conn = (HttpURLConnection) new URL(API_URL).openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        try (DataOutputStream out = new DataOutputStream(conn.getOutputStream())) {
            out.write(payload.getBytes(StandardCharsets.UTF_8));
        }
        // 非 2xx 时 getInputStream 抛 IOException，由 recognize 捕获并回退人工
        try (InputStream in = conn.getInputStream()) {
            return readAll(in);
        }
    }

    /** 从响应 JSON 中取出 choices[0].message.content 并做去转义清洗。 */
    private String extractContent(String json) {
        if (json == null) {
            return null;
        }
        Matcher matcher = CONTENT_PATTERN.matcher(json);
        if (!matcher.find()) {
            return null;
        }
        String text = unescapeJson(matcher.group(1)).replaceAll("\\s+", " ").trim();
        return text.isEmpty() ? null : text;
    }

    private String unescapeJson(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'u':
                        if (i + 4 < s.length()) {
                            sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            bos.write(buffer, 0, read);
        }
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
