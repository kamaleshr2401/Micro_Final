package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.request.AssignIssueRequest;

import com.urbanissue.tracker.dto.request.CreateUserRequest;

import com.urbanissue.tracker.dto.request.UpdateStatusRequest;

import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.dto.response.IssueResponse;

import com.urbanissue.tracker.dto.response.UserResponse;

import com.urbanissue.tracker.enums.IssueStatus;

import com.urbanissue.tracker.service.impl.IssueServiceImpl;

import com.urbanissue.tracker.service.impl.UserServiceImpl;

import com.urbanissue.tracker.util.SecurityUtils;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.util.List;
 
@RestController

@RequestMapping("/api/municipality")

@PreAuthorize("hasRole('MUNICIPALITY')")

public class MunicipalityController {
 
    private final IssueServiceImpl issueService;

    private final UserServiceImpl  userService;
 
    public MunicipalityController(IssueServiceImpl issueService,

                                   UserServiceImpl userService) {

        this.issueService = issueService;

        this.userService  = userService;

    }
 
    @GetMapping("/issues")

    public ResponseEntity<ApiResponse<List<IssueResponse>>> getWardIssues() {

        return ResponseEntity.ok(ApiResponse.success("Ward issues fetched",

            issueService.getIssuesByMunicipality(

                SecurityUtils.getCurrentUserId())));

    }
 
    @PatchMapping("/issues/{id}/assign")

    public ResponseEntity<ApiResponse<IssueResponse>> assignIssue(

            @PathVariable Long id,

            @Valid @RequestBody AssignIssueRequest req) {

        return ResponseEntity.ok(ApiResponse.success("Issue assigned",

            issueService.assignIssue(id, req, SecurityUtils.getCurrentUserId())));

    }
 
    @PatchMapping("/issues/{id}/reject")

    public ResponseEntity<ApiResponse<IssueResponse>> rejectIssue(

            @PathVariable Long id,

            @RequestBody UpdateStatusRequest req) {

        req.setStatus(IssueStatus.REJECTED);

        return ResponseEntity.ok(ApiResponse.success("Issue rejected",

            issueService.updateStatus(id, req, SecurityUtils.getCurrentUserId())));

    }
 
    @PatchMapping("/issues/{id}/sendback")

    public ResponseEntity<ApiResponse<IssueResponse>> sendBack(

            @PathVariable Long id,

            @Valid @RequestBody UpdateStatusRequest req) {

        return ResponseEntity.ok(ApiResponse.success("Issue sent back",

            issueService.sendBackIssue(id, req, SecurityUtils.getCurrentUserId())));

    }
 
    @GetMapping("/engineers")

    public ResponseEntity<ApiResponse<List<UserResponse>>> getEngineers() {

        return ResponseEntity.ok(ApiResponse.success("Engineers fetched",

            userService.getEngineersByMunicipality(

                SecurityUtils.getCurrentUserId())));

    }
 
    @PostMapping("/engineers")

    public ResponseEntity<ApiResponse<UserResponse>> createEngineer(

            @Valid @RequestBody CreateUserRequest req) {

        return ResponseEntity.status(201).body(ApiResponse.success(

            "Engineer created and credentials emailed",

            userService.createEngineerByMunicipality(

                req, SecurityUtils.getCurrentUserId())));

    }
 
    // ❌ escalate endpoint REMOVED

}
 