package com.example.springsamples.email;

import com.openelements.spring.base.services.email.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailController {
  private final EmailService emailService;

  public EmailController(EmailService emailService) {
    this.emailService = emailService;
  }

  @PostMapping
  public ResponseEntity<Void> sendMail(@RequestBody EmailRequest request) {
    emailService.sendEmail(request.to(), request.subject(), request.body());
    return ResponseEntity.status(HttpStatus.OK).build();
  }
}
