package com.maersk.bookings.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Maersk Container Bookings API",
                version = "1.0.0",
                description = """
                        **Container Booking Management System**
                        
                        This API provides endpoints for managing container bookings in the Maersk shipping system.
                        
                        ## Features
                        - **Check Availability**: Verify container availability for specific routes
                        - **Create Bookings**: Generate new container bookings with unique references
                        - **Validation**: Comprehensive input validation with detailed error messages
                        - **Reactive**: Built with Spring WebFlux for high-performance reactive processing
                        
                        ## Container Types
                        - **DRY**: Standard containers for general cargo
                        - **REEFER**: Refrigerated containers for temperature-controlled cargo
                        
                        ## Container Sizes
                        - **20 feet**: Standard 20-foot containers
                        - **40 feet**: Standard 40-foot containers
                        
                        ## Port Codes
                        Port codes must be 5-20 characters long and contain only uppercase letters and underscores.
                        Examples: SHANGHAI, ROTTERDAM, NEW_YORK, HAMBURG
                        
                        ## Booking References
                        All booking references follow the format: **957XXXXXX** (957 followed by 6 digits)
                        """
        ),
        servers = {
                @Server(
                        description = "Local Development Server",
                        url = "http://localhost:8181"
                )
        }
)
public class OpenApiConfig {
}
