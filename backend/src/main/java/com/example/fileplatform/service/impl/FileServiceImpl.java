package com.example.fileplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fileplatform.common.BizException;
import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.config.MinioProperties;
import com.example.fileplatform.config.UploadProperties;
import com.example.fileplatform.dto.InitUploadRequest;
import com.example.fileplatform.entity.FileMetadata;
import com.example.fileplatform.entity.UploadChunk;
import com.example.fileplatform.enums.FileStatus;
import com.example.fileplatform.mapper.FileMetadataMapper;
import com.example.fileplatform.mapper.UploadChunkMapper;
import com.example.fileplatform.security.SecurityUtils;
import com.example.fileplatform.service.FileService;
import com.example.fileplatform.storage.ObjectStorageService;
import com.example.fileplatform.vo.InitUploadVO;
import com.example.fileplatform.vo.UploadProgressVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executor;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final FileMetadataMapper fileMapper;
    private final UploadChunkMapper chunkMapper;
    private final UploadProperties uploadProperties;
    private final MinioProperties minioProperties;
    private final ObjectStorageService storageService;
    @Qualifier("mergeExecutor")
    private final Executor mergeExecutor;

    @Override
    @Transactional
    public InitUploadVO initUpload(InitUploadRequest request) {
        Long userId = SecurityUtils.currentUserId();
        FileMetadata existed = fileMapper.selectOne(new LambdaQueryWrapper<FileMetadata>()
                .eq(FileMetadata::getMd5, request.md5())
                .eq(FileMetadata::getStatus, FileStatus.COMPLETED)
                .last("limit 1"));
        if (existed != null) {
            FileMetadata userFile = fileMapper.selectOne(new LambdaQueryWrapper<FileMetadata>()
                    .eq(FileMetadata::getUserId, userId)
                    .eq(FileMetadata::getMd5, request.md5())
                    .last("limit 1"));
            if (userFile == null) {
                // 秒传命中的是物理文件，仍要为当前用户创建一条文件元数据，保证用户文件列表和任务创建可见。
                userFile = new FileMetadata();
                userFile.setUserId(userId);
                userFile.setOriginalName(request.originalName());
                userFile.setMd5(request.md5());
                userFile.setSize(request.size());
                userFile.setChunkSize(existed.getChunkSize());
                userFile.setTotalChunks(existed.getTotalChunks());
                userFile.setStatus(FileStatus.COMPLETED);
                userFile.setBucket(existed.getBucket());
                userFile.setObjectName(existed.getObjectName());
                userFile.setContentType(request.contentType());
                fileMapper.insert(userFile);
            }
            return new InitUploadVO(userFile.getId(), true, userFile.getChunkSize(), userFile.getTotalChunks(), List.of());
        }
        FileMetadata file = fileMapper.selectOne(new LambdaQueryWrapper<FileMetadata>()
                .eq(FileMetadata::getUserId, userId)
                .eq(FileMetadata::getMd5, request.md5())
                .last("limit 1"));
        int chunkSize = Math.toIntExact(uploadProperties.getChunkSize());
        int totalChunks = (int) Math.ceil(request.size() * 1.0 / chunkSize);
        if (file == null) {
            file = new FileMetadata();
            file.setUserId(userId);
            file.setOriginalName(request.originalName());
            file.setMd5(request.md5());
            file.setSize(request.size());
            file.setChunkSize(chunkSize);
            file.setTotalChunks(totalChunks);
            file.setStatus(FileStatus.UPLOADING);
            file.setBucket(minioProperties.getBucket());
            file.setObjectName("raw/" + request.md5() + "/" + request.originalName());
            file.setContentType(request.contentType());
            fileMapper.insert(file);
        }
        return new InitUploadVO(file.getId(), false, chunkSize, totalChunks, uploadedChunks(file.getId()));
    }

    @Override
    @Transactional
    public void uploadChunk(Long fileId, Integer chunkIndex, MultipartFile chunk) {
        Long userId = SecurityUtils.currentUserId();
        FileMetadata file = getOwnedFile(fileId, userId);
        if (file.getStatus() == FileStatus.COMPLETED) {
            return;
        }
        if (chunkIndex < 0 || chunkIndex >= file.getTotalChunks()) {
            throw new BizException("分片序号非法");
        }
        UploadChunk existed = chunkMapper.selectOne(new LambdaQueryWrapper<UploadChunk>()
                .eq(UploadChunk::getFileId, fileId)
                .eq(UploadChunk::getChunkIndex, chunkIndex));
        if (existed != null) {
            return;
        }
        try {
            Path dir = Path.of(uploadProperties.getTempDir(), file.getMd5());
            Files.createDirectories(dir);
            Path chunkPath = dir.resolve(chunkIndex + ".part");
            chunk.transferTo(chunkPath);
            UploadChunk uploadChunk = new UploadChunk();
            uploadChunk.setFileId(fileId);
            uploadChunk.setUserId(userId);
            uploadChunk.setFileMd5(file.getMd5());
            uploadChunk.setChunkIndex(chunkIndex);
            uploadChunk.setChunkSize(chunk.getSize());
            uploadChunk.setChunkPath(chunkPath.toString());
            chunkMapper.insert(uploadChunk);
        } catch (Exception e) {
            throw new BizException("分片上传失败: " + e.getMessage());
        }
    }

    @Override
    public void merge(Long fileId) {
        Long userId = SecurityUtils.currentUserId();
        FileMetadata file = getOwnedFile(fileId, userId);
        if (file.getStatus() == FileStatus.COMPLETED) {
            return;
        }
        int uploaded = uploadedChunks(fileId).size();
        if (uploaded < file.getTotalChunks()) {
            throw new BizException("分片未上传完整");
        }
        file.setStatus(FileStatus.MERGING);
        fileMapper.updateById(file);
        mergeExecutor.execute(() -> mergeInternal(file));
    }

    private void mergeInternal(FileMetadata file) {
        Path merged = Path.of(uploadProperties.getTempDir(), file.getMd5(), "merged.data");
        try (OutputStream output = Files.newOutputStream(merged)) {
            // 按分片序号顺序合并，保证断点续传后生成的最终文件字节顺序稳定。
            for (int i = 0; i < file.getTotalChunks(); i++) {
                Path part = Path.of(uploadProperties.getTempDir(), file.getMd5(), i + ".part");
                Files.copy(part, output);
            }
            try (InputStream input = Files.newInputStream(merged)) {
                storageService.putObject(file.getObjectName(), input, Files.size(merged), file.getContentType());
            }
            file.setStatus(FileStatus.COMPLETED);
            fileMapper.updateById(file);
        } catch (Exception e) {
            file.setStatus(FileStatus.FAILED);
            file.setFailReason(e.getMessage());
            fileMapper.updateById(file);
        }
    }

    @Override
    public UploadProgressVO progress(Long fileId) {
        FileMetadata file = getOwnedFile(fileId, SecurityUtils.currentUserId());
        List<Integer> chunks = uploadedChunks(fileId);
        return new UploadProgressVO(fileId, file.getStatus().name(), file.getTotalChunks(), chunks.size(), chunks);
    }

    @Override
    public PageResult<FileMetadata> list(long page, long size) {
        Page<FileMetadata> p = fileMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<FileMetadata>().eq(FileMetadata::getUserId, SecurityUtils.currentUserId())
                        .orderByDesc(FileMetadata::getCreateTime));
        return new PageResult<>(p.getTotal(), p.getRecords());
    }

    @Override
    public InputStreamResource download(Long fileId) {
        FileMetadata file = getOwnedFile(fileId, SecurityUtils.currentUserId());
        if (file.getStatus() != FileStatus.COMPLETED) {
            throw new BizException("文件尚未上传完成");
        }
        return storageService.getObject(file.getObjectName());
    }

    private FileMetadata getOwnedFile(Long fileId, Long userId) {
        FileMetadata file = fileMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BizException("文件不存在");
        }
        return file;
    }

    private List<Integer> uploadedChunks(Long fileId) {
        return chunkMapper.selectList(new LambdaQueryWrapper<UploadChunk>()
                        .eq(UploadChunk::getFileId, fileId)
                        .orderByAsc(UploadChunk::getChunkIndex))
                .stream().map(UploadChunk::getChunkIndex).toList();
    }
}
