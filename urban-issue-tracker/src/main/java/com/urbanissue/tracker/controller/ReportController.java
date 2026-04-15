package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.service.impl.ReportService;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.http.HttpHeaders;

import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;
 
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;

import java.util.List;

import java.util.Map;
 
@RestController

@RequestMapping("/api/admin/report")

@PreAuthorize("hasRole('ADMIN')")

public class ReportController {
 
    private final ReportService reportService;
 
    // ✅ Manual constructor injection — replaces @RequiredArgsConstructor

    public ReportController(ReportService reportService) {

        this.reportService = reportService;

    }
 
    /**

     * GET /api/admin/report/csv

     * Params: startDate (required), endDate (required),

     *         wardId (optional), status (optional)

     */

    @GetMapping("/csv")

    public ResponseEntity<byte[]> downloadCsv(

        @RequestParam(required = false) Long wardId,

        @RequestParam(required = false) String status,

        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate

    ) {

        String csv = reportService.generateCsv(

            wardId,

            (status != null && status.isBlank()) ? null : status,

            startDate.atStartOfDay(),

            endDate.atTime(23, 59, 59)

        );
 
        byte[] bytes    = csv.getBytes(StandardCharsets.UTF_8);

        String filename = "issues-report-" + startDate + "-to-" + endDate + ".csv";
 
        return ResponseEntity.ok()

            .header(HttpHeaders.CONTENT_DISPOSITION,

                    "attachment; filename=\"" + filename + "\"")

            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))

            .body(bytes);

    }
 
    /**

     * GET /api/admin/report/heatmap

     * Returns ward-wise issue counts for the heatmap

     */

    @GetMapping("/heatmap")

    public ResponseEntity<List<Map<String, Object>>> getHeatmap() {

        return ResponseEntity.ok(reportService.getWardHeatmap());

    }

}
 