package team.five.evstationbasedrentalsystem.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.config.CloudinaryProperties;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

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
    private static final long MAX_DIRECT_UPLOAD_BYTES = 10 * 1024 * 1024L; // 10 MB
    private static final int TARGET_MAX_DIMENSION = 1280;
    private static final int MIN_DIMENSION = 320;
    private static final float DEFAULT_JPEG_QUALITY = 0.45f;
    private static final float MIN_JPEG_QUALITY = 0.2f;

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
            byte[] payload = prepareUploadBytes(file, normalizedAssetKey);

            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult =
                    (Map<String, Object>) cloudinary.uploader().upload(payload, options);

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
        Object transformation = resolveTransformationOption(assetTypeKey);
        if (transformation != null) {
            options.put("transformation", transformation);
        }
        options.put("public_id", buildPublicId(ownerKey, assetTypeKey));
        options.put("overwrite", true);
        options.put("resource_type", "image");
        options.put("invalidate", true);
        return options;
    }

    private Object resolveTransformationOption(String assetTypeKey) {
        String spec = properties.resolveTransformation(assetTypeKey);
        if (spec == null || spec.isBlank()) {
            return null;
        }
        String[] stages = spec.split("\\|");
        List<Transformation> chains = new ArrayList<>();
        for (String stage : stages) {
            String trimmed = stage.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            chains.add(new Transformation().rawTransformation(trimmed));
        }
        if (chains.isEmpty()) {
            return null;
        }
        if (chains.size() == 1) {
            return chains.get(0);
        }
        return chains;
    }

    private byte[] prepareUploadBytes(MultipartFile file, String assetTypeKey) throws IOException {
        byte[] original = file.getBytes();
        if (original.length <= MAX_DIRECT_UPLOAD_BYTES) {
            return original;
        }

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(original));
        if (image == null) {
            return original;
        }

        int targetDimension = TARGET_MAX_DIMENSION;
        float quality = DEFAULT_JPEG_QUALITY;
        BufferedImage workingImage = resizeDown(image, targetDimension);

        for (int attempt = 0; attempt < 10; attempt++) {
            byte[] candidate = encodeJpeg(workingImage, quality);
            if (candidate.length > 0 && candidate.length <= MAX_DIRECT_UPLOAD_BYTES) {
                return candidate;
            }

            boolean canReduceQuality = quality - 0.1f >= MIN_JPEG_QUALITY;
            boolean canReduceDimension = Math.max(workingImage.getWidth(), workingImage.getHeight()) > MIN_DIMENSION;

            if (canReduceQuality) {
                quality = Math.max(MIN_JPEG_QUALITY, quality - 0.1f);
                continue;
            }

            if (canReduceDimension) {
                targetDimension = Math.max(MIN_DIMENSION, (int) Math.round(targetDimension * 0.75));
                workingImage = resizeDown(image, targetDimension);
                quality = DEFAULT_JPEG_QUALITY;
                continue;
            }

            return candidate.length > 0 ? candidate : original;
        }

        byte[] fallback = encodeJpeg(workingImage, MIN_JPEG_QUALITY);
        return (fallback.length > 0 && fallback.length <= MAX_DIRECT_UPLOAD_BYTES) ? fallback : original;
    }

    private BufferedImage resizeDown(BufferedImage input, int maxDimension) {
        int width = input.getWidth();
        int height = input.getHeight();
        int longestSide = Math.max(width, height);
        if (longestSide <= maxDimension) {
            return ensureRgbFormat(input);
        }

        double scale = (double) maxDimension / longestSide;
        int targetWidth = Math.max(1, (int) Math.round(width * scale));
        int targetHeight = Math.max(1, (int) Math.round(height * scale));

        BufferedImage output = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = output.createGraphics();
        g2d.setComposite(AlphaComposite.Src);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawImage(input, 0, 0, targetWidth, targetHeight, Color.WHITE, null);
        g2d.dispose();
        return output;
    }

    private BufferedImage ensureRgbFormat(BufferedImage input) {
        if (input.getType() == BufferedImage.TYPE_INT_RGB) {
            return input;
        }
        BufferedImage output = new BufferedImage(input.getWidth(), input.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = output.createGraphics();
        g2d.setComposite(AlphaComposite.Src);
        g2d.drawImage(input, 0, 0, Color.WHITE, null);
        g2d.dispose();
        return output;
    }

    private byte[] encodeJpeg(BufferedImage image, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG writers available");
        }
        ImageWriter writer = writers.next();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream output = new MemoryCacheImageOutputStream(baos)) {
            writer.setOutput(output);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(Math.min(Math.max(quality, 0.1f), 0.95f));
            }
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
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
