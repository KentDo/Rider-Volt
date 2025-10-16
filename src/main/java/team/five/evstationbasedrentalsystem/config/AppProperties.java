package team.five.evstationbasedrentalsystem.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
//app.security.permit-all-endpoints[10]=/api/public/register
//app.security.permit-all-endpoints[11]=/api/staff/login
//app.security.permit-all-endpoints[12]=/api/renter/login
//app.security.permit-all-endpoints[13]=/api/admin/login
//app.security.permit-all-endpoints[14]=/api/refresh
//app.security.permit-all-endpoints[15]=/api/logout
//app.security.permit-all-endpoints[16]=/api/public/stations
//app.security.permit-all-endpoints[17]=/api/public/stations/**
// app.security.permit-all-endpoints[18]=/api/public/models
// app.security.permit-all-endpoints[19]=/api/public/models/**

import java.util.List;
@Getter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Swagger swagger;
    private final Security security;
    private final Cors cors;
    private final Jwt jwt;

    public AppProperties(Swagger swagger, Security security, Cors cors, Jwt jwt) {
        this.swagger = swagger;
        this.security = security;
        this.cors = cors;
        this.jwt = jwt;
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

    public Jwt getJwt() {
        return jwt;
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

    @Getter
    public static class Jwt {
        private final String secret;
        private final long expirationMs;

        public Jwt(String secret, long expirationMs) {
            this.secret = secret;
            this.expirationMs = expirationMs;
        }
    }
}
