package com.example.springsamples.core.controller;

import com.example.springsamples.core.dao.BookDto;
import com.example.springsamples.core.service.BookService;
import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing book-related endpoints for external clients.
 *
 * <p>All endpoints require API key authentication using the {@code X-API-Key} request header.
 */
@RestController
@RequestMapping("/api/external")
@SecurityRequirement(name = "API Key")
@Tag(
    name = "External Book API (API-Key Authentication)",
    description =
        "Provides external book-related REST endpoints, All endpoints are secured using API key authentication via the X-API-Key header.")
public class ExternalController {
  private final BookService bookService;

  public ExternalController(BookService bookService) {
    this.bookService = bookService;
  }

  /**
   * Retrieves all books available in the system.
   *
   * @return a list of books
   */
  @GetMapping("/books")
  @Operation(
      summary = "Get all books",
      description = "Retrieves a list of all books. Requires API-Key authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Books retrieved successfully",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = BookDto.class)),
                examples =
                    @ExampleObject(
                        name = "Books",
                        summary = "List of books",
                        value =
                            """
                              [
                                {
                                  "id": "550e8400-e29b-41d4-a716-446655440000",
                                  "title": "Clean Code",
                                  "author": "Robert C. Martin",
                                  "isbn": "9780132350884"
                                },
                                {
                                  "id": "550e8400-e29b-41d4-a716-446655440001",
                                  "title": "Effective Java",
                                  "author": "Joshua Bloch",
                                  "isbn": "9780134685991"
                                }
                              ]
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired",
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
                                  "detail": "Full authentication is required to access this resource",
                                  "instance": "/api/external/books",
                                  "traceId": "7907580b9a15308355a6aeb5f2c5123f"
                                }
                            """)))
  })
  public ResponseEntity<List<BookDto>> getAllBooks() {
    return ResponseEntity.status(HttpStatus.OK).body(bookService.getAll());
  }

  /**
   * Retrieves a book by its unique identifier.
   *
   * @param id the unique identifier of the book
   * @return the requested book
   */
  @GetMapping("/books/{id}")
  @Operation(
      summary = "Get book by ID",
      description = "Retrieves a book by its unique identifier. Requires API-Key authentication")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Book retrieved successfully",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = BookDto.class),
                examples =
                    @ExampleObject(
                        name = "Book",
                        summary = "Successfully retrieved book",
                        value =
                            """
                              {
                                "id": "550e8400-e29b-41d4-a716-446655440000",
                                "title": "Clean Code",
                                "author": "Robert C. Martin",
                                "isbn": "9780132350884"
                              }
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired",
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
                                  "detail": "Full authentication is required to access this resource",
                                  "instance": "/api/external/books/550e8400-e29b-41d4-a716-446655440000",
                                  "traceId": "20eeda716a520f9c598a08b687e542bf"
                                }
                            """))),
    @ApiResponse(
        responseCode = "404",
        description = "No book was found with the specified identifier",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "BookNotFound",
                        summary = "Book not found",
                        value =
                            """
                                {
                                  "type": "https://open-elements.com/problems/spring-services/not-found",
                                  "title": "Not Found",
                                  "status": 404,
                                  "detail": "Book not available by id 550e8400-e29b-41d4-a716-446655440000",
                                  "instance": "/api/external/books/550e8400-e29b-41d4-a716-446655440000",
                                  "traceId": "7b9eea0283b23e237fbbd7365ba96be8"
                                }
                            """)))
  })
  public ResponseEntity<BookDto> getBookById(@PathVariable UUID id) {
    var book =
        bookService
            .findById(id)
            .orElseThrow(() ->
                new ProblemException(
                    StandardProblemType.NOT_FOUND, "Book not available by id " + id));
    return ResponseEntity.status(HttpStatus.OK).body(book);
  }
}
