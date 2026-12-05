package com.example.springsamples.storage;

import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import com.openelements.spring.base.services.storage.ObjectStore;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StorageService {
  private final ObjectStore objectStore;

  public StorageService(ObjectStore objectStore) {
    this.objectStore = objectStore;
  }

  public void uploadFile(String key, MultipartFile file) {
    try {
      objectStore.put(key, file.getInputStream(), file.getContentType());
    } catch (IOException e) {
      throw new ProblemException(StandardProblemType.BAD_REQUEST, e.getMessage());
    }
  }

  public void downloadFile(String key) {
    objectStore.get(key);
  }
}
