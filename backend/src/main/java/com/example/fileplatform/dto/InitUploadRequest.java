package com.example.fileplatform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InitUploadRequest(
        @NotBlank String originalName,
        @NotBlank String md5,
        @NotNull @Min(1) Long size,
        String contentType
) {
}
