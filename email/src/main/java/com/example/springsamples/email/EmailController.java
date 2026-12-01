package com.example.springsamples.email;

import com.openelements.spring.base.services.email.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
@Tag(name = "Email", description = "Provides an endpoints for sending emails")
public class EmailController {
  private final EmailService emailService;

  public EmailController(EmailService emailService) {
    this.emailService = emailService;
  }

  /**
   * Sends an email to the specified recipient.
   *
   * @param request the email request containing the recipient, subject, and body
   * @return an empty response with HTTP 200 OK when the email is sent successfully
   */
  @PostMapping
  @Operation(
      summary = "Send an email",
      description = "Sends an email to the specified recipient using the provided subject and body")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Email sent successfully"),
    @ApiResponse(responseCode = "500", description = "Failed to send email")
  })
  public ResponseEntity<Void> sendMail(@RequestBody EmailRequest request) {
    emailService.sendEmail(request.to(), request.subject(), request.body());
    return ResponseEntity.status(HttpStatus.OK).build();
  }
}
