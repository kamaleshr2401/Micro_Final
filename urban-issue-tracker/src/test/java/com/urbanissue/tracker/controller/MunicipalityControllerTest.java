package com.urbanissue.tracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urbanissue.tracker.dto.request.AssignIssueRequest;
import com.urbanissue.tracker.dto.request.CreateUserRequest;
import com.urbanissue.tracker.dto.request.UpdateStatusRequest;
import com.urbanissue.tracker.dto.response.IssueResponse;
import com.urbanissue.tracker.dto.response.UserResponse;
import com.urbanissue.tracker.enums.IssueStatus;
import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.IssueServiceImpl;
import com.urbanissue.tracker.service.impl.UserServiceImpl;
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
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MunicipalityController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ Disable Spring Security filters
class MunicipalityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Mocked Dependencies ────────────────────────────────────
    @MockBean
    private IssueServiceImpl issueService;

    @MockBean
    private UserServiceImpl userService;

    // ✅ Prevent JWT filter bean creation
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final Long MUNICIPALITY_USER_ID = 10L;

    // ───────────────────────────────────────────────────────────
    // GET /api/municipality/issues
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /municipality/issues - returns ward issues")
    void getWardIssues_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(1L);
        issue.setTitle("Water leakage");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(issueService.getIssuesByMunicipality(MUNICIPALITY_USER_ID))
                    .thenReturn(List.of(issue));

            mockMvc.perform(get("/api/municipality/issues"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Ward issues fetched"))
                    .andExpect(jsonPath("$.data[0].title")
                            .value("Water leakage"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // PATCH /issues/{id}/assign
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("PATCH /issues/{id}/assign - assigns issue")
    void assignIssue_Returns200() throws Exception {

        AssignIssueRequest req = new AssignIssueRequest();
        req.setEngineerId(5L);

        IssueResponse response = new IssueResponse();
        response.setId(1L);

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(issueService.assignIssue(
                    anyLong(), any(), anyLong()))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/municipality/issues/1/assign")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Issue assigned"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // PATCH /issues/{id}/reject
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("PATCH /issues/{id}/reject - rejects issue")
    void rejectIssue_Returns200() throws Exception {

        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setRemarks("Invalid complaint");

        IssueResponse response = new IssueResponse();
        response.setId(2L);
        response.setStatus(IssueStatus.REJECTED.name());

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(issueService.updateStatus(
                    anyLong(), any(UpdateStatusRequest.class), anyLong()))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/municipality/issues/2/reject")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Issue rejected"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // PATCH /issues/{id}/sendback
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("PATCH /issues/{id}/sendback - sends issue back")
    void sendBack_Returns200() throws Exception {

        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setRemarks("Need clarification");

        IssueResponse response = new IssueResponse();
        response.setId(3L);

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(issueService.sendBackIssue(
                    anyLong(), any(UpdateStatusRequest.class), anyLong()))
                    .thenReturn(response);

            mockMvc.perform(patch("/api/municipality/issues/3/sendback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Issue sent back"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // GET /api/municipality/engineers
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /municipality/engineers - returns engineers")
    void getEngineers_Returns200() throws Exception {

        UserResponse engineer = new UserResponse();
        engineer.setId(20L);
        engineer.setName("Engineer One");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(userService.getEngineersByMunicipality(MUNICIPALITY_USER_ID))
                    .thenReturn(List.of(engineer));

            mockMvc.perform(get("/api/municipality/engineers"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Engineers fetched"))
                    .andExpect(jsonPath("$.data[0].name")
                            .value("Engineer One"));
        }
    }

    // ───────────────────────────────────────────────────────────
    // POST /api/municipality/engineers
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /municipality/engineers - creates engineer")
    void createEngineer_Returns201() throws Exception {

        // ✅ NO password field — system generates it internally
        CreateUserRequest req = new CreateUserRequest();
        req.setName("New Engineer");
        req.setEmail("eng@example.com");
        req.setPhone("9876543210");
        req.setAddress("Chennai");
        req.setWardId(1L);

        UserResponse response = new UserResponse();
        response.setId(30L);
        response.setName("New Engineer");

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(MUNICIPALITY_USER_ID);

            when(userService.createEngineerByMunicipality(
                    any(CreateUserRequest.class), anyLong()))
                    .thenReturn(response);

            mockMvc.perform(post("/api/municipality/engineers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message")
                            .value("Engineer created and credentials emailed"))
                    .andExpect(jsonPath("$.data.name")
                            .value("New Engineer"));
        }
    }
}
