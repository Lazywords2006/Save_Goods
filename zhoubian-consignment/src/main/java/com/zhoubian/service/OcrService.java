package com.zhoubian.service;

import com.zhoubian.util.AppConfig;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 出库价签 OCR 识别：调用百度 AI 开放平台「手写文字识别」接口。
 * <p>
 * 在 db.properties 配置 ocr.baidu.api-key / ocr.baidu.secret-key 即生效；
 * 未配置或网络/识别失败时返回 null，调用方回退到售货员人工录入的价签文本，
 * 因此 OCR 不可用也不会阻断出库流程。
 */
public class OcrService {
    private static final String TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/handwriting";

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern WORDS_PATTERN = Pattern.compile("\"words\"\\s*:\\s*\"([^\"]*)\"");

    /** 识别图片中的手写文本；不可用时返回 null。 */
    public String recognize(Path imageFile) {
        String apiKey = AppConfig.get("ocr.baidu.api-key");
        String secretKey = AppConfig.get("ocr.baidu.secret-key");
        if (isBlank(apiKey) || isBlank(secretKey)) {
            return null; // 未配置密钥，回退人工录入
        }
        try {
            String token = fetchToken(apiKey.trim(), secretKey.trim());
            if (token == null) {
                return null;
            }
            byte[] image = Files.readAllBytes(imageFile);
            String encoded = Base64.getEncoder().encodeToString(image);
            String body = "image=" + URLEncoder.encode(encoded, "UTF-8");
            String json = postForm(OCR_URL + "?access_token=" + token, body);
            return joinWords(json);
        } catch (IOException e) {
            return null; // 网络或识别失败则回退人工，不抛出阻断出库
        }
    }

    private String fetchToken(String apiKey, String secretKey) throws IOException {
        String body = "grant_type=client_credentials&client_id=" + apiKey + "&client_secret=" + secretKey;
        String json = postForm(TOKEN_URL, body);
        Matcher matcher = TOKEN_PATTERN.matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String postForm(String urlString, String body) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(8000);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        try (DataOutputStream out = new DataOutputStream(conn.getOutputStream())) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        }
        try (InputStream in = conn.getInputStream()) {
            return readAll(in);
        }
    }

    /** 把识别结果里多个 "words" 字段拼成一行文本。 */
    private String joinWords(String json) {
        Matcher matcher = WORDS_PATTERN.matcher(json);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(matcher.group(1));
        }
        return sb.length() == 0 ? null : sb.toString();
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
