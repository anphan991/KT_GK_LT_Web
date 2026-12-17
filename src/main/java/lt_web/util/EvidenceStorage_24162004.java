package lt_web.util;

import jakarta.servlet.ServletContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.ServletContextAware;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class EvidenceStorage_24162004 implements ServletContextAware {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "webp", "gif", "svg"
    );

    private ServletContext servletContext;

    @Override
    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public String saveEvidenceImage(MultipartFile file) {
        return saveImage(file, "evidence", "ev_");
    }

    public String saveAvatarImage(MultipartFile file) {
        return saveImage(file, "avatars", "usr_");
    }

    public String saveImage(MultipartFile file, String subFolder, String prefix) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > Constant_24162004.MAX_UPLOAD_BYTES) {
            throw new IllegalArgumentException("Ảnh minh chứng vượt quá dung lượng tối đa 5MB.");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String ext = extractExtension(originalName);
        if (ext == null || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Định dạng ảnh không hợp lệ. Chỉ hỗ trợ JPG, PNG, WEBP, GIF, SVG.");
        }

        String shortId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String filename = prefix + shortId + "." + ext;
        Path uploadDir = resolveWritableDirectory(subFolder);

        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir.toAbsolutePath().normalize())) {
                throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return "uploads/" + subFolder + "/" + filename;
        } catch (IOException e) {
            throw new IllegalArgumentException("Không thể lưu hình minh chứng lên thư mục web: " + e.getMessage());
        }
    }

    public void deleteUploadedEvidence(String relativeWebPath) {
        if (ValidationUtil_24162004.isBlank(relativeWebPath)) {
            return;
        }
        String normalized = relativeWebPath.replace("\\", "/");
        if (!normalized.startsWith("uploads/")
                || normalized.equals(Constant_24162004.DEFAULT_EVIDENCE_IMAGE)
                || normalized.contains("bien-lai-")
                || normalized.contains("hoa-don-")
                || normalized.contains("xac-nhan-")
                || normalized.contains("chung-tu-")) {
            return;
        }
        String subPath = normalized.substring("uploads/".length());
        deleteIfExists(resolveBaseUploadRoot(), subPath);
        if (servletContext != null) {
            String realUploads = servletContext.getRealPath("/uploads");
            if (realUploads != null) {
                deleteIfExists(Paths.get(realUploads), subPath);
            }
        }
    }

    public Path resolveBaseUploadRoot() {
        return Paths.get(Constant_24162004.getFallbackUploadRoot()).toAbsolutePath().normalize();
    }

    private Path resolveWritableDirectory(String subFolder) {
        String configured = System.getProperty("bookstore2.upload.dir");
        if (configured != null && !configured.trim().isEmpty()) {
            return resolveBaseUploadRoot().resolve(subFolder).normalize();
        }
        if (servletContext != null) {
            String realPath = servletContext.getRealPath("/uploads/" + subFolder);
            if (realPath != null && !realPath.contains(".jar") && !realPath.contains(".war!")) {
                return Paths.get(realPath).toAbsolutePath().normalize();
            }
        }
        return resolveBaseUploadRoot().resolve(subFolder).normalize();
    }

    private void deleteIfExists(Path root, String subPath) {
        try {
            Path resolved = root.resolve(subPath).normalize();
            if (resolved.startsWith(root.toAbsolutePath().normalize())) {
                Files.deleteIfExists(resolved);
            }
        } catch (IOException ignored) {
        }
    }

    private String extractExtension(String filename) {
        int slash = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\'));
        String base = slash >= 0 ? filename.substring(slash + 1) : filename;
        int dot = base.lastIndexOf('.');
        if (dot < 0 || dot == base.length() - 1) {
            return null;
        }
        return base.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
