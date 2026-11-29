package com.example.springsamples.core.dao;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Record representing the DbHealth response for {@code /api/public/db-health} endpoint.
 *
 * @param isHealthy indicated whether database is healthy
 */
public record DbHealthDao(
    @Schema(description = "Indicates whether the database is healthy") boolean isHealthy) {}
