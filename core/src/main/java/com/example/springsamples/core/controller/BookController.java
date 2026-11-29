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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sample REST-API providing endpoints for managing books.
 *
 * <p>All endpoints require JWT-based authentication. Supports operations for creating, retrieving,
 * updating, and deleting books.
 */
@RestController
@RequestMapping("/api/books")
@Tag(
    name = "Book REST API (JWT Authentication)",
    description =
        "Sample REST endpoints for managing books. All endpoints are secured using JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class BookController {
  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  /**
   * Retrieves all books available in the system.
   *
   * @return a list of books
   */
  @GetMapping
  @Operation(
      summary = "Get all books",
      description = "Retrieves a list of all books. Requires JWT-based authentication.")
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
                                  "instance": "/api/books",
                                  "traceId": "20eeda716a520f9c598a08b687e542bf"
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
  @GetMapping("/{id}")
  @Operation(
      summary = "Get book by ID",
      description = "Retrieves a book by its unique identifier. Requires JWT-based authentication")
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
                                  "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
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
                                  "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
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

  /**
   * Creates a new book in the system.
   *
   * @param request the book details to create
   * @return the created book
   */
  @PostMapping
  @Operation(
      summary = "Create a book",
      description =
          "Creates a new book using the provided details. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Book created successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = BookDto.class),
                examples =
                    @ExampleObject(
                        name = "BookCreated",
                        summary = "Successfully created book",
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
        responseCode = "400",
        description = "The request contains invalid book details.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "InvalidBookRequest",
                        summary = "Invalid ISBN number",
                        value =
                            """
                            {
                              "type": "https://open-elements.com/problems/spring-services/bad-request",
                              "title": "Bad Request",
                              "status": 400,
                              "detail": "ISBN number should contain 13 digits",
                              "instance": "/api/books",
                              "traceId": "6c65edea05130e9a0951e5ec2cf4a957"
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
                                  "instance": "/api/books",
                                  "traceId": "20eeda716a520f9c598a08b687e542bf"
                                }
                            """)))
  })
  public ResponseEntity<BookDto> createBook(@RequestBody BookDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(bookService.save(request));
  }

  /**
   * Updates an existing book using the provided identifier and book details.
   *
   * @param id the unique identifier of the book to update
   * @param request the updated book details
   * @return the updated book
   */
  @PutMapping("/{id}")
  @Operation(
      summary = "Update a book",
      description =
          "Updates an existing book using the specified ID and provided details. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Book updated successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = BookDto.class),
                examples =
                    @ExampleObject(
                        name = "BookUpdated",
                        summary = "Successfully updated book",
                        value =
                            """
                            {
                              "id": "550e8400-e29b-41d4-a716-446655440000",
                              "title": "Clean Code - Updated Edition",
                              "author": "Robert C. Martin",
                              "isbn": "9780132350884"
                            }
                            """))),
    @ApiResponse(
        responseCode = "400",
        description = "The request contains invalid book details.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "InvalidBookRequest",
                        summary = "Invalid ISBN number",
                        value =
                            """
                            {
                              "type": "https://open-elements.com/problems/spring-services/bad-request",
                              "title": "Bad Request",
                              "status": 400,
                              "detail": "ISBN number should contain 13 digits",
                              "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
                              "traceId": "6c65edea05130e9a0951e5ec2cf4a957"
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
                              "detail": "Full authentication is required to access this resource",
                              "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
                              "traceId": "20eeda716a520f9c598a08b687e542bf"
                            }
                            """)))
  })
  public ResponseEntity<BookDto> updateBook(@PathVariable UUID id, @RequestBody BookDto request) {
    var updateRequest = new BookDto(id, request.title(), request.author(), request.isbn());
    return ResponseEntity.status(HttpStatus.OK).body(bookService.save(updateRequest));
  }

  /**
   * Deletes an existing book using its unique identifier.
   *
   * @param id the unique identifier of the book to delete
   * @return an empty response indicating successful deletion
   */
  @DeleteMapping("/{id}")
  @Operation(
      summary = "Delete a book",
      description =
          "Deletes an existing book by its unique identifier. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Book deleted successfully.",
        content = @Content),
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
                              "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
                              "traceId": "20eeda716a520f9c598a08b687e542bf"
                            }
                            """)))
  })
  public ResponseEntity<Void> deleteBook(@PathVariable UUID id) {
    bookService.delete(id);
    return ResponseEntity.status(HttpStatus.OK).body(null);
  }
}
