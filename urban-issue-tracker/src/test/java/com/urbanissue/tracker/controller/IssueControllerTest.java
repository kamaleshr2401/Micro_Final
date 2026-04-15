package com.urbanissue.tracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urbanissue.tracker.dto.request.CreateIssueRequest;
import com.urbanissue.tracker.dto.request.UpdateStatusRequest;
import com.urbanissue.tracker.dto.response.IssueResponse;
import com.urbanissue.tracker.enums.IssueStatus;
import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.IssueServiceImpl;
import com.urbanissue.tracker.util.SecurityUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IssueController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ Disable JWT / @PreAuthorize
class IssueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─── Mock dependencies ─────────────────────────────────────
    @MockBean
    private IssueServiceImpl issueService;

    // ✅ prevent JWT bean creation
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final Long USER_ID = 100L;

    // ───────────────────────────────────────────────────────────
    // POST /api/issues
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/issues - citizen reports issue")
    void reportIssue_Returns201() throws Exception {

        CreateIssueRequest req = new CreateIssueRequest();
        req.setTitle("Garbage issue");
        req.setDescription("Overflow near road");

        IssueResponse response = new IssueResponse();
        response.setId(1L);
        response.setTitle("Garbage issue");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.createIssue(any(), any(), eq(USER_ID)))
                    .thenReturn(response);

            mockMvc.perform(post("/api/issues")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message")
                            .value("Issue reported"))
                    .andExpect(jsonPath("$.data.title")
                            .value("Garbage issue"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // GET /api/issues/my
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/issues/my - citizen issues")
    void myIssues_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(2L);
        issue.setTitle("Street light off");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.getMyCitizenIssues(USER_ID))
                    .thenReturn(List.of(issue));

            mockMvc.perform(get("/api/issues/my"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Issues fetched"))
                    .andExpect(jsonPath("$.data[0].title")
                            .value("Street light off"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // GET /api/issues/assigned
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/issues/assigned - engineer issues")
    void assignedIssues_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(3L);
        issue.setTitle("Water leakage");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.getMyEngineerIssues(USER_ID))
                    .thenReturn(List.of(issue));

            mockMvc.perform(get("/api/issues/assigned"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Assigned issues fetched"))
                    .andExpect(jsonPath("$.data[0].title")
                            .value("Water leakage"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // GET /api/issues/{id}
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/issues/{id} - get issue by id")
    void getIssue_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(4L);
        issue.setTitle("Drain blockage");

        when(issueService.getIssueById(4L))
                .thenReturn(issue);

        mockMvc.perform(get("/api/issues/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Issue fetched"))
                .andExpect(jsonPath("$.data.title")
                        .value("Drain blockage"));
    }

    // ───────────────────────────────────────────────────────────
    // PATCH /api/issues/{id}/start
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("PATCH /api/issues/{id}/start - engineer starts work")
    void startWork_Returns200() throws Exception {

        IssueResponse response = new IssueResponse();
        response.setStatus(IssueStatus.IN_PROGRESS.name());

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.updateStatus(anyLong(), any(), eq(USER_ID)))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/issues/5/start"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Work started"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // PATCH /api/issues/{id}/resolve
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("PATCH /api/issues/{id}/resolve - engineer resolves issue")
    void resolveIssue_Returns200() throws Exception {

        IssueResponse response = new IssueResponse();
        response.setStatus(IssueStatus.RESOLVED.name());

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.updateStatus(anyLong(), any(), eq(USER_ID)))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/issues/6/resolve"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Issue resolved"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // POST /api/issues/{id}/photos
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/issues/{id}/photos - upload photo")
    void uploadPhoto_Returns201() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "dummy-image".getBytes()
        );

        IssueResponse response = new IssueResponse();
        response.setId(7L);

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(USER_ID);

            when(issueService.addPhoto(
                    anyLong(), any(), anyString(), eq(USER_ID)))
                    .thenReturn(response);

            mockMvc.perform(multipart("/api/issues/7/photos")
                            .file(file)
                            .param("photoType", "GENERAL"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message")
                            .value("Photo uploaded"));
        }
    }
}