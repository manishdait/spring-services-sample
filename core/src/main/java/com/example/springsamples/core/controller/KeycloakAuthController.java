package com.example.springsamples.core.controller;

import com.example.springsamples.core.dao.JwtTokenResponseDto;
import com.example.springsamples.core.service.KeycloakClient;
import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing a public endpoint for obtaining JWT access tokens through Keycloak
 * authentication.
 *
 * <p>Accepts user credentials and exchanges them for a JWT access token using the configured
 * Keycloak realm.
 */
@RestController
@RequestMapping("/api/public/keycloak")
@Tag(
    name = "Keycloak Authentication API",
    description =
        "Provides an endpoint for obtaining JWT access tokens for pre-define user in Keycloak.")
public class KeycloakAuthController {
  final KeycloakClient keycloakClient;

  public KeycloakAuthController(KeycloakClient keycloakClient) {
    this.keycloakClient = keycloakClient;
  }

  /**
   * Authenticates a user with Keycloak and returns a JWT access token.
   *
   * <p>Uses the resource owner password credentials grant to exchange the provided username and
   * password for an access token.
   *
   * @return the JWT access token issued by Keycloak using pre-config example cred
   */
  @GetMapping
  @Operation(
      summary = "Obtain a JWT access token",
      description =
          "Authenticates predefine user with Keycloak using (username = jhondoe and password = password), then returns the issued JWT access token.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "User authenticated successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = JwtTokenResponseDto.class),
                examples =
                    @ExampleObject(
                        name = "Successful authentication",
                        value =
                            """
                            {
                              "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            }
                            """)))
  })
  public ResponseEntity<JwtTokenResponseDto> getJwtToken() {
    final MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
    formData.add("grant_type", "password");
    formData.add("client_id", "samples-rest-api");
    formData.add("username", "jhondoe");
    formData.add("password", "password");

    var res = keycloakClient.getAccessToken(formData);
    if (res.getStatusCode() != HttpStatus.OK) {
      throw new ProblemException(StandardProblemType.FORBIDDEN, "Unable to get the jwt token");
    }

    return ResponseEntity.status(HttpStatus.OK)
        .body(new JwtTokenResponseDto((String) res.getBody().getOrDefault("access_token", "")));
  }
}
