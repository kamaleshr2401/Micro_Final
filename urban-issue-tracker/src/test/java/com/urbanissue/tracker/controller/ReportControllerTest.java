package com.urbanissue.tracker.controller;

import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ disable Spring Security completely
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ✅ Mock business service
    @MockBean
    private ReportService reportService;

    // ✅ CRITICAL: stop JWT filter from loading
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ─────────────────────────────────────────────────────────
    // CSV REPORT TEST
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/report/csv returns CSV file")
    void downloadCsv_ReturnsCsvFile() throws Exception {

        String csv =
                "Issue ID,Title,Status\n" +
                "1,\"Pothole\",\"RESOLVED\"";

        when(reportService.generateCsv(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(csv);

        mockMvc.perform(get("/api/admin/report/csv")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-01-31"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        containsString("issues-report-2024-01-01-to-2024-01-31.csv")
                ))
                .andExpect(content().contentType(
                        MediaType.parseMediaType("text/csv; charset=UTF-8")
                ))
                .andExpect(content().string(containsString("Issue ID")))
                .andExpect(content().string(containsString("Pothole")));
    }

    // ─────────────────────────────────────────────────────────
    // HEATMAP TEST
    // ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/report/heatmap returns heatmap JSON")
    void getHeatmap_Returns200() throws Exception {

        List<Map<String, Object>> heatmap = List.of(
                Map.of(
                        "wardId", 1L,
                        "wardName", "Ward 1",
                        "district", "Chennai",
                        "total", 10L,
                        "resolved", 6L,
                        "open", 3L,
                        "inProgress", 1L
                )
        );

        when(reportService.getWardHeatmap()).thenReturn(heatmap);

        mockMvc.perform(get("/api/admin/report/heatmap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].wardId").value(1))
                .andExpect(jsonPath("$[0].wardName").value("Ward 1"))
                .andExpect(jsonPath("$[0].total").value(10))
                .andExpect(jsonPath("$[0].resolved").value(6))
                .andExpect(jsonPath("$[0].open").value(3))
                .andExpect(jsonPath("$[0].inProgress").value(1));
    }
}