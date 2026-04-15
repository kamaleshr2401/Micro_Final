package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.repository.IssueRepository;

import org.springframework.stereotype.Service;
 
import java.io.PrintWriter;

import java.io.StringWriter;

import java.time.LocalDateTime;

import java.time.format.DateTimeFormatter;

import java.util.ArrayList;

import java.util.LinkedHashMap;

import java.util.List;

import java.util.Map;
 
@Service

public class ReportService {
 
    private final IssueRepository issueRepository;

    private static final DateTimeFormatter FMT =

        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
 
    // ✅ Manual constructor injection — replaces @RequiredArgsConstructor

    public ReportService(IssueRepository issueRepository) {

        this.issueRepository = issueRepository;

    }
 
    // ── CSV Report
    public String generateCsv(Long wardId, String status,

                               LocalDateTime startDate, LocalDateTime endDate) {
 
        List<com.urbanissue.tracker.entity.Issue> issues =

            issueRepository.findForReport(wardId, status, startDate, endDate);
 
        StringWriter sw = new StringWriter();

        PrintWriter  pw = new PrintWriter(sw);
 
        // Header row

        pw.println(

            "Issue ID,Title,Status,Category,Department," +

            "Ward,District,Assigned Engineer,Citizen Name,Citizen Phone," +

            "Created At,Closed At,Resolution Time (hrs),Address,Description"

        );
 
        for (com.urbanissue.tracker.entity.Issue issue : issues) {
 
            String engineer = issue.getEngineer() != null

                ? escape(issue.getEngineer().getName())

                : "Unassigned";
 
            String closedAt = issue.getClosedAt() != null

                ? issue.getClosedAt().format(FMT)

                : "";
 
            String resolutionHrs = "";

            if (issue.getClosedAt() != null) {

                long hrs = java.time.Duration

                    .between(issue.getCreatedAt(), issue.getClosedAt())

                    .toHours();

                resolutionHrs = String.valueOf(hrs);

            }
 
            pw.printf("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",

                issue.getId(),

                escape(issue.getTitle()),

                issue.getStatus(),

                escape(issue.getCategory().getName()),

                escape(issue.getCategory().getDepartment()),

                escape(issue.getWard().getName()),

                escape(issue.getWard().getDistrict()),

                engineer,

                escape(issue.getCitizen().getName()),

                issue.getCitizen().getPhone() != null

                    ? issue.getCitizen().getPhone() : "",

                issue.getCreatedAt().format(FMT),

                closedAt,

                resolutionHrs,

                escape(issue.getAddress() != null ? issue.getAddress() : ""),

                escape(issue.getDescription())

            );

        }
 
        pw.flush();

        return sw.toString();

    }
 
    // Wraps value in quotes and escapes inner quotes for CSV safety

    private String escape(String v) {

        if (v == null) return "";

        return "\"" + v.replace("\"", "\"\"") + "\"";

    }
 
    // ── Heatmap Data ──────────────────────────────────────────────────────────

    public List<Map<String, Object>> getWardHeatmap() {

        List<Object[]> rows = issueRepository.getWardHeatmapData();

        List<Map<String, Object>> result = new ArrayList<>();
 
        for (Object[] r : rows) {

            Map<String, Object> m = new LinkedHashMap<>();

            m.put("wardId",     r[0]);

            m.put("wardName",   r[1]);

            m.put("district",   r[2]);

            m.put("total",      r[3]);

            m.put("resolved",   r[4]);

            m.put("open",       r[5]);

            m.put("inProgress", r[6]);

            result.add(m);

        }
 
        return result;

    }

}
 