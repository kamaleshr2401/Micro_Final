package com.urbanissue.tracker.controller;
 
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.core.io.Resource;

import org.springframework.core.io.UrlResource;

import org.springframework.http.HttpHeaders;

import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
 
import java.net.URLDecoder;

import java.nio.charset.StandardCharsets;

import java.nio.file.Files;

import java.nio.file.Path;

import java.nio.file.Paths;
 
@RestController

public class FileController {
 
    @Value("${app.upload.dir}")

    private String uploadDir;
 
    @GetMapping("/api/uploads/**")

    public ResponseEntity<Resource> serveFile(HttpServletRequest request) {

        try {

            String requestURI = request.getRequestURI();

            String filename   = requestURI.substring("/api/uploads/".length());
 
            // ✅ Decode %20 spaces and other URL-encoded characters

            filename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
 
            System.out.println(">>> Serving file: " + filename);
 
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
 
            System.out.println(">>> Full path: " + filePath.toAbsolutePath());

            System.out.println(">>> Exists: " + Files.exists(filePath));
 
            Resource resource = new UrlResource(filePath.toUri());
 
            if (!resource.exists() || !resource.isReadable()) {

                System.out.println(">>> NOT FOUND or NOT READABLE");

                return ResponseEntity.notFound().build();

            }
 
            String contentType = Files.probeContentType(filePath);

            if (contentType == null) contentType = "application/octet-stream";
 
            return ResponseEntity.ok()

                .contentType(MediaType.parseMediaType(contentType))

                .header(HttpHeaders.CONTENT_DISPOSITION,

                        "inline; filename=\"" + resource.getFilename() + "\"")

                .body(resource);
 
        } catch (Exception e) {

            System.out.println(">>> ERROR: " + e.getMessage());

            return ResponseEntity.internalServerError().build();

        }

    }

}
 