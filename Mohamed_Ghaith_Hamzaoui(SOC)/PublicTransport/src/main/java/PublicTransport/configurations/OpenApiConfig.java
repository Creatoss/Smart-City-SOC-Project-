package PublicTransport.configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI publicTransportOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Public Transport API")
                        .version("1.0.0")
                        .description("API for managing public transport information")
                        .contact(new Contact()
                                .name("Public Transport Team")
                                .email("support@publictransport.tn"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://springdoc.org")));
    }
}