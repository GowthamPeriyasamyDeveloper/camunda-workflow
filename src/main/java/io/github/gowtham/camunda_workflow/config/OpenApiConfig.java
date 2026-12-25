package io.github.gowtham.camunda_workflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the REST API surfaced through Swagger UI (/swagger-ui.html) and the
 * OpenAPI document (/v3/api-docs). Only the application's own {@code /api/**}
 * endpoints are documented here; Camunda's web apps are separate.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI camundaWorkflowOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Camunda Workflow API")
                .version("v1")
                .description("""
                        REST API for the Camunda Workflow demo: start expense and loan
                        processes, drive user tasks, and query persisted business records
                        (loan applications and expense claims).""")
                .contact(new Contact().name("Gowtham Periyasamy"))
                .license(new License().name("MIT")));
    }
}
