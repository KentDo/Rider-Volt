package team.five.evstationbasedrentalsystem.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "cloudinary")
public class CloudinaryProperties {
    /**
     * Enables Cloudinary-backed avatar storage when true.
     */
    private boolean enabled = false;
    private String cloudName;
    private String apiKey;
    private String apiSecret;
    /**
     * Optional folder prefix for uploaded assets.
     */
    private String folder = "avatars";
}
