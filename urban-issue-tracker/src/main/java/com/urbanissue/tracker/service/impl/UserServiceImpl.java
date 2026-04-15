package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.dto.request.CreateUserRequest;

import com.urbanissue.tracker.dto.response.UserResponse;

import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.entity.Ward;

import com.urbanissue.tracker.enums.Role;

import com.urbanissue.tracker.enums.UserStatus;

import com.urbanissue.tracker.exception.BadRequestException;

import com.urbanissue.tracker.exception.ResourceNotFoundException;

import com.urbanissue.tracker.repository.UserRepository;

import com.urbanissue.tracker.repository.WardRepository;

import com.urbanissue.tracker.service.EmailService;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
 
import java.util.List;

import java.util.UUID;

import java.util.stream.Collectors;
 
@Service

public class UserServiceImpl {
 
    private final UserRepository userRepository;

    private final WardRepository wardRepository;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;
 
    public UserServiceImpl(UserRepository userRepository,

                            WardRepository wardRepository,

                            PasswordEncoder passwordEncoder,

                            EmailService emailService) {

        this.userRepository  = userRepository;

        this.wardRepository  = wardRepository;

        this.passwordEncoder = passwordEncoder;

        this.emailService    = emailService;

    }
 
    // ── Create any role user (Admin creates Muni/Eng)

    public UserResponse createUser(CreateUserRequest req, Role role) {

        if (userRepository.existsByEmail(req.getEmail()))

            throw new BadRequestException("Email already registered: " + req.getEmail());
 
        Ward ward = null;

        if (req.getWardId() != null) {

            ward = wardRepository.findById(req.getWardId())

                .orElseThrow(() -> new ResourceNotFoundException("Ward not found"));

        }
 
        String tempPassword = "Urban@" + UUID.randomUUID().toString().substring(0, 6);
 
        User user = User.builder()

            .name(req.getName())

            .email(req.getEmail())

            .password(passwordEncoder.encode(tempPassword))

            .role(role)

            .status(UserStatus.ACTIVE)

            .ward(ward)

            .emailVerified(true)

            .mustChangePassword(true)

            .build();

        userRepository.save(user);
 
        emailService.sendCredentials(req.getEmail(), req.getName(), tempPassword);

        return toResponse(user);

    }
 
    // ── Municipality creates Engineer (inherits ward) ─────────────

    public UserResponse createEngineerByMunicipality(CreateUserRequest req,

                                                       Long municipalityUserId) {

        if (userRepository.existsByEmail(req.getEmail()))

            throw new BadRequestException("Email already registered: " + req.getEmail());
 
        User municipality = userRepository.findById(municipalityUserId)

            .orElseThrow(() -> new ResourceNotFoundException("Municipality user not found"));
 
        String tempPassword = "Urban@" + UUID.randomUUID().toString().substring(0, 6);
 
        User engineer = User.builder()

            .name(req.getName())

            .email(req.getEmail())

            .password(passwordEncoder.encode(tempPassword))

            .role(Role.ENGINEER)

            .status(UserStatus.ACTIVE)

            .ward(municipality.getWard())   // ← auto-inherit ward

            .emailVerified(true)

            .mustChangePassword(true)

            .build();

        userRepository.save(engineer);
 
        emailService.sendCredentials(req.getEmail(), req.getName(), tempPassword);

        return toResponse(engineer);

    }
 
    // ── FIX #7: Get engineers by municipality userId ──────────────

    public List<UserResponse> getEngineersByMunicipality(Long municipalityUserId) {

        User municipality = userRepository.findById(municipalityUserId)

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
 
        List<User> engineers = (municipality.getWard() != null)

            ? userRepository.findByRoleAndWardId(Role.ENGINEER,

                municipality.getWard().getId())

            : userRepository.findByRole(Role.ENGINEER);
 
        return engineers.stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    // ── Kept for direct ward-id queries ──────────────────────────

    public List<UserResponse> getEngineersByWard(Long wardId) {

        return userRepository.findByRoleAndWardId(Role.ENGINEER, wardId)

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()

            .stream().map(this::toResponse).collect(Collectors.toList());

    }
 
    public UserResponse toggleUserStatus(Long userId) {

        User user = userRepository.findById(userId)

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setStatus(user.getStatus() == UserStatus.ACTIVE

            ? UserStatus.INACTIVE : UserStatus.ACTIVE);

        userRepository.save(user);

        return toResponse(user);

    }
 
    private UserResponse toResponse(User u) {

        UserResponse r = new UserResponse();

        r.setId(u.getId());

        r.setName(u.getName());

        r.setEmail(u.getEmail());

        r.setRole(u.getRole().name());

        r.setStatus(u.getStatus().name());

        r.setPhone(u.getPhone());

        r.setAddress(u.getAddress());

        if (u.getWard() != null) r.setWardName(u.getWard().getName());

        return r;

    }

}
 