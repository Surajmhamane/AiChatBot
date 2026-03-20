package com.chatwithdocument.backend.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class FileStorageUtil {

    @Value("${file.upload-dir}")
    private String uploadDir;
    private static final Logger log =
        LoggerFactory.getLogger(FileStorageUtil.class);

    public String saveFile(MultipartFile file, Long userId) {

        try {
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String filename = userId + "_" + file.getOriginalFilename();

            Path filePath = uploadPath.resolve(filename);

            Files.copy(file.getInputStream(),
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            return filePath.toString();

        } catch (IOException e) {
            throw new RuntimeException("File storage failed");
        }
    }
        public void deleteFile(String filePath) {

        try {
            Path path = Paths.get(filePath);

            if (Files.exists(path)) {
                Files.delete(path);
            } else {
                log.warn("File not found during deletion: {}", filePath);
            }

        } catch (IOException e) {
            log.error("Error deleting file: {}", filePath, e);
            throw new RuntimeException("File deletion failed");
        }
    }
}