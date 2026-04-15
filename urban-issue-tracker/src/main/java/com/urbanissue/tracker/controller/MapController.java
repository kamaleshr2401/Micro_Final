package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.dto.response.IssueResponse;

import com.urbanissue.tracker.service.impl.IssueServiceImpl;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.util.List;
 
@RestController

@RequestMapping("/api/map")

@PreAuthorize("hasAnyRole('MUNICIPALITY','ADMIN')")

public class MapController {
 
    private final IssueServiceImpl issueService;
 
    public MapController(IssueServiceImpl issueService) {

        this.issueService = issueService;

    }
 
    @GetMapping("/issues")

    public ResponseEntity<ApiResponse<List<IssueResponse>>> getMapIssues(

            @RequestParam(required = false) Long wardId) {

        return ResponseEntity.ok(ApiResponse.success("Map issues fetched",

            issueService.getMapIssues(wardId)));

    }

}
 