package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.dto.request.ChangePasswordRequest;

import com.urbanissue.tracker.dto.request.LoginRequest;

import com.urbanissue.tracker.dto.request.RegisterRequest;

import com.urbanissue.tracker.dto.response.AuthResponse;

import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.entity.Ward;

import com.urbanissue.tracker.enums.Role;

import com.urbanissue.tracker.enums.UserStatus;

import com.urbanissue.tracker.exception.BadRequestException;

import com.urbanissue.tracker.exception.ResourceNotFoundException;

import com.urbanissue.tracker.repository.UserRepository;

import com.urbanissue.tracker.repository.WardRepository;          // ✅ ADD

import com.urbanissue.tracker.security.JwtTokenProvider;

import com.urbanissue.tracker.security.UserDetailsImpl;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
 
@Service

public class AuthServiceImpl {
 
    private final UserRepository        userRepository;

    private final PasswordEncoder       passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider      jwtTokenProvider;

    private final WardRepository        wardRepository;            // ✅ ADD
 
    public AuthServiceImpl(UserRepository userRepository,

                            PasswordEncoder passwordEncoder,

                            AuthenticationManager authenticationManager,

                            JwtTokenProvider jwtTokenProvider,

                            WardRepository wardRepository) {       // ✅ ADD

        this.userRepository        = userRepository;

        this.passwordEncoder       = passwordEncoder;

        this.authenticationManager = authenticationManager;

        this.jwtTokenProvider      = jwtTokenProvider;

        this.wardRepository        = wardRepository;               // ✅ ADD

    }
 
    public AuthResponse register(RegisterRequest req) {

        if (userRepository.existsByEmail(req.getEmail())) {

            throw new BadRequestException("Email already in use: " + req.getEmail());

        }
 
        // ✅ Resolve ward if wardId provided

        Ward ward = null;

        if (req.getWardId() != null) {

            ward = wardRepository.findById(req.getWardId())

                .orElseThrow(() -> new ResourceNotFoundException("Ward not found"));

        }
 
        User user = User.builder()

            .name(req.getName())

            .email(req.getEmail())

            .password(passwordEncoder.encode(req.getPassword()))

            .phone(req.getPhone())

            .address(req.getAddress())

            .role(Role.CITIZEN)

            .status(UserStatus.ACTIVE)

            .ward(ward)                  // ✅ ADD — assign ward to citizen

            .emailVerified(false)

            .mustChangePassword(false)

            .build();

        userRepository.save(user);
 
        Authentication auth = authenticationManager.authenticate(

            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())

        );

        String token = jwtTokenProvider.generateToken(auth);

        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        return new AuthResponse(token, details.getId(), user.getName(),

            user.getEmail(), user.getRole().name(), false);

    }
 
    public AuthResponse login(LoginRequest req) {

        Authentication auth = authenticationManager.authenticate(

            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())

        );

        String token = jwtTokenProvider.generateToken(auth);

        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        User user = userRepository.findByEmail(req.getEmail())

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new AuthResponse(token, details.getId(), user.getName(),

            user.getEmail(), user.getRole().name(), details.isMustChangePassword());

    }
 
    public void changePassword(Long userId, ChangePasswordRequest req) {

        User user = userRepository.findById(userId)

            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {

            throw new BadRequestException("Current password is incorrect");

        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));

        user.setMustChangePassword(false);

        userRepository.save(user);

    }

}
 