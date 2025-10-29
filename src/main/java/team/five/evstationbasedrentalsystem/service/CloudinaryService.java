package team.five.evstationbasedrentalsystem.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.config.CloudinaryProperties;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@ConditionalOnBean(Cloudinary.class)
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final CloudinaryProperties properties;

    public AvatarUploadResult uploadAvatar(MultipartFile file, Long userId) {
        try {
            Map<String, Object> options = buildUploadOptions(userId);

            // ✅ ép kiểu kết quả trả về của Cloudinary thành Map<String, Object>
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult =
                    (Map<String, Object>) cloudinary.uploader().upload(file.getBytes(), options);

            Object secureUrl = uploadResult.get("secure_url");
            Object publicId = uploadResult.get("public_id");

            if (!(secureUrl instanceof String) || !(publicId instanceof String)) {
                throw new IllegalStateException("Cloudinary response missing secure_url/public_id");
            }
            return new AvatarUploadResult((String) publicId, (String) secureUrl);
        } catch (IOException e) {
            throw new RuntimeException("Cloudinary upload failed", e);
        }
    }

    public void deleteAvatar(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            // ✅ ép kiểu rõ ràng để tránh warning unchecked
            cloudinary.uploader().destroy(publicId, Map.<String, Object>of());
        } catch (IOException e) {
            throw new RuntimeException("Cloudinary delete failed", e);
        }
    }

    private Map<String, Object> buildUploadOptions(Long userId) {
        Map<String, Object> options = new HashMap<>();
        String folder = properties.getFolder();
        if (folder != null && !folder.isBlank()) {
            options.put("folder", folder);
        }
        options.put("public_id", "user_" + userId + "_" + System.currentTimeMillis());
        options.put("overwrite", true);
        options.put("resource_type", "image");
        options.put("invalidate", true);
        return options;
    }

    public record AvatarUploadResult(String publicId, String secureUrl) {}
}
