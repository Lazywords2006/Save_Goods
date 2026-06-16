package com.zhoubian.servlet;

import com.zhoubian.util.UploadUtil;

import javax.servlet.ServletException;
import javax.servlet.ServletContext;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 读取并返回上传目录中的图片。访问形如 /image/goods/xxx.jpg。
 * 通过 normalize + startsWith 校验防止目录穿越（../）。
 */
@WebServlet("/image/*")
public class ImageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo(); // 形如 /goods/xxx.jpg
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path base = UploadUtil.baseDir().toAbsolutePath().normalize();
        Path file = base.resolve(pathInfo.substring(1)).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        ServletContext context = getServletContext();
        String mime = context.getMimeType(file.getFileName().toString());
        response.setContentType(mime != null ? mime : "application/octet-stream");
        response.setContentLengthLong(Files.size(file));
        try (OutputStream out = response.getOutputStream()) {
            Files.copy(file, out);
        }
    }
}
