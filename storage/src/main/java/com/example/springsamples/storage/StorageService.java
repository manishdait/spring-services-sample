package com.example.springsamples.storage;

import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import com.openelements.spring.base.services.storage.ObjectNotFoundException;
import com.openelements.spring.base.services.storage.ObjectStore;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Service for managing files in the configured object storage. */
@Service
public class StorageService {
  private final ObjectStore objectStore;

  public StorageService(ObjectStore objectStore) {
    this.objectStore = objectStore;
  }

  /**
   * Uploads a file to the object storage.
   *
   * @param key the storage key under which the file should be stored
   * @param file the file to upload
   * @throws ProblemException if the file cannot be read or uploaded
   */
  public void uploadFile(String key, MultipartFile file) {
    try {
      objectStore.put(key, file.getInputStream(), file.getContentType());
    } catch (IOException e) {
      throw new ProblemException(StandardProblemType.BAD_REQUEST, e.getMessage());
    }
  }

  /**
   * Downloads a file from the object storage.
   *
   * @param key the storage key identifying the file
   * @return an input stream containing the file content
   * @throws ProblemException if no file exists under the specified key
   */
  public InputStream downloadFile(String key) {
    try {
      return objectStore.get(key);
    } catch (ObjectNotFoundException e) {
      throw new ProblemException(StandardProblemType.NOT_FOUND, "No file under key " + key);
    }
  }

  /**
   * Deletes a file from the object storage.
   *
   * @param key the storage key identifying the file to delete
   * @throws ProblemException if no file exists under the specified key
   */
  public void deleteFile(String key) {
    if (!objectStore.delete(key)) {
      throw new ProblemException(StandardProblemType.NOT_FOUND, "No file under key " + key);
    }
  }

  /**
   * Retrieves the size of a stored file in bytes.
   *
   * @param key the storage key identifying the file
   * @return the size of the file in bytes
   * @throws ProblemException if no file exists under the specified key
   */
  public long getFileSize(final String key) {
    return objectStore
        .size(key)
        .orElseThrow(
            () -> new ProblemException(StandardProblemType.NOT_FOUND, "No file under key " + key));
  }
}
