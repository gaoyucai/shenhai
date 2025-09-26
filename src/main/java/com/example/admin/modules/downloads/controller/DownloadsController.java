// modules/downloads/controller/DownloadsController.java
package com.example.admin.modules.downloads.controller;

import com.example.admin.common.api.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class DownloadsController {
    @Value("${app.downloads.base-dir:downloads}")
    private String baseDir;

    @GetMapping("/downloads")
    public ApiResponse<List<DownloadItem>> list(@RequestParam(value = "product_id", required = false) String productId,
                                                @RequestParam(value = "type", required = false) String type) throws IOException {
        Path root = rootPath();
        if (!Files.isDirectory(root)) {
            return ApiResponse.ok(Collections.emptyList());
        }

        List<DownloadItem> items = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(root, 1)) {
            stream.filter(Files::isRegularFile).forEach(p -> {
                Path normalized;
                try {
                    normalized = p.toRealPath(LinkOption.NOFOLLOW_LINKS);
                } catch (IOException ex) {
                    return;
                }
                if (!normalized.startsWith(root)) return;
                if (Files.isSymbolicLink(p)) return;
                File f = normalized.toFile();
                String filename = f.getName();
                String nameNoExt = filename.contains(".") ? filename.substring(0, filename.lastIndexOf('.')) : filename;
                String detectedType = detectTypeByName(nameNoExt);
                String pid = detectProductIdByName(nameNoExt);

                if (productId != null && (pid == null || !productId.equalsIgnoreCase(pid))) return;
                if (type != null && detectedType != null && !type.equalsIgnoreCase(detectedType)) return;

                DownloadItem di = new DownloadItem();
                di.id = nameNoExt;
                di.filename = filename;
                di.type = detectedType;
                di.size = f.length();
                di.downloadUrl = "/api/downloads/" + urlEncode(filename);
                di.product_id = pid;
                di.description = null;
                items.add(di);
            });
        }
        return ApiResponse.ok(items);
    }

    @RequestMapping(value = "/downloads/{filename}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> head(@PathVariable("filename") String filename) {
        try {
            File f = resolveFile(filename);
            if (!f.exists() || !f.isFile()) return ResponseEntity.notFound().build();
            String contentType = probeContentType(f);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDispositionInline(f.getName()))
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(f.length()))
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .build();
        } catch (IOException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/downloads/{filename}")
    public void download(@PathVariable("filename") String filename, HttpServletResponse resp) throws IOException {
        File f;
        try {
            f = resolveFile(filename);
        } catch (IOException ex) {
            resp.setStatus(404);
            return;
        }
        if (!f.exists() || !f.isFile()) {
            resp.setStatus(404);
            return;
        }
        resp.setHeader(HttpHeaders.CONTENT_DISPOSITION, contentDispositionInline(f.getName()));
        resp.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(f.length()));
        resp.setContentType(probeContentType(f));
        try (InputStream in = new FileInputStream(f); OutputStream out = resp.getOutputStream()){
            StreamUtils.copy(in, out);
        }
    }

    private File resolveFile(String filename) throws IOException {
        Path target = resolvePath(filename);
        return target.toFile();
    }

    private String contentDispositionInline(String filename){
        String encoded = urlEncode(filename);
        return "inline; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded;
    }

    private String urlEncode(String s){
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return s;
        }
    }

    private String probeContentType(File f){
        try {
            String ct = Files.probeContentType(f.toPath());
            if (ct != null) return ct;
        } catch (IOException ignored){}
        String name = f.getName().toLowerCase();
        if (name.endsWith(".pdf")) return MediaType.APPLICATION_PDF_VALUE;
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private Path rootPath(){
        Path configured = Paths.get(baseDir);
        if (!configured.isAbsolute()) {
            configured = Paths.get(System.getProperty("user.dir", "."), baseDir);
        }
        return configured.toAbsolutePath().normalize();
    }

    private Path resolvePath(String filename) throws IOException {
        String decoded = URLDecoder.decode(filename, StandardCharsets.UTF_8.name());
        Path root = rootPath();
        Path candidate = root.resolve(decoded).normalize();
        if (!candidate.startsWith(root) || Files.isDirectory(candidate)) {
            throw new NoSuchFileException(filename);
        }
        if (Files.isSymbolicLink(candidate)) {
            throw new NoSuchFileException(filename);
        }
        return candidate;
    }

    private String detectTypeByName(String basename){
        String lower = basename.toLowerCase();
        if (lower.contains("datasheet")) return "datasheet";
        if (lower.contains("manual")) return "manual";
        if (lower.contains("brochure")) return "brochure";
        if (lower.contains("certificate")) return "certificate";
        return null;
    }

    private String detectProductIdByName(String basename){
        // 约定：以 productId 前缀命名，productId 支持带连字符（如 cs-200-datasheet -> cs-200）
        String[] parts = basename.split("-");
        if (parts.length >= 2) {
            // 尝试前两个片段作为产品标识，第三段多为类型（datasheet/manual/...）
            String candidate = parts[0] + "-" + parts[1];
            // 如果第二段本身就是类型词（如 brochure/datasheet），则仅用第一段
            String second = parts[1].toLowerCase();
            if (Arrays.asList("datasheet","manual","brochure","certificate").contains(second)) {
                return parts[0];
            }
            return candidate;
        }
        return parts.length == 1 ? parts[0] : null;
    }

    public static class DownloadItem {
        public String id;
        public String filename;
        public String type;
        public Long size;
        public String downloadUrl;
        public String product_id;
        public String description;
    }
}
