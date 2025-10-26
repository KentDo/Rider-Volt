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
        registry.addMapping("/**")
            // QUAN TRỌNG: dùng patterns để hỗ trợ http://localhost:*
            .allowedOriginPatterns(appProperties.getCors().getAllowedOrigins().toArray(new String[0]))
            .allowedMethods(appProperties.getCors().getAllowedMethods().toArray(new String[0]))
            .allowedHeaders(appProperties.getCors().getAllowedHeaders().toArray(new String[0]))
            // Expose những header FE cần đọc; KHÔNG cần Access-Control-*
            .exposedHeaders("Authorization", "Content-Type")
            .allowCredentials(true)
            // Với WebMvcConfigurer, maxAge dùng giây (long) là đúng
            .maxAge(appProperties.getCors().getMaxAge());
    }
}
