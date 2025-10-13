package team.five.evstationbasedrentalsystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Cấu hình CORS cho ứng dụng.
 * Cho phép hoặc từ chối các yêu cầu từ các nguồn gốc đã được định nghĩa.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Autowired
    private AppProperties appProperties;

    /**
     * Ghi đè phương thức này để cấu hình các mapping CORS.
     *
     * @param registry đối tượng CorsRegistry để cấu hình CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Áp dụng cho tất cả các endpoint
            .allowedOrigins(appProperties.getCors().getAllowedOrigins().toArray(new String[0])) // Sử dụng danh sách origins từ application.properties
            .allowedMethods(appProperties.getCors().getAllowedMethods().toArray(new String[0])) // Sử dụng allowed methods từ config
            .allowedHeaders(appProperties.getCors().getAllowedHeaders().toArray(new String[0])) // Sử dụng allowed headers từ config
            .exposedHeaders(appProperties.getCors().getExposedHeaders().toArray(new String[0])) // Thêm exposed headers
            .allowCredentials(true)
            .maxAge(appProperties.getCors().getMaxAge()); // Thêm max age từ config
    }
}
