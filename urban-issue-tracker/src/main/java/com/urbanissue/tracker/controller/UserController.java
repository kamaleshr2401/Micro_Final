package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.request.CreateUserRequest;

import com.urbanissue.tracker.dto.response.*;

import com.urbanissue.tracker.entity.Category;

import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.entity.Ward;

import com.urbanissue.tracker.enums.Role;

import com.urbanissue.tracker.enums.UserStatus;

import com.urbanissue.tracker.exception.BadRequestException;

import com.urbanissue.tracker.exception.ResourceNotFoundException;

import com.urbanissue.tracker.repository.*;

import com.urbanissue.tracker.service.EmailService;

import jakarta.validation.Valid;

import org.apache.commons.lang3.RandomStringUtils;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.web.bind.annotation.*;
 
import java.util.List;

import java.util.stream.Collectors;
 
@RestController

public class UserController {
 
    private final UserRepository userRepository;

    private final WardRepository wardRepository;

    private final CategoryRepository categoryRepository;

    private final EmailService emailService;

    private final PasswordEncoder passwordEncoder;
 
    public UserController(UserRepository userRepository,

                          WardRepository wardRepository,

                          CategoryRepository categoryRepository,

                          EmailService emailService,

                          PasswordEncoder passwordEncoder) {

        this.userRepository     = userRepository;

        this.wardRepository     = wardRepository;

        this.categoryRepository = categoryRepository;

        this.emailService       = emailService;

        this.passwordEncoder    = passwordEncoder;

    }
 
    // ══════════════════════════════════════════════════════════════

    //  WARD ENDPOINTS  →  /api/admin/wards

    // ══════════════════════════════════════════════════════════════
 
    @GetMapping("/api/admin/wards")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<List<Ward>>> getAllWards() {

        return ResponseEntity.ok(

            ApiResponse.success("Wards fetched", wardRepository.findAll()));

    }
 
    @PostMapping("/api/admin/wards")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Ward>> createWard(

            @RequestBody WardRequest req) {

        if (wardRepository.findByName(req.getName()).isPresent())

            throw new BadRequestException("Ward already exists: " + req.getName());

        Ward ward = new Ward();

        ward.setName(req.getName());

        Ward saved = wardRepository.save(ward);

        return ResponseEntity.status(201)

                .body(ApiResponse.success("Ward created", saved));

    }
 
    @DeleteMapping("/api/admin/wards/{id}")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Void>> deleteWard(@PathVariable Long id) {

        wardRepository.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("Ward not found"));

        wardRepository.deleteById(id);

        return ResponseEntity.ok(ApiResponse.success("Ward deleted", null));

    }
 
    // ══════════════════════════════════════════════════════════════

    //  CATEGORY ENDPOINTS  →  /api/admin/categories

    // ══════════════════════════════════════════════════════════════
 
    @GetMapping("/api/admin/categories")

    @PreAuthorize("hasAnyRole('ADMIN','MUNICIPALITY','ENGINEER','CITIZEN')")

    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {

        return ResponseEntity.ok(

            ApiResponse.success("Categories fetched", categoryRepository.findAll()));

    }
    @GetMapping("/api/public/wards")
    public ResponseEntity<ApiResponse<List<Ward>>> getPublicWards() {
        return ResponseEntity.ok(
            ApiResponse.success("Wards fetched", wardRepository.findAll()));
    }
    @PostMapping("/api/admin/categories")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Category>> createCategory(

            @RequestBody CategoryRequest req) {

        Category cat = new Category();

        cat.setName(req.getName());

        cat.setDepartment(req.getDepartment());

        cat.setDefaultSlaHours(req.getDefaultSlaHours());

        Category saved = categoryRepository.save(cat);

        return ResponseEntity.status(201)

                .body(ApiResponse.success("Category created", saved));

    }
 
    @DeleteMapping("/api/admin/categories/{id}")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {

        categoryRepository.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        categoryRepository.deleteById(id);

        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));

    }
 
    // ══════════════════════════════════════════════════════════════

    //  USER ENDPOINTS  →  /api/admin/users  &  /api/users

    // ══════════════════════════════════════════════════════════════
 
    // Admin creates Municipality

    @PostMapping("/api/admin/users/municipality")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<UserResponse>> createMunicipality(

            @Valid @RequestBody CreateUserRequest req) {

        return ResponseEntity.status(201).body(

            ApiResponse.success("Municipality Officer created",

                createUserWithRole(req, Role.MUNICIPALITY, null)));

    }
 
    // Admin creates Engineer  (admin assigns to any ward)

    @PostMapping("/api/admin/users/engineer")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<UserResponse>> createEngineerByAdmin(

            @Valid @RequestBody CreateUserRequest req) {

        return ResponseEntity.status(201).body(

            ApiResponse.success("Engineer created",

                createUserWithRole(req, Role.ENGINEER, null)));

    }
 
    // Municipality creates Engineer (auto-inherits municipality's ward)

    @PostMapping("/api/users/engineer")

    @PreAuthorize("hasRole('MUNICIPALITY')")

    public ResponseEntity<ApiResponse<UserResponse>> createEngineerByMunicipality(

            @Valid @RequestBody CreateUserRequest req,

            Authentication auth) {

        User officer = userRepository.findByEmail(auth.getName()).orElseThrow();

        Long wardId = officer.getWard() != null ? officer.getWard().getId() : null;

        return ResponseEntity.status(201).body(

            ApiResponse.success("Engineer created",

                createUserWithRole(req, Role.ENGINEER, wardId)));

    }
 
    // GET all users — Admin only

    @GetMapping("/api/admin/users")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {

        List<UserResponse> users = userRepository.findAll()

                .stream().map(this::toUserResponse).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Users fetched", users));

    }
 
    // GET engineers — Municipality sees own ward engineers

    @GetMapping("/api/users/engineers")

    @PreAuthorize("hasAnyRole('MUNICIPALITY','ADMIN')")

    public ResponseEntity<ApiResponse<List<UserResponse>>> getEngineers(

            Authentication auth) {

        User officer = userRepository.findByEmail(auth.getName()).orElseThrow();

        List<User> engineers = officer.getRole() == Role.ADMIN

            ? userRepository.findByRole(Role.ENGINEER)

            : userRepository.findByRoleAndWardId(Role.ENGINEER,

                officer.getWard() != null ? officer.getWard().getId() : null);

        return ResponseEntity.ok(ApiResponse.success("Engineers fetched",

            engineers.stream().map(this::toUserResponse).collect(Collectors.toList())));

    }
 
    // PATCH deactivate user

    @PatchMapping("/api/admin/users/{id}/deactivate")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable Long id) {

        User user = userRepository.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setStatus(UserStatus.INACTIVE);

        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.success("User deactivated", null));

    }
 
    // ══════════════════════════════════════════════════════════════

    //  PRIVATE HELPERS

    // ══════════════════════════════════════════════════════════════
 
    private UserResponse createUserWithRole(CreateUserRequest req,

                                             Role role, Long overrideWardId) {

        if (userRepository.existsByEmail(req.getEmail()))

            throw new BadRequestException("Email already in use");
 
        String tempPass = RandomStringUtils.randomAlphanumeric(10);
 
        User.Builder builder = User.builder()

            .name(req.getName())

            .email(req.getEmail())

            .password(passwordEncoder.encode(tempPass))

            .role(role)

            .status(UserStatus.ACTIVE)

            .emailVerified(true)

            .mustChangePassword(true);
 
        // Resolve ward: override (municipality flow) > request wardId > none

        Long wardId = overrideWardId != null ? overrideWardId : req.getWardId();

        if (wardId != null) {

            builder.ward(wardRepository.findById(wardId)

                .orElseThrow(() -> new ResourceNotFoundException("Ward not found")));

        }
 
        if (req.getPhone()   != null) builder.phone(req.getPhone());

        if (req.getAddress() != null) builder.address(req.getAddress());
 
        User saved = userRepository.save(builder.build());

        emailService.sendCredentials(saved.getEmail(), saved.getName(), tempPass);

        return toUserResponse(saved);

    }
 
    private UserResponse toUserResponse(User u) {

        UserResponse r = new UserResponse();

        r.setId(u.getId());

        r.setName(u.getName());

        r.setEmail(u.getEmail());

        r.setRole(u.getRole().name());

        r.setStatus(u.getStatus().name());

        r.setWardName(u.getWard() != null ? u.getWard().getName() : null);

        r.setPhone(u.getPhone());

        r.setAddress(u.getAddress());

        return r;

    }
 
    // ══════════════════════════════════════════════════════════════

    //  INNER REQUEST DTOs

    // ══════════════════════════════════════════════════════════════
 
    static class WardRequest {

        private String name;

        public String getName() { return name; }

        public void setName(String name) { this.name = name; }

    }
 
    static class CategoryRequest {

        private String name;

        private String department;

        private Integer defaultSlaHours;

        public String getName() { return name; }

        public void setName(String n) { this.name = n; }

        public String getDepartment() { return department; }

        public void setDepartment(String d) { this.department = d; }

        public Integer getDefaultSlaHours() { return defaultSlaHours; }

        public void setDefaultSlaHours(Integer h) { this.defaultSlaHours = h; }

    }

}
 