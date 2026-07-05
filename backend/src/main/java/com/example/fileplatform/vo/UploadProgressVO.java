package com.example.fileplatform.vo;

import java.util.List;

public record UploadProgressVO(Long fileId, String status, Integer totalChunks, Integer uploadedCount,
                               List<Integer> uploadedChunks) {
}
