package com.example.app.controller;

import com.example.app.entity.UploadedFile;
import com.example.app.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "relatedId", required = false) Long relatedId,
            @RequestParam(value = "relatedType", required = false) String relatedType,
            @RequestParam(value = "uploaderId", required = false) String uploaderId,
            @RequestParam(value = "uploaderType", required = false) String uploaderType) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            UploadedFile uploadedFile = fileUploadService.uploadFile(
                    file, relatedId, relatedType, uploaderId, uploaderType);
            
            response.put("code", 200);
            response.put("message", "上传成功");
            response.put("data", uploadedFile);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        UploadedFile file = fileUploadService.getFileById(fileId);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path filePath = Paths.get(file.getFilePath());
            Resource resource = new FileSystemResource(filePath);
            
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + file.getFileName() + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/related")
    public ResponseEntity<Map<String, Object>> getFilesByRelated(
            @RequestParam Long relatedId,
            @RequestParam String relatedType) {
        
        Map<String, Object> response = new HashMap<>();
        List<UploadedFile> files = fileUploadService.getFilesByRelated(relatedId, relatedType);
        
        response.put("code", 200);
        response.put("data", files);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/uploader")
    public ResponseEntity<Map<String, Object>> getFilesByUploader(
            @RequestParam String uploaderId,
            @RequestParam String uploaderType) {
        
        Map<String, Object> response = new HashMap<>();
        List<UploadedFile> files = fileUploadService.getFilesByUploader(uploaderId, uploaderType);
        
        response.put("code", 200);
        response.put("data", files);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable Long fileId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            fileUploadService.deleteFile(fileId);
            response.put("code", 200);
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}