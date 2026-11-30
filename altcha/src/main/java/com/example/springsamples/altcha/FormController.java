package com.example.springsamples.altcha;

import com.openelements.spring.base.services.altcha.AltchaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for handling form submissions.
 *
 * <p>Validates submitted form data and verifies the associated ALTCHA challenge before accepting
 * the submission.
 */
@RestController
@RequestMapping("/api/form")
public class FormController {
  private final AltchaService altchaService;

  public FormController(AltchaService altchaService) {
    this.altchaService = altchaService;
  }

  /**
   * Handles form submissions after verifying the ALTCHA challenge.
   *
   * @param request the submitted form data, including the ALTCHA payload
   * @return {@code 202 Accepted} if the form submission is accepted
   */
  @PostMapping
  public ResponseEntity<Void> handleFormData(@Valid @RequestBody FormDataDto request) {
    altchaService.requireVerified(request.altcha());
    return ResponseEntity.accepted().build();
  }
}
