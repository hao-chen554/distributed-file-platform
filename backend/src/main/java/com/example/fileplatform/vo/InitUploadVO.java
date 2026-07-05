package com.example.fileplatform.vo;

import java.util.List;

public record InitUploadVO(Long fileId, boolean instantUploaded, Integer chunkSize, Integer totalChunks,
                           List<Integer> uploadedChunks) {
}
