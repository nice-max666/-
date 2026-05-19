package com.example.app.service;

import com.example.app.entity.UploadedFile;
import com.example.app.repository.UploadedFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {

    @Autowired
    private UploadedFileRepository fileRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public UploadedFile uploadFile(MultipartFile file, Long relatedId, String relatedType, 
                                   String uploaderId, String uploaderType) throws IOException {
        // 确保上传目录存在
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + extension;

        // 保存文件
        Path filePath = uploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath);

        // 保存文件信息到数据库
        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setFileName(originalFilename);
        uploadedFile.setFilePath(filePath.toString());
        uploadedFile.setFileSize(file.getSize());
        uploadedFile.setFileType(file.getContentType());
        uploadedFile.setRelatedId(relatedId);
        uploadedFile.setRelatedType(relatedType);
        uploadedFile.setUploaderId(uploaderId);
        uploadedFile.setUploaderType(uploaderType);

        return fileRepository.save(uploadedFile);
    }

    public UploadedFile getFileById(Long fileId) {
        return fileRepository.findById(fileId).orElse(null);
    }

    public List<UploadedFile> getFilesByRelated(Long relatedId, String relatedType) {
        return fileRepository.findByRelatedIdAndRelatedType(relatedId, relatedType);
    }

    public List<UploadedFile> getFilesByUploader(String uploaderId, String uploaderType) {
        return fileRepository.findByUploaderIdAndUploaderType(uploaderId, uploaderType);
    }

    public void deleteFile(Long fileId) throws IOException {
        UploadedFile file = fileRepository.findById(fileId).orElse(null);
        if (file != null) {
            // 删除物理文件
            Path filePath = Paths.get(file.getFilePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
            // 删除数据库记录
            fileRepository.delete(file);
        }
    }
}