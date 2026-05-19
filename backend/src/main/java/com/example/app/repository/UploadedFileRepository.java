package com.example.app.repository;

import com.example.app.entity.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
    List<UploadedFile> findByRelatedIdAndRelatedType(Long relatedId, String relatedType);
    List<UploadedFile> findByUploaderIdAndUploaderType(String uploaderId, String uploaderType);
}