package org.projet.ecommerce.gateway.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public List<GroupedOpenApi> apis() {
        List<GroupedOpenApi> groups = new ArrayList<>();
        
        groups.add(GroupedOpenApi.builder()
                .group("product-service")
                .pathsToMatch("/api/v1/products/**")
                .build());
        
        groups.add(GroupedOpenApi.builder()
                .group("customer-service")
                .pathsToMatch("/api/v1/customers/**")
                .build());
        
        groups.add(GroupedOpenApi.builder()
                .group("order-service")
                .pathsToMatch("/api/v1/orders/**", "/api/v1/order-lines/**")
                .build());
        
        groups.add(GroupedOpenApi.builder()
                .group("payment-service")
                .pathsToMatch("/api/v1/payments/**")
                .build());
        
        return groups;
    }
}
