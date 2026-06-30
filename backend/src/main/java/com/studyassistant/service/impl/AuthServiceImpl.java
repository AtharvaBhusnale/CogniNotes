package com.studyassistant.service.impl;

import com.studyassistant.dto.AuthDtos.AuthResponse;
import com.studyassistant.dto.AuthDtos.LoginRequest;
import com.studyassistant.dto.AuthDtos.RegisterRequest;
import com.studyassistant.entity.Analytics;
import com.studyassistant.entity.Role;
import com.studyassistant.entity.RoleName;
import com.studyassistant.entity.User;
import com.studyassistant.exception.BadRequestException;
import com.studyassistant.repository.AnalyticsRepository;
import com.studyassistant.repository.RoleRepository;
import com.studyassistant.repository.UserRepository;
import com.studyassistant.security.JwtService;
import com.studyassistant.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AnalyticsRepository analyticsRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered");
        }
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new BadRequestException("Default role missing"));
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.getRoles().add(userRole);
        User saved = userRepository.save(user);

        Analytics analytics = new Analytics();
        analytics.setOwner(saved);
        analyticsRepository.save(analytics);

        return toAuthResponse(saved);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        Set<String> roles = user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet());
        return new AuthResponse(jwtService.generate(user), user.getId(), user.getFullName(), user.getEmail(), roles);
    }
}
