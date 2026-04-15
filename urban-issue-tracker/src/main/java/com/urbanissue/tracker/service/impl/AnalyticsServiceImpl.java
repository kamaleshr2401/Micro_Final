package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.repository.IssueRepository;

import org.springframework.stereotype.Service;

import java.util.*;
 
@Service

public class AnalyticsServiceImpl {
 
    private final IssueRepository issueRepository;
 
    public AnalyticsServiceImpl(IssueRepository issueRepository) {

        this.issueRepository = issueRepository;

    }
 
    public Map<String, Long> getStatusSummary() {

        Map<String, Long> result = new LinkedHashMap<>();

        List<Object[]> rows = issueRepository.countByStatus();

        for (Object[] row : rows) {

            result.put(row[0].toString(), (Long) row[1]);

        }

        return result;

    }
 
    public Map<String, Long> getCategorySummary() {

        Map<String, Long> result = new LinkedHashMap<>();

        List<Object[]> rows = issueRepository.countByCategory();

        for (Object[] row : rows) {

            result.put(row[0].toString(), (Long) row[1]);

        }

        return result;

    }
 
    public Map<String, Long> getWardSummary() {

        Map<String, Long> result = new LinkedHashMap<>();

        List<Object[]> rows = issueRepository.countByWard();

        for (Object[] row : rows) {

            result.put(row[0].toString(), (Long) row[1]);

        }

        return result;

    }
 
    public Map<String, Long> getMonthlyTrend(int year) {

        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",

                           "Jul","Aug","Sep","Oct","Nov","Dec"};

        Map<String, Long> result = new LinkedHashMap<>();

        List<Object[]> rows = issueRepository.monthlyTrend(year);

        for (Object[] row : rows) {

            int monthNum = ((Number) row[0]).intValue();

            result.put(months[monthNum - 1], (Long) row[1]);

        }

        return result;

    }

}
 