package com.example.springsamples.core.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class AppConfig {
  /** TODO: Find better alternative, For now just a workaround for exposing the public endpoint. */
  @Bean
  @Order(0)
  public SecurityFilterChain publicApiFilterChain(HttpSecurity http) {
    return http.securityMatcher("/api/public/**")
        .authorizeHttpRequests(
            request -> request.requestMatchers("/api/public/**").permitAll().anyRequest().denyAll())
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }

  /** OpenAPI documentation configuration */
  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Spring Services Core – Sample Application")
                .description(
                    "A sample Spring Boot application demonstrating the core functionalities provided by Spring Services Core"))
        .components(
            new Components()
                .addSecuritySchemes(
                    "JWT Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .in(SecurityScheme.In.HEADER)
                        .name("Authorization"))
                .addSecuritySchemes(
                    "API Key",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .name("X-API-Key")));
  }
}
