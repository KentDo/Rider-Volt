
I've implemented changes to eliminate hardcoded values in your project. Here's what I did:
Created an AppProperties class
This class serves as a central configuration holder for your application
It contains nested classes for Swagger, Security, and CORS configurations
All configuration values can now be defined in application.properties
Updated the configuration files
The existing application.properties file already had most configurations, but now they're properly mapped to the AppProperties class
This approach allows for different configurations in different environments without code changes
Updated SwaggerConfig, JwtAuthFilter, and SecurityConfig classes
Modified these classes to use the configuration properties instead of hardcoded values
For example, in SecurityConfig, I replaced the hardcoded CORS settings with values from appProperties.getCors()
In JwtAuthFilter, permit-all endpoints are now read from appProperties.getSecurity()
In SwaggerConfig, all server and documentation details are pulled from appProperties.getSwagger()
This approach offers several advantages:
Environment-specific configuration - You can now have different settings for development, staging, and production without changing code
Central management - All configuration is in one place (application.properties)
Easy maintenance - Adding new allowed origins, endpoints, or other configuration items is just a matter of updating properties
Better security - Sensitive information can be externalized more easily
To use different configurations in different environments, you can create environment-specific properties files:
application-dev.properties
application-prod.properties
And then use the spring.profiles.active property to specify which environment you're running in.
Is there anything specific you'd like me to explain in more detail about the implementation?