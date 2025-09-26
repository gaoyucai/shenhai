// modules/media/UploadController.java
package com.example.admin.modules.media;

import com.example.admin.common.api.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('editor','admin','super_admin')")
public class UploadController {
    @Value("${app.upload.base-dir:uploads}")
    private String baseDir;

    @Value("${app.upload.max-file-size-bytes:524288000}")
    private long maxFileSize;

    @PostMapping("/upload")
    public ApiResponse<Map<String,Object>> upload(@RequestParam("file") MultipartFile file,
                                                  @RequestParam(value = "type", required = false) String type) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("文件为空");
        if (file.getSize() > maxFileSize) throw new IllegalArgumentException("文件过大，超出上传限制");
        String contentType = file.getContentType();
        // 允许图片与常见文档
        java.util.Set<String> allowMime = new java.util.HashSet<>(java.util.Arrays.asList(
                "image/jpeg","image/png","image/gif","image/webp",
                "application/pdf","application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ));
        if (contentType==null || !allowMime.contains(contentType)) throw new IllegalArgumentException("不支持的文件类型");
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String lowerExt = ext==null? "" : ext.toLowerCase();
        java.util.Set<String> allow = new java.util.HashSet<>(java.util.Arrays.asList("jpg","jpeg","png","gif","webp","pdf","doc","docx","xls","xlsx"));
        if (!allow.contains(lowerExt)) throw new IllegalArgumentException("不支持的文件扩展名");
        LocalDate d = LocalDate.now();
        File root = resolveUploadRoot();
        File dir = new File(root, d.getYear() + File.separator + String.format("%02d", d.getMonthValue()));
        java.nio.file.Files.createDirectories(dir.toPath());
        String name = UUID.randomUUID().toString().replace("-", "");
        File dest = new File(dir, name + (ext!=null? "."+ext.toLowerCase(): ""));
        file.transferTo(dest);
        String url = "/uploads/" + d.getYear() + "/" + String.format("%02d", d.getMonthValue()) + "/" + dest.getName();
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("url", url);
        map.put("filename", dest.getName());
        map.put("size", file.getSize());
        if (contentType.startsWith("image/")){
            try {
                javax.imageio.ImageIO.setUseCache(false);
                java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(dest);
                if (img!=null){ map.put("width", img.getWidth()); map.put("height", img.getHeight()); }
            } catch(Exception ignored){}
        }
        return ApiResponse.ok(map);
    }

    private File resolveUploadRoot(){
        File configured = new File(baseDir);
        if (configured.isAbsolute()) return configured;
        String userDir = System.getProperty("user.dir", ".");
        return new File(userDir, baseDir);
    }
}
