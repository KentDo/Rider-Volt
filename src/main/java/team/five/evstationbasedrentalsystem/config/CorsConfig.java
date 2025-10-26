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
        registry.addMapping("/**") // Áp dụng cho tất cả các endpoint
            .allowedOrigins(appProperties.getCors().getAllowedOrigins().toArray(new String[0])) // Sử dụng danh sách origins từ application.properties
            .allowedMethods(appProperties.getCors().getAllowedMethods().toArray(new String[0])) // Sử dụng allowed methods từ config
            .allowedHeaders(appProperties.getCors().getAllowedHeaders().toArray(new String[0])) // Sử dụng allowed headers từ config
            .exposedHeaders(appProperties.getCors().getExposedHeaders().toArray(new String[0])) // Thêm exposed headers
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
