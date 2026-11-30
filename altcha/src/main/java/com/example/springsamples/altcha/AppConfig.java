package com.example.springsamples.altcha;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class AppConfig {
  /**
   * Make the html page publicly available (Note: `GET: /api/altcha/challenge` is public handle by
   * Configuration in altcha module)
   */
  @Bean
  @Order(0)
  public SecurityFilterChain publicApiFilterChain(HttpSecurity http) {
    return http.securityMatcher("/", "/index.html", "/index.css", "/api/form")
        .authorizeHttpRequests(request -> {
          request
              .requestMatchers("/", "/index.html", "/index.css")
              .permitAll()
              .requestMatchers("/api/form")
              .permitAll()
              .anyRequest()
              .denyAll();
        })
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }
}
