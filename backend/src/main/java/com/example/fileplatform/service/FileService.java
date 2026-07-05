package com.example.fileplatform.service;

import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.dto.InitUploadRequest;
import com.example.fileplatform.entity.FileMetadata;
import com.example.fileplatform.vo.InitUploadVO;
import com.example.fileplatform.vo.UploadProgressVO;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    InitUploadVO initUpload(InitUploadRequest request);

    void uploadChunk(Long fileId, Integer chunkIndex, MultipartFile chunk);

    void merge(Long fileId);

    UploadProgressVO progress(Long fileId);

    PageResult<FileMetadata> list(long page, long size);

    InputStreamResource download(Long fileId);
}
