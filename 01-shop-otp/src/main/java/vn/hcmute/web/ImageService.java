package vn.hcmute.web;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
class ImageService {
    private final String url;

    ImageService(@Value("${app.cloudinary}") String url) {
        this.url = url;
    }

    void upload(Product p, MultipartFile file) {
        if (url.isBlank()) throw new IllegalArgumentException("Cần cấu hình CLOUDINARY_URL để tải ảnh.");
        if (!Set.of("image/png", "image/jpeg", "image/webp").contains(String.valueOf(file.getContentType())))
            throw new IllegalArgumentException("Chọn ảnh PNG, JPG hoặc WebP.");
        try {
            var result = new Cloudinary(url).uploader().upload(file.getBytes(),
                Map.of("folder", "web/products", "resource_type", "image",
                       "allowed_formats", List.of("jpg", "jpeg", "png", "webp")));
            p.imageUrl = (String) result.get("secure_url");
            p.publicId = (String) result.get("public_id");
        } catch (Exception e) {
            throw new IllegalArgumentException("Tải ảnh thất bại. Kiểm tra ảnh và cấu hình Cloudinary.");
        }
    }

    void delete(String publicId) {
        if (publicId == null) return;
        try {
            new Cloudinary(url).uploader().destroy(publicId, Map.of("invalidate", true));
        } catch (Exception e) {
            throw new IllegalArgumentException("Dữ liệu đã lưu nhưng chưa xóa được ảnh cũ trên Cloudinary.");
        }
    }
}
