package team.five.evstationbasedrentalsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    public CorsConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        AppProperties.Cors cors = appProperties.getCors();
        var originPatterns = cors.getAllowedOrigins().stream()
            .filter(origin -> origin.contains("*"))
            .toArray(String[]::new);
        var exactOrigins = cors.getAllowedOrigins().stream()
            .filter(origin -> !origin.contains("*"))
            .toArray(String[]::new);

        var registration = registry.addMapping("/**")
            .allowedMethods(cors.getAllowedMethods().toArray(new String[0]))
            .allowedHeaders(cors.getAllowedHeaders().toArray(new String[0]))
            // Expose những header FE cần đọc; KHÔNG cần Access-Control-*
            .exposedHeaders("Authorization", "Content-Type")
            .allowCredentials(true)
            // Với WebMvcConfigurer, maxAge dùng giây (long) là đúng
            .maxAge(cors.getMaxAge());

        if (exactOrigins.length > 0) {
            registration.allowedOrigins(exactOrigins);
        }
        if (originPatterns.length > 0) {
            registration.allowedOriginPatterns(originPatterns);
        }
    }
}
