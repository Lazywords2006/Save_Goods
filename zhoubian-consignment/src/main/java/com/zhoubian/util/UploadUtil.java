package com.zhoubian.util;

import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 图片上传工具：校验类型与大小，保存到上传目录，返回相对文件名（如 goods/xxx.jpg）。
 * 上传根目录由 db.properties 的 upload.dir 指定，缺省为 ~/zhoubian-uploads。
 */
public final class UploadUtil {
    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_SIZE = 5L * 1024 * 1024; // 5MB

    private UploadUtil() {
    }

    /** 上传根目录。 */
    public static Path baseDir() {
        String base = AppConfig.get("upload.dir",
                System.getProperty("user.home") + "/zhoubian-uploads");
        return Paths.get(base);
    }

    /**
     * 保存上传的图片。
     *
     * @param part   表单文件部分；为空或未选择文件时返回 null
     * @param subDir 子目录，如 goods / out
     * @return 相对路径（如 goods/uuid.jpg）；未上传时返回 null
     */
    public static String save(Part part, String subDir) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("图片不能超过 5MB。");
        }
        String ext = extensionOf(part.getSubmittedFileName());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("只允许上传 jpg / png / gif / webp 图片。");
        }
        String stored = subDir + "/" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = baseDir().resolve(stored);
        Files.createDirectories(target.getParent());
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return stored;
    }

    /**
     * 删除已保存的上传文件（尽力而为，失败不抛异常）。
     * 用于业务校验/入库失败时清理已落盘的孤儿图片。
     *
     * @param stored {@link #save} 返回的相对路径；为 null/空时忽略
     */
    public static void delete(String stored) {
        if (stored == null || stored.trim().isEmpty()) {
            return;
        }
        try {
            Files.deleteIfExists(baseDir().resolve(stored));
        } catch (IOException e) {
            // 清理失败不应影响主流程，忽略即可
        }
    }

    private static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }
}
