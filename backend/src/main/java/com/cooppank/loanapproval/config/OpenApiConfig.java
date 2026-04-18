package com.cooppank.loanapproval.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loanApprovalOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Loan Approval API")
                .version("v1")
                .description("API for loan application submission and review process"));
    }
}
