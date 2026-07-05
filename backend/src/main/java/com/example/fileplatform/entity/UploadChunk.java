package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("upload_chunk")
@EqualsAndHashCode(callSuper = true)
public class UploadChunk extends BaseEntity {
    @TableId
    private Long id;
    private Long fileId;
    private Long userId;
    private String fileMd5;
    private Integer chunkIndex;
    private Long chunkSize;
    private String chunkPath;
}
