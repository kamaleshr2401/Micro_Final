package com.urbanissue.tracker.controller;

import com.urbanissue.tracker.dto.response.IssueResponse;
import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.IssueServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MapController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ Disable JWT / @PreAuthorize
class MapControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Mock dependencies ──────────────────────────────────────
    @MockBean
    private IssueServiceImpl issueService;

    // ✅ Prevent JWT filter bean initialization
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ───────────────────────────────────────────────────────────
    // GET /api/map/issues (without wardId)
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/map/issues - no wardId - returns all map issues")
    void getMapIssues_NoWardId_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(1L);
        issue.setTitle("Garbage overflow");

        when(issueService.getMapIssues(null))
                .thenReturn(List.of(issue));

        mockMvc.perform(get("/api/map/issues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Map issues fetched"))
                .andExpect(jsonPath("$.data[0].title")
                        .value("Garbage overflow"));
    }

    // ───────────────────────────────────────────────────────────
    // GET /api/map/issues?wardId=1
    // ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/map/issues?wardId=1 - returns ward-specific issues")
    void getMapIssues_WithWardId_Returns200() throws Exception {

        IssueResponse issue = new IssueResponse();
        issue.setId(2L);
        issue.setTitle("Street light not working");

        when(issueService.getMapIssues(1L))
                .thenReturn(List.of(issue));

        mockMvc.perform(get("/api/map/issues")
                        .param("wardId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Map issues fetched"))
                .andExpect(jsonPath("$.data[0].title")
                        .value("Street light not working"));
    }
}