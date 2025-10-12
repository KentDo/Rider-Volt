package team.five.evstationbasedrentalsystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class SwaggerConfig {

    private final AppProperties appProperties;

    @Autowired
    public SwaggerConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        // Convert the server configurations from AppProperties to Swagger Server objects
        List<Server> servers = appProperties.getSwagger().getServers().stream()
                .map(serverConfig -> new Server()
                        .url(serverConfig.getUrl())
                        .description(serverConfig.getDescription()))
                .collect(Collectors.toList());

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
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                // Không bắt buộc áp dụng security cho tất cả các endpoints
                // Các controllers sẽ tự quy định endpoints nào yêu cầu JWT authentication
                // .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .servers(servers);
    }
}
