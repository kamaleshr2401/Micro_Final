package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.request.*;

import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.dto.response.IssueResponse;

import com.urbanissue.tracker.enums.IssueStatus;

import com.urbanissue.tracker.service.impl.IssueServiceImpl;

import com.urbanissue.tracker.util.SecurityUtils;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
 
@RestController

@RequestMapping("/api/issues")

public class IssueController {
 
    private final IssueServiceImpl issueService;
 
    public IssueController(IssueServiceImpl issueService) {

        this.issueService = issueService;

    }
 
    @PostMapping

    @PreAuthorize("hasRole('CITIZEN')")

    public ResponseEntity<ApiResponse<IssueResponse>> reportIssue(

            @Valid @RequestBody CreateIssueRequest req) {

        return ResponseEntity.status(201).body(ApiResponse.success("Issue reported",

            issueService.createIssue(req, null, SecurityUtils.getCurrentUserId())));

    }
 
    @GetMapping("/my")

    @PreAuthorize("hasRole('CITIZEN')")

    public ResponseEntity<ApiResponse<List<IssueResponse>>> myIssues() {

        return ResponseEntity.ok(ApiResponse.success("Issues fetched",

            issueService.getMyCitizenIssues(SecurityUtils.getCurrentUserId())));

    }
 
    @GetMapping("/assigned")

    @PreAuthorize("hasRole('ENGINEER')")

    public ResponseEntity<ApiResponse<List<IssueResponse>>> assignedIssues() {

        return ResponseEntity.ok(ApiResponse.success("Assigned issues fetched",

            issueService.getMyEngineerIssues(SecurityUtils.getCurrentUserId())));

    }
 
    @GetMapping("/{id}")

    public ResponseEntity<ApiResponse<IssueResponse>> getIssue(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Issue fetched",

            issueService.getIssueById(id)));

    }
 
    @GetMapping("/{id}/history")

    public ResponseEntity<ApiResponse<?>> getHistory(@PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("History fetched",

            issueService.getIssueHistory(id)));

    }
 
    @PostMapping(value = "/{id}/resolution-photos", consumes = "multipart/form-data")

    @PreAuthorize("hasRole('ENGINEER')")

    public ResponseEntity<ApiResponse<IssueResponse>> uploadResolutionPhoto(

            @PathVariable Long id,

            @RequestPart("file") MultipartFile file) {

        return ResponseEntity.status(201).body(ApiResponse.success("Resolution photo uploaded",

            issueService.addPhoto(id, file, "RESOLUTION",

                SecurityUtils.getCurrentUserId())));

    }
 
    @PostMapping(value = "/{id}/photos", consumes = "multipart/form-data")

    @PreAuthorize("hasAnyRole('CITIZEN','ENGINEER')")

    public ResponseEntity<ApiResponse<IssueResponse>> uploadPhoto(

            @PathVariable Long id,

            @RequestPart("file") MultipartFile file,

            @RequestPart("photoType") String photoType) {

        return ResponseEntity.status(201).body(ApiResponse.success("Photo uploaded",

            issueService.addPhoto(id, file, photoType, SecurityUtils.getCurrentUserId())));

    }
 
    @PatchMapping("/{id}/start")

    @PreAuthorize("hasRole('ENGINEER')")

    public ResponseEntity<ApiResponse<IssueResponse>> startWork(

            @PathVariable Long id,

            @RequestBody(required = false) UpdateStatusRequest req) {

        if (req == null) req = new UpdateStatusRequest();

        req.setStatus(IssueStatus.IN_PROGRESS);

        return ResponseEntity.ok(ApiResponse.success("Work started",

            issueService.updateStatus(id, req, SecurityUtils.getCurrentUserId())));

    }
 
    @PatchMapping("/{id}/resolve")

    @PreAuthorize("hasRole('ENGINEER')")

    public ResponseEntity<ApiResponse<IssueResponse>> resolveIssue(

            @PathVariable Long id,

            @RequestBody(required = false) UpdateStatusRequest req) {

        if (req == null) req = new UpdateStatusRequest();

        req.setStatus(IssueStatus.RESOLVED);

        return ResponseEntity.ok(ApiResponse.success("Issue resolved",

            issueService.updateStatus(id, req, SecurityUtils.getCurrentUserId())));

    }
 
    

}
 