package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.fileplatform.enums.FileStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("file_metadata")
@EqualsAndHashCode(callSuper = true)
public class FileMetadata extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String originalName;
    private String md5;
    private Long size;
    private Integer chunkSize;
    private Integer totalChunks;
    private FileStatus status;
    private String bucket;
    private String objectName;
    private String contentType;
    private String failReason;
}
