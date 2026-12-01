package com.example.springsamples.email;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Represents a request to send an email.
 *
 * @param to the recipient's email address
 * @param subject the subject of the email
 * @param body the content of the email
 */
@Schema(description = "Request containing the details required to send an email")
public record EmailRequest(
    @NotBlank @Schema(
            description = "Email address of the recipient",
            example = "user@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String to,
    @NotBlank @Schema(
            description = "Subject line of the email",
            example = "Welcome to our service",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String subject,
    @NotBlank @Schema(
            description = "Body content of the email",
            example = "Thank you for signing up!",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String body) {}
