package com.example.springsamples.core.controller;

import com.example.springsamples.core.dao.BookDto;
import com.example.springsamples.core.service.BookService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/external")
public class ExternalController {
  private final BookService bookService;

  public ExternalController(BookService bookService) {
    this.bookService = bookService;
  }

  @GetMapping("/books")
  public ResponseEntity<List<BookDto>> getAllBooks() {
    return ResponseEntity.status(HttpStatus.OK).body(bookService.getAll());
  }

  @GetMapping("books/{id}")
  public ResponseEntity<BookDto> getBookById(@PathVariable UUID id) {
    return ResponseEntity.status(HttpStatus.OK).body(bookService.findByIdOrThrow(id));
  }
}
