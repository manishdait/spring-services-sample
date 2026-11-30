package com.example.springsamples.core.service;

import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * HTTP client for interacting with the Keycloak OpenID Connect endpoints.
 *
 * <p>Provides operations for obtaining access tokens from the configured Keycloak realm using the
 * OAuth 2.0 token endpoint.
 */
@HttpExchange(url = "http://localhost:8080/realms/spring-services-samples")
public interface KeycloakClient {

  /**
   * Requests an access token from the Keycloak token endpoint.
   *
   * <p>Submits the provided form data using {@code application/x-www-form-urlencoded} and expects a
   * JSON response.
   *
   * @param formData the form parameters required for token issuance, such as grant type, client ID,
   *     client secret, username, and password
   * @return the HTTP response containing the token information
   */
  @PostExchange(
      url = "/protocol/openid-connect/token",
      contentType = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
      accept = MediaType.APPLICATION_JSON_VALUE)
  ResponseEntity<Map<String, Object>> getAccessToken(
      @RequestBody MultiValueMap<String, String> formData);
}
