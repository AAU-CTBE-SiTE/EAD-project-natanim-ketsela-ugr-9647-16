
package com.eduflow.auth_service.instructor.port;

import org.springframework.web.multipart.MultipartFile;

public interface DocumentStoragePort {

    String upload(String objectKey, MultipartFile file);

    void delete(String objectKey);
}
