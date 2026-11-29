package com.example.springsamples.core.controller;

import com.openelements.spring.base.services.apikey.ApiKeyCreateDto;
import com.openelements.spring.base.services.apikey.ApiKeyCreatedDto;
import com.openelements.spring.base.services.apikey.ApiKeyDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing endpoints for generating API keys. All endpoints require JWT-based
 * authentication.
 */
@RestController
@RequestMapping("/api/api-key")
@Tag(
    name = "API Key REST API (JWT Authentication)",
    description =
        "Provides endpoints for creating and managing API keys. All endpoints require JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class ApiKeyController {
  private final ApiKeyDataService apiKeyDataService;

  public ApiKeyController(ApiKeyDataService apiKeyDataService) {
    this.apiKeyDataService = apiKeyDataService;
  }

  /* Note: This will save the user of the access-token to the oe_spring_services.user table */

  /**
   * Creates a new API key for the authenticated user.
   *
   * <p>The authenticated user associated with the access token is saved in the {@code
   * oe_spring_services.user} table as part of this operation.
   *
   * @param request the API key creation details
   * @return the details of the newly created API key
   */
  @PostMapping
  @Operation(
      summary = "Create an API key",
      description = "Creates a new API key for the authenticated user")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "API key created successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ApiKeyCreatedDto.class),
                examples =
                    @ExampleObject(
                        name = "ApiKeyCreated",
                        summary = "Successfully created API key",
                        value =
                            """
                            {
                              "id": "fa10f9bf-fa9b-4820-83bb-122a62cda5af",
                              "name": "CI Pipeline",
                              "keyPrefix": "crm_WSj9...voIQ",
                              "key": "crm_WSj9KnAwjg9VtRMnR79FfVfN7zt66XmHv3WwYPYk7VTCvoIQ",
                              "createdBy": "Jhon Doe",
                              "createdAt": "2026-11-29T18:30:32.863156Z"
                            }
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "Unauthorized",
                        summary = "Missing or invalid authentication credentials",
                        value =
                            """
                            {
                              "type": "https://open-elements.com/problems/spring-services/unauthorized",
                              "title": "Unauthorized",
                              "status": 401,
                              "detail": "Full authentication is required to access this resource.",
                              "instance": "/api/api-key",
                              "traceId": "20eeda716a520f9c598a08b687e542bf"
                            }
                            """)))
  })
  public ResponseEntity<ApiKeyCreatedDto> createApiKey(@RequestBody ApiKeyCreateDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyDataService.create(request));
  }
}
