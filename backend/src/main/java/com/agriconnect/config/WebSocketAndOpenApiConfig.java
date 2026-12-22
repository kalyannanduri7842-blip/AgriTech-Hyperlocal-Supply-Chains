package com.agriconnect.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketAndOpenApiConfig implements WebSocketMessageBrokerConfigurer {
    private final String corsOrigins;

    public WebSocketAndOpenApiConfig(@Value("${agriconnect.cors-origins:http://localhost:5192}") String corsOrigins) {
        this.corsOrigins = corsOrigins;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-agriconnect").setAllowedOrigins(corsOrigins.split(",")).withSockJS();
        registry.addEndpoint("/ws-agriconnect").setAllowedOrigins(corsOrigins.split(","));
    }

    @Bean
    public OpenAPI agriConnectOpenApi() {
        return new OpenAPI()
            .info(new Info().title("AGRICONNECT Enterprise AgriTech & Supply Chain API").version("1.0.0"))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
