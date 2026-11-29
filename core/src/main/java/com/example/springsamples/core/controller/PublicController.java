package com.example.springsamples.core.controller;

import com.example.springsamples.core.dao.DbHealthDao;
import com.openelements.spring.base.data.DbHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing publicly accessible endpoints without requiring authentication, Intended
 * for APIs that are accessible without authentication or authorization.
 */
@RestController
@RequestMapping("/api/public")
@Tag(
    name = "Public REST API (No Authentication)",
    description = "Public Controller – Exposes REST endpoints without requiring authentication.")
public class PublicController {
  private final DbHealthService dbHealthService;

  public PublicController(@NonNull DbHealthService dbHealthService) {
    Objects.requireNonNull(dbHealthService, "dbHealthService must not be null");
    this.dbHealthService = dbHealthService;
  }

  /**
   * Public endpoint to check db-health, using {@link DbHealthService} provided by the
   * spring-services-core
   */
  @GetMapping("/db-health")
  @Operation(
      summary = "Check database health",
      description = "Checks the database connectivity and returns its current health status")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Database health status retrieved successfully",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = DbHealthDao.class),
                examples = {
                  @ExampleObject(name = "Healthy", value = "{\"isHealthy\": true}"),
                  @ExampleObject(name = "Unhealthy", value = "{\"isHealthy\": false}")
                }))
  })
  public ResponseEntity<DbHealthDao> getDbHealth() {
    return ResponseEntity.status(HttpStatus.OK)
        .body(new DbHealthDao(dbHealthService.isDatabaseReachable()));
  }
}
