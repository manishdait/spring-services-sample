package com.example.springsamples.core.dao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Response payload containing the JWT access token issued after successful authentication.
 *
 * @param accessToken the issued JWT access token
 */
@Schema(description = "Response containing the JWT access token")
public record JwtTokenResponseDto(
    @NotBlank @Schema(
            description = "JWT access token to be used for authenticating subsequent API requests.",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huLmRvZSJ9.signature",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String accessToken) {}
