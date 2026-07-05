package com.example.fileplatform.storage;

import org.springframework.core.io.InputStreamResource;

import java.io.InputStream;

public interface ObjectStorageService {
    void ensureBucket();

    void putObject(String objectName, InputStream inputStream, long size, String contentType);

    InputStreamResource getObject(String objectName);
}
