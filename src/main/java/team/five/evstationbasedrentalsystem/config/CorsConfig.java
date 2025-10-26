package team.five.evstationbasedrentalsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    public CorsConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        var corsProps = appProperties.getCors();

        List<String> allowedOrigins = corsProps.getAllowedOrigins();
        List<String> allowedMethods = corsProps.getAllowedMethods();
        List<String> allowedHeaders = corsProps.getAllowedHeaders();
        List<String> exposedHeaders = corsProps.getExposedHeaders();
        Long maxAge = corsProps.getMaxAge(); // giây

        // Đăng ký
        var reg = registry.addMapping("/**")
            .allowedMethods(allowedMethods == null || allowedMethods.isEmpty()
                    ? new String[]{"GET","POST","PUT","PATCH","DELETE","OPTIONS"}
                    : allowedMethods.toArray(String[]::new))
            .allowedHeaders(allowedHeaders == null || allowedHeaders.isEmpty()
                    ? new String[]{"Authorization","Content-Type","X-Requested-With","Accept","Origin"}
                    : allowedHeaders.toArray(String[]::new))
            .exposedHeaders(exposedHeaders == null
                    ? new String[]{} : exposedHeaders.toArray(String[]::new))
            .allowCredentials(true)
            .maxAge(maxAge == null ? 3600L : maxAge);

        // Nếu có ký tự '*' trong origin → dùng originPatterns, ngược lại dùng origins thường
        boolean usePatterns = false;
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            usePatterns = true; // fallback dev
        } else {
            for (String o : allowedOrigins) {
                if (o.contains("*")) { usePatterns = true; break; }
            }
        }
        if (usePatterns) {
            reg.allowedOriginPatterns(
                (allowedOrigins == null || allowedOrigins.isEmpty())
                    ? new String[]{"*"}
                    : allowedOrigins.toArray(String[]::new)
            );
        } else {
            reg.allowedOrigins(allowedOrigins.toArray(String[]::new));
        }
    }
}
