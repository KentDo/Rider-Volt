package team.five.evstationbasedrentalsystem.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
@Getter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Swagger swagger;
    private final Security security;
    private final Cors cors;

    public AppProperties(Swagger swagger, Security security, Cors cors) {
        this.swagger = swagger;
        this.security = security;
        this.cors = cors;
    }

    public Swagger getSwagger() {
        return swagger;
    }

    public Security getSecurity() {
        return security;
    }

    public Cors getCors() {
        return cors;
    }

    @Getter
    public static class Swagger {
        private final List<ServerConfig> servers;
        private final String title;
        private final String description;
        private final String version;
        private final String contactName;
        private final String contactEmail;
        private final String licenseName;
        private final String licenseUrl;

        public Swagger(List<ServerConfig> servers, String title, String description, String version,
                      String contactName, String contactEmail, String licenseName, String licenseUrl) {
            this.servers = servers;
            this.title = title;
            this.description = description;
            this.version = version;
            this.contactName = contactName;
            this.contactEmail = contactEmail;
            this.licenseName = licenseName;
            this.licenseUrl = licenseUrl;
        }

        @Getter
        public static class ServerConfig {
            private final String url;
            private final String description;

            public ServerConfig(String url, String description) {
                this.url = url;
                this.description = description;
            }
        }
    }

    @Getter
    public static class Security {
        private final List<String> permitAllEndpoints;

        public Security(List<String> permitAllEndpoints) {
            this.permitAllEndpoints = permitAllEndpoints;
        }
    }

    @Getter
    public static class Cors {
        private final List<String> allowedOrigins;
        private final List<String> allowedMethods;
        private final List<String> allowedHeaders;
        private final List<String> exposedHeaders;
        private final long maxAge;

        public Cors(List<String> allowedOrigins, List<String> allowedMethods, List<String> allowedHeaders,
                    List<String> exposedHeaders, long maxAge) {
            this.allowedOrigins = allowedOrigins;
            this.allowedMethods = allowedMethods;
            this.allowedHeaders = allowedHeaders;
            this.exposedHeaders = exposedHeaders;
            this.maxAge = maxAge;
        }
    }
}
