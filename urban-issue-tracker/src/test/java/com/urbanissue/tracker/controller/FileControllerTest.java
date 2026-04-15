package com.urbanissue.tracker.controller;

import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FileController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
        "app.upload.dir=${java.io.tmpdir}/uploads-test"
})
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ✅ Prevent JwtAuthenticationFilter → JwtTokenProvider crash
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private Path uploadDir;
    private Path testFile;

    @BeforeEach
    void setup() throws Exception {
        uploadDir = Paths.get(
                System.getProperty("java.io.tmpdir"),
                "uploads-test"
        );
        Files.createDirectories(uploadDir);

        // ✅ File with space to test %20 decoding
        testFile = uploadDir.resolve("test file.txt");
        Files.writeString(testFile, "Hello File Controller");
    }

    @AfterEach
    void cleanup() throws Exception {
        Files.deleteIfExists(testFile);
        Files.deleteIfExists(uploadDir);
    }

    // ─────────────────────────────────────────────
    // ✅ File exists case
    // ─────────────────────────────────────────────
    @Test
    void serveFile_FileExists_Returns200() throws Exception {

        mockMvc.perform(get("/api/uploads/test%20file.txt")
                .with(request -> {
                    // ✅ Ensure controller sees the exact URI
                    request.setRequestURI("/api/uploads/test%20file.txt");
                    return request;
                }))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"test file.txt\""
                ))
                .andExpect(content().string("Hello File Controller"));
    }

    // ─────────────────────────────────────────────
    // ✅ File not found case
    // ─────────────────────────────────────────────
    @Test
    void serveFile_FileNotFound_Returns404() throws Exception {

        mockMvc.perform(get("/api/uploads/missing.txt")
                .with(request -> {
                    request.setRequestURI("/api/uploads/missing.txt");
                    return request;
                }))
                .andExpect(status().isNotFound());
    }
}