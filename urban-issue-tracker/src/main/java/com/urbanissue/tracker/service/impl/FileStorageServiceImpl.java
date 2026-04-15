package com.urbanissue.tracker.service.impl;
 
import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.nio.file.*;

import java.util.UUID;
 
@Service

public class FileStorageServiceImpl {
 
    private static final Logger log = LoggerFactory.getLogger(FileStorageServiceImpl.class);
 
    @Value("${app.upload.dir}")

    private String uploadDir;
 
    public FileStorageServiceImpl() {}
 
    public String storeFile(MultipartFile file) {

        try {

            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {

                Files.createDirectories(uploadPath);

            }

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();

            Path filePath = uploadPath.resolve(filename);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/api/uploads/" + filename;

        } catch (IOException e) {

            log.error("File storage failed: {}", e.getMessage());

            throw new RuntimeException("Could not store file: " + e.getMessage());

        }

    }

}
 