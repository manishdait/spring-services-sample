package com.example.springsamples.storage;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class AppConfig {
  /** Make `/api/storage` endpoint publicly available */
  @Bean
  @Order(0)
  public SecurityFilterChain publicFilterChain(HttpSecurity http) {
    return http.securityMatcher("/api/storage/**")
        .authorizeHttpRequests(request -> {
          request.requestMatchers("/api/storage/**").permitAll().anyRequest().denyAll();
        })
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }

  /** OpenApi documentation configuration */
  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Spring Services Storage - Sample Application")
                .description(
                    "A sample Spring Boot application demonstrating the functionalities provided by Spring Services Storage"));
  }
}
