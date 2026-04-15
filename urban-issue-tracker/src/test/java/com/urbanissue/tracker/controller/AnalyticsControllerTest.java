package com.urbanissue.tracker.controller;

import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnalyticsController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ disable all security filters
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ✅ Mock service dependency
    @MockBean
    private AnalyticsServiceImpl analyticsService;

    // ✅ CRITICAL: prevent JwtTokenProvider crash
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /* ---------------- /summary ---------------- */

    @Test
    @DisplayName("GET /api/analytics/summary - status summary")
    void summary_shouldReturnStatusSummary() throws Exception {

        Mockito.when(analyticsService.getStatusSummary())
                .thenReturn(Map.of("OPEN", 10L, "CLOSED", 5L));

        mockMvc.perform(get("/api/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Status summary"))
                .andExpect(jsonPath("$.data.OPEN").value(10))
                .andExpect(jsonPath("$.data.CLOSED").value(5));
    }

    /* ---------------- /by-category ---------------- */

    @Test
    @DisplayName("GET /api/analytics/by-category - category summary")
    void byCategory_shouldReturnCategorySummary() throws Exception {

        Mockito.when(analyticsService.getCategorySummary())
                .thenReturn(Map.of("Road", 7L, "Water", 3L));

        mockMvc.perform(get("/api/analytics/by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Category summary"))
                .andExpect(jsonPath("$.data.Road").value(7))
                .andExpect(jsonPath("$.data.Water").value(3));
    }

    /* ---------------- /by-ward ---------------- */

    @Test
    @DisplayName("GET /api/analytics/by-ward - ward summary")
    void byWard_shouldReturnWardSummary() throws Exception {

        Mockito.when(analyticsService.getWardSummary())
                .thenReturn(Map.of("Ward-1", 4L));

        mockMvc.perform(get("/api/analytics/by-ward"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Ward summary"))
                .andExpect(jsonPath("$.data['Ward-1']").value(4));
    }

    /* ---------------- /monthly-trend ---------------- */

    @Test
    @DisplayName("GET /api/analytics/monthly-trend - monthly trend")
    void monthlyTrend_shouldReturnMonthlyTrend() throws Exception {

        Mockito.when(analyticsService.getMonthlyTrend(2026))
                .thenReturn(Map.of("JAN", 2L));

        mockMvc.perform(get("/api/analytics/monthly-trend")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Monthly trend"))
                .andExpect(jsonPath("$.data.JAN").value(2));
    }
}
