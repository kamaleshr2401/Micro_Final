package com.urbanissue.tracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urbanissue.tracker.entity.Category;
import com.urbanissue.tracker.entity.User;
import com.urbanissue.tracker.entity.Ward;
import com.urbanissue.tracker.enums.Role;
import com.urbanissue.tracker.enums.UserStatus;
import com.urbanissue.tracker.repository.CategoryRepository;
import com.urbanissue.tracker.repository.UserRepository;
import com.urbanissue.tracker.repository.WardRepository;
import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.EmailService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false) // ✅ Disable JWT & Security Filters
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────
    // Mocked Dependencies
    // ─────────────────────────────────────────────
    @MockBean
    private UserRepository userRepository;

    @MockBean
    private WardRepository wardRepository;

    @MockBean
    private CategoryRepository categoryRepository;

    @MockBean
    private EmailService emailService;

    @MockBean
    private PasswordEncoder passwordEncoder;

    // ✅ Prevent JwtAuthenticationFilter bean creation
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ─────────────────────────────────────────────
    // WARD ENDPOINT TESTS
    // ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /api/admin/wards - Admin - 200 OK")
    void getAllWards_Admin_Returns200() throws Exception {
        Ward ward = new Ward();
        ward.setId(1L);
        ward.setName("Ward 1");

        when(wardRepository.findAll()).thenReturn(List.of(ward));

        mockMvc.perform(get("/api/admin/wards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wards fetched"))
                .andExpect(jsonPath("$.data[0].name").value("Ward 1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/admin/wards - Create Ward - 201 CREATED")
    void createWard_Returns201() throws Exception {
        when(wardRepository.findByName("Ward A"))
                .thenReturn(Optional.empty());

        Ward saved = new Ward();
        saved.setId(1L);
        saved.setName("Ward A");

        when(wardRepository.save(any(Ward.class))).thenReturn(saved);

        mockMvc.perform(post("/api/admin/wards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ward A\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Ward created"))
                .andExpect(jsonPath("$.data.name").value("Ward A"));
    }

    // ─────────────────────────────────────────────
    // CATEGORY ENDPOINT TESTS
    // ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /api/admin/categories - 200 OK")
    void getAllCategories_Returns200() throws Exception {
        Category cat = new Category();
        cat.setId(1L);
        cat.setName("Road");

        when(categoryRepository.findAll()).thenReturn(List.of(cat));

        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Categories fetched"))
                .andExpect(jsonPath("$.data[0].name").value("Road"));
    }

    // ─────────────────────────────────────────────
    // PUBLIC ENDPOINT TEST
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/public/wards - Public - 200 OK")
    void getPublicWards_Returns200() throws Exception {
        when(wardRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/public/wards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wards fetched"));
    }

    // ─────────────────────────────────────────────
    // USER ENDPOINT TESTS
    // ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /api/admin/users - 200 OK")
    void getAllUsers_Admin_Returns200() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Kamalesh");
        user.setEmail("kamalesh@example.com");
        user.setRole(Role.CITIZEN);
        user.setStatus(UserStatus.ACTIVE);

        when(userRepository.findAll()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Users fetched"))
                .andExpect(jsonPath("$.data[0].email")
                        .value("kamalesh@example.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PATCH /api/admin/users/{id}/deactivate - 200 OK")
    void deactivateUser_Returns200() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setStatus(UserStatus.ACTIVE);

        when(userRepository.findById(anyLong()))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        mockMvc.perform(patch("/api/admin/users/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("User deactivated"));
    }
}