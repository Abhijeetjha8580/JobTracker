package com.jobtrack.jobtrack.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jobtrackOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("JobTrack API")
                        .description("A job application pipeline tracker. Enforces valid status transitions "
                                + "(applied -> interview -> offer, etc.), surfaces analytics, and flags "
                                + "applications that have gone quiet too long.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Abhijeet Jha")));
    }
}
