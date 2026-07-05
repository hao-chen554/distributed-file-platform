package com.example.fileplatform.controller;

import com.example.fileplatform.common.ApiResponse;
import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.dto.InitUploadRequest;
import com.example.fileplatform.entity.FileMetadata;
import com.example.fileplatform.service.FileService;
import com.example.fileplatform.vo.InitUploadVO;
import com.example.fileplatform.vo.UploadProgressVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping("/init")
    public ApiResponse<InitUploadVO> init(@RequestBody @Valid InitUploadRequest request) {
        return ApiResponse.ok(fileService.initUpload(request));
    }

    @PostMapping("/{fileId}/chunks/{chunkIndex}")
    public ApiResponse<Void> uploadChunk(@PathVariable Long fileId, @PathVariable Integer chunkIndex,
                                         @RequestPart("chunk") MultipartFile chunk) {
        fileService.uploadChunk(fileId, chunkIndex, chunk);
        return ApiResponse.ok();
    }

    @PostMapping("/{fileId}/merge")
    public ApiResponse<Void> merge(@PathVariable Long fileId) {
        fileService.merge(fileId);
        return ApiResponse.ok();
    }

    @GetMapping("/{fileId}/progress")
    public ApiResponse<UploadProgressVO> progress(@PathVariable Long fileId) {
        return ApiResponse.ok(fileService.progress(fileId));
    }

    @GetMapping
    public ApiResponse<PageResult<FileMetadata>> list(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long size) {
        return ApiResponse.ok(fileService.list(page, size));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long fileId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileService.download(fileId));
    }
}
