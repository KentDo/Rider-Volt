package team.five.evstationbasedrentalsystem.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@ConfigurationProperties(prefix = "cloudinary")
public class CloudinaryProperties {
    /**
     * Enables Cloudinary-backed storage when true.
     */
    private boolean enabled = false;
    private String cloudName;
    private String apiKey;
    private String apiSecret;
    /**
     * Default folder prefix for uploaded assets.
     */
    private String folder = "avatars";
    /**
     * Optional per-asset-type folders.
     * Example:
     * cloudinary.folders.avatar=avatars
     * cloudinary.folders.national_id=documents/national-id
     */
    private Map<String, String> folders = new HashMap<>();
    /**
     * Optional per-asset-type transformations to reduce asset size/quality.
     * Example:
     * cloudinary.transformations.default=q_auto:good,f_auto
     * cloudinary.transformations.avatar=w_400,h_400,c_fill,q_auto,f_auto
     * Use "|" to chain multiple transformation steps.
     * The key "default" acts as a fallback when no specific entry is found.
     */
    private Map<String, String> transformations = new HashMap<>();

    public String resolveFolder(String assetType) {
        if (assetType == null || assetType.isBlank()) {
            return folder;
        }
        String normalized = assetType.trim().toLowerCase();
        String override = folders.get(normalized);
        if (override == null) {
            override = folders.get(assetType);
        }
        if (override != null && !override.isBlank()) {
            return override;
        }
        return folder;
    }

    public String resolveTransformation(String assetType) {
        if (assetType != null && !assetType.isBlank()) {
            String normalized = assetType.trim().toLowerCase();
            String override = transformations.get(normalized);
            if (override == null) {
                override = transformations.get(assetType);
            }
            if (override != null && !override.isBlank()) {
                return override;
            }
        }
        String defaultTransformation = transformations.get("default");
        if (defaultTransformation != null && !defaultTransformation.isBlank()) {
            return defaultTransformation;
        }
        return null;
    }
}
