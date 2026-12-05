package com.example.springsamples.storage;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for file storage operations.
 *
 * <p>Provides endpoints for uploading, downloading, and deleting files using the configured storage
 * service.
 */
@RestController
@RequestMapping("/api/store")
@Tag(
    name = "Storage",
    description = "Provides endpoints for uploading, downloading, and deleting files")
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
   * @return an empty response with HTTP 200 OK if the upload succeeds
   */
  @PostMapping(value = "/{key}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(
      summary = "Upload a file",
      description =
          "Uploads a file to the configured storage service using the provided storage key")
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
      @Parameter(
              description = "Storage key identifying the file.",
              example = "report.txt",
              required = true)
          @PathVariable
          String key) {
    storageService.uploadFile(key, file);
    return ResponseEntity.ok().build();
  }

  /**
   * Downloads a file from the storage service.
   *
   * @param key the storage key identifying the file
   * @return the file content as a downloadable attachment
   */
  @GetMapping("/{key}")
  @Operation(
      summary = "Download a file",
      description =
          "Downloads a file from the configured storage service using its storage key. "
              + "The response contains the file as a binary attachment.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "File downloaded successfully",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                schema = @Schema(type = "string", format = "binary"))),
    @ApiResponse(
        responseCode = "404",
        description = "File not found",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "FileNotFound",
                        summary = "File not found",
                        value =
                            """
                            {
                              "type": "https://open-elements.com/problems/spring-services/not-found",
                              "title": "Not Found",
                              "status": 404,
                              "detail": "No file under key alpha",
                              "instance": "/api/store/alpha",
                              "traceId": "f969114e25d59f9bc8271c0a3ddd3bcf"
                            }
                            """)))
  })
  public ResponseEntity<InputStreamResource> downloadFile(
      @Parameter(
              description = "Storage key identifying the file.",
              example = "report.txt",
              required = true)
          @PathVariable
          String key) {
    final long size = storageService.getFileSize(key);
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .contentLength(size)
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            ContentDisposition.attachment().filename(key).build().toString())
        .body(new InputStreamResource(storageService.downloadFile(key)));
  }

  /**
   * Deletes a file from the storage service.
   *
   * @param key the storage key identifying the file to delete
   * @return an empty response with HTTP 200 OK if the deletion succeeds
   */
  @DeleteMapping("/{key}")
  @Operation(
      summary = "Delete a file",
      description = "Deletes a file from the configured storage service using its storage key.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "File deleted successfully"),
    @ApiResponse(
        responseCode = "404",
        description = "File not found",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples =
                    @ExampleObject(
                        name = "FileNotFound",
                        summary = "File not found",
                        value =
                            """
                            {
                              "type": "https://open-elements.com/problems/spring-services/not-found",
                              "title": "Not Found",
                              "status": 404,
                              "detail": "No file under key alpha",
                              "instance": "/api/store/alpha",
                              "traceId": "f969114e25d59f9bc8271c0a3ddd3bcf"
                            }
                            """)))
  })
  public ResponseEntity<Void> deleteFile(
      @Parameter(
              description = "Storage key identifying the file.",
              example = "report.txt",
              required = true)
          @PathVariable
          String key) {
    storageService.deleteFile(key);
    return ResponseEntity.ok().build();
  }
}
