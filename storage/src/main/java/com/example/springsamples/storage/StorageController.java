package com.example.springsamples.storage;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for file storage operations.
 *
 * <p>Provides endpoints for uploading files to the configured storage service.
 */
@RestController
@RequestMapping("/api/storage")
@Tag(name = "Storage", description = "Endpoints for file storage operations")
public class StorageController {
  private final StorageService storageService;

  public StorageController(StorageService storageService) {
    this.storageService = storageService;
  }

  /**
   * Uploads a file to the storage service.
   *
   * @param file the file to upload
   * @param key the storage key under which the file should be stored
   * @return an empty response with HTTP status 200 if the upload succeeds
   */
  @PostMapping(value = "/upload", consumes = "multipart/form-data")
  @Operation(
      summary = "Upload a file",
      description =
          "Uploads a file to the configured storage service using the provided storage key.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "File uploaded successfully"),
  })
  public ResponseEntity<Void> uploadFile(
      @Parameter(
              description = "File to upload",
              required = true,
              schema = @Schema(type = "string", format = "binary"))
          @RequestParam(name = "file", required = true)
          MultipartFile file,
      @RequestParam(name = "key") String key) {
    storageService.uploadFile(key, file);
    return ResponseEntity.status(HttpStatus.OK).body(null);
  }
}
