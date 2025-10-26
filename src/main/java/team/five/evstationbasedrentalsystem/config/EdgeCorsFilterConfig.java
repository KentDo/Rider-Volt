package team.five.evstationbasedrentalsystem.config;

import java.time.Duration;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class EdgeCorsFilterConfig {

    private final AppProperties app;

    public EdgeCorsFilterConfig(AppProperties app) {
        this.app = app;
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {
        CorsConfiguration c = new CorsConfiguration();
        // hỗ trợ http://localhost:* nhờ patterns
        var allowedOrigins = app.getCors().getAllowedOrigins();
        var originPatterns = allowedOrigins.stream()
            .filter(origin -> origin.contains("*"))
            .toList();
        var exactOrigins = allowedOrigins.stream()
            .filter(origin -> !origin.contains("*"))
            .toList();
        if (!originPatterns.isEmpty()) {
            c.setAllowedOriginPatterns(originPatterns);
        }
        if (!exactOrigins.isEmpty()) {
            c.setAllowedOrigins(exactOrigins);
        }
        c.setAllowedMethods(app.getCors().getAllowedMethods());
        c.setAllowedHeaders(app.getCors().getAllowedHeaders());
        c.setExposedHeaders(List.of("Authorization", "Content-Type"));
        c.setAllowCredentials(true);
        c.setMaxAge(Duration.ofSeconds(app.getCors().getMaxAge()));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE); // chạy sớm nhất, trước Security
        return bean;
    }
}
