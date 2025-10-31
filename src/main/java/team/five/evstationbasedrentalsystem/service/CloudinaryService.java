package team.five.evstationbasedrentalsystem.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.config.CloudinaryProperties;

import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@ConditionalOnBean(Cloudinary.class)
public class CloudinaryService {

    private static final String URL_PROTOCOL_SEPARATOR = "://";
    private static final String UPLOAD_SEGMENT = "/upload/";
    private static final String VERSION_PREFIX = "v";
    private static final String DEFAULT_OWNER_TYPE = "entity";
    private static final String DEFAULT_ASSET_TYPE = "asset";
    private static final String DEFAULT_ID_VALUE = "id";

    private final Cloudinary cloudinary;
    private final CloudinaryProperties properties;

    public UploadResult uploadAvatar(MultipartFile file, Long userId) {
        return uploadAsset(file, "user", userId, "avatar");
    }

    public UploadResult uploadDocument(MultipartFile file, Long userId, String documentType) {
        String normalizedType = (documentType == null || documentType.isBlank()) ? "document" : documentType;
        return uploadAsset(file, "user", userId, normalizedType);
    }

    /**
     * Generic upload entry point for callers that need fine-grained control over asset routing.
     * For example:
     * <pre>
     *     cloudinaryService.uploadAsset(file, "billing", billingId, "pre_image");
     * </pre>
     */
    public UploadResult uploadAsset(MultipartFile file, String ownerType, Long ownerId, String assetType) {
        return doUpload(file, ownerType, ownerId, assetType);
    }

    public void deleteAsset(String publicIdOrUrl) {
        String publicId = extractPublicId(publicIdOrUrl);
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, Map.<String, Object>of());
        } catch (IOException e) {
            throw new RuntimeException("Cloudinary delete failed", e);
        }
    }

    private UploadResult doUpload(MultipartFile file, String ownerType, Long ownerId, String assetTypeKey) {
        try {
            String ownerKey = buildOwnerKey(ownerType, ownerId);
            String normalizedAssetKey = normalizeAssetTypeKey(assetTypeKey);

            Map<String, Object> options = buildUploadOptions(ownerKey, normalizedAssetKey);

            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult =
                    (Map<String, Object>) cloudinary.uploader().upload(file.getBytes(), options);

            Object secureUrl = uploadResult.get("secure_url");
            Object publicId = uploadResult.get("public_id");

            if (!(secureUrl instanceof String) || !(publicId instanceof String)) {
                throw new IllegalStateException("Cloudinary response missing secure_url/public_id");
            }
            return new UploadResult((String) publicId, (String) secureUrl);
        } catch (IOException e) {
            throw new RuntimeException("Cloudinary upload failed", e);
        }
    }

    private Map<String, Object> buildUploadOptions(String ownerKey, String assetTypeKey) {
        Map<String, Object> options = new HashMap<>();
        String folder = properties.resolveFolder(assetTypeKey);
        if (folder != null && !folder.isBlank()) {
            options.put("folder", folder);
        }
        options.put("public_id", buildPublicId(ownerKey, assetTypeKey));
        options.put("overwrite", true);
        options.put("resource_type", "image");
        options.put("invalidate", true);
        return options;
    }

    private String buildOwnerKey(String ownerType, Long ownerId) {
        String sanitizedOwnerType = sanitizeSegment(ownerType, DEFAULT_OWNER_TYPE);
        String idCandidate = ownerId == null ? null : ownerId.toString();
        String sanitizedId = sanitizeSegment(idCandidate, DEFAULT_ID_VALUE);
        return sanitizedOwnerType + "_" + sanitizedId;
    }

    private String buildPublicId(String ownerKey, String assetTypeKey) {
        String sanitizedOwnerKey = sanitizeSegment(ownerKey, DEFAULT_OWNER_TYPE);
        String sanitizedAssetKey = sanitizeSegment(assetTypeKey, DEFAULT_ASSET_TYPE);
        return sanitizedOwnerKey + "_" + sanitizedAssetKey + "_" + System.currentTimeMillis();
    }

    private String normalizeAssetTypeKey(String assetTypeKey) {
        return sanitizeSegment(assetTypeKey, DEFAULT_ASSET_TYPE);
    }

    private String sanitizeSegment(String rawSegment, String fallback) {
        if (rawSegment == null || rawSegment.isBlank()) {
            return fallback;
        }
        String sanitized = rawSegment.trim().toLowerCase().replaceAll("[^a-z0-9-_]", "");
        return sanitized.isBlank() ? fallback : sanitized;
    }

    private String extractPublicId(String publicIdOrUrl) {
        if (publicIdOrUrl == null || publicIdOrUrl.isBlank()) {
            return null;
        }
        if (!publicIdOrUrl.contains(URL_PROTOCOL_SEPARATOR)) {
            return publicIdOrUrl;
        }

        try {
            URI uri = URI.create(publicIdOrUrl);
            String path = uri.getPath();
            int uploadIndex = path.indexOf(UPLOAD_SEGMENT);
            if (uploadIndex < 0) {
                return null;
            }

            String remainder = path.substring(uploadIndex + UPLOAD_SEGMENT.length());
            String[] segments = remainder.split("/");

            int startIndex = locatePublicIdStartIndex(segments);
            if (startIndex >= segments.length) {
                return null;
            }

            StringBuilder builder = new StringBuilder();
            for (int i = startIndex; i < segments.length; i++) {
                String segment = segments[i];
                if (segment.isBlank()) {
                    continue;
                }
                if (i == segments.length - 1) {
                    int dotIndex = segment.lastIndexOf('.');
                    if (dotIndex > 0) {
                        segment = segment.substring(0, dotIndex);
                    }
                }
                if (builder.length() > 0) {
                    builder.append('/');
                }
                builder.append(segment);
            }
            return builder.length() == 0 ? null : builder.toString();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private int locatePublicIdStartIndex(String[] segments) {
        for (int i = 0; i < segments.length; i++) {
            if (isVersionSegment(segments[i])) {
                return i + 1;
            }
        }
        return 0;
    }

    private boolean isVersionSegment(String segment) {
        if (segment == null || segment.length() < 2 || !segment.startsWith(VERSION_PREFIX)) {
            return false;
        }
        for (int i = 1; i < segment.length(); i++) {
            if (!Character.isDigit(segment.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public record UploadResult(String publicId, String secureUrl) {}
}
