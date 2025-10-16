package team.five.evstationbasedrentalsystem.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SwaggerConfig {

    private final AppProperties appProperties;

    public SwaggerConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public OpenAPI openAPI() {
        // Tạo danh sách các server từ cấu hình
        List<Server> servers = new ArrayList<>();
        if (appProperties.getSwagger().getServers() != null) {
            appProperties.getSwagger().getServers().forEach(server -> {
                servers.add(new Server().url(server.getUrl()).description(server.getDescription()));
            });
        }

        // Cấu hình security scheme (JWT)
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name("Authorization");

        SecurityRequirement securityRequirement = new SecurityRequirement().addList("Bearer Authentication");


        return new OpenAPI()
                .info(new Info()
                        .title(appProperties.getSwagger().getTitle())
                        .description(appProperties.getSwagger().getDescription())
                        .version(appProperties.getSwagger().getVersion())
                        .contact(new Contact()
                                .name(appProperties.getSwagger().getContactName())
                                .email(appProperties.getSwagger().getContactEmail()))
                        .license(new License()
                                .name(appProperties.getSwagger().getLicenseName())
                                .url(appProperties.getSwagger().getLicenseUrl())))
                .servers(servers)

                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", securityScheme))
                .addSecurityItem(securityRequirement);
    }
    @Configuration
    public class SwaggerGroupConfig {

        @Bean
        public GroupedOpenApi guestApi() {
            return GroupedOpenApi.builder()
                    .group("Public APIs")
                    .pathsToExclude("/api/renter/**","/api/staff/**","/api/admin/**")
                    .build();
        }

        @Bean
        public GroupedOpenApi renterApi() {
            return GroupedOpenApi.builder()
                    .group("Renter APIs")
                    .pathsToMatch("/api/renter/**")
                    .build();
        }

        @Bean
        public GroupedOpenApi staffApi() {
            return GroupedOpenApi.builder()
                    .group("Staff APIs")
                    .pathsToMatch("/api/staff/**")
                    .build();
        }

        @Bean
        public GroupedOpenApi adminApi() {
            return GroupedOpenApi.builder()
                    .group("Admin APIs")
                    .pathsToMatch("/api/admin/**")
                    .build();
        }
    }
}
