package org.projet.ecommerce.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenAPIConfig {

    @Value("${server.port:8040}")
    private String serverPort;

    @Bean
    public OpenAPI notificationServiceAPI() {
        Server server = new Server();
        server.setUrl("http://localhost:" + serverPort);
        server.setDescription("Notification Service - Development");

        Server gatewayServer = new Server();
        gatewayServer.setUrl("http://localhost:8222");
        gatewayServer.setDescription("API Gateway");

        Contact contact = new Contact();
        contact.setName("E-commerce Team");
        contact.setEmail("support@ecommerce.com");

        License license = new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html");

        Info info = new Info()
                .title("Notification Service API")
                .version("1.0.0")
                .description("API documentation for Notification Service. " +
                        "This service handles email notifications for order confirmations and payment confirmations.")
                .contact(contact)
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(server, gatewayServer));
    }
}
