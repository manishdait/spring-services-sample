package com.example.springsamples.core.dao;

import com.example.springsamples.core.entity.BookEntity;
import com.openelements.spring.base.data.WithId;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Represents the request and response data for creating or updating a book.
 *
 * @param id unique identifier of the book
 * @param title title of the book
 * @param author of the book
 * @param isbn International Standard Book Number (ISBN) of the book
 */
@Schema(description = "Request and response body representing a book")
public record BookDto(
    @Schema(
            description = "Unique identifier of the book",
            example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,
    @Schema(description = "Title of the book", example = "Clean Code") String title,
    @Schema(description = "Author of the book", example = "Robert C. Martin") String author,
    @Schema(description = "International Standard Book Number (ISBN).", example = "9780132350884")
        String isbn)
    implements WithId {
  @Override
  public @Nullable UUID id() {
    return this.id;
  }

  public static BookDto from(BookEntity book) {
    return new BookDto(book.id(), book.getTitle(), book.getAuthor(), book.getIsbn());
  }
}
