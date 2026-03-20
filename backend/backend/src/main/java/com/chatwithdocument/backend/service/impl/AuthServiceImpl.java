package com.chatwithdocument.backend.service.impl;

import com.chatwithdocument.backend.dto.request.LoginRequest;
import com.chatwithdocument.backend.dto.request.RegisterRequest;
import com.chatwithdocument.backend.dto.response.AuthResponse;
import com.chatwithdocument.backend.entity.RefreshToken;
import com.chatwithdocument.backend.entity.Role;
import com.chatwithdocument.backend.entity.User;
import com.chatwithdocument.backend.exception.BadRequestException;
import com.chatwithdocument.backend.exception.ResourceNotFoundException;
import com.chatwithdocument.backend.exception.UnauthorizedException;
import com.chatwithdocument.backend.repository.RefreshTokenRepository;
import com.chatwithdocument.backend.repository.RoleRepository;
import com.chatwithdocument.backend.repository.UserRepository;
import com.chatwithdocument.backend.security.JwtUtil;
import com.chatwithdocument.backend.service.AuthService;
import com.chatwithdocument.backend.util.RoleConstants;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.
        UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private static final Logger log =
        LoggerFactory.getLogger(DocumentServiceImpl.class);
    private final RefreshTokenRepository refreshTokenRepository;

    private String createRefreshToken(User user) {

    refreshTokenRepository.deleteByUser(user);

    RefreshToken refreshToken = new RefreshToken();
    refreshToken.setToken(UUID.randomUUID().toString());
    refreshToken.setUser(user);
    refreshToken.setExpiryDate(
            LocalDateTime.now().plusDays(7)
    );

    refreshTokenRepository.save(refreshToken);

    return refreshToken.getToken();
    }
    

    @Override
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        Role role = roleRepository.findByName(RoleConstants.ROLE_USER)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Default role not found"));
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        userRepository.save(user);
        log.info("New user registered: {}",
        request.getEmail());

        String accessToken = jwtUtil.generateAccessToken(
        user.getEmail(),
        user.getRole().getName()
        );

        String refreshToken = createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getRole().getName()
        );
    }
    @Transactional
    @Override
    public AuthResponse login(LoginRequest request) {
        

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String accessToken = jwtUtil.generateAccessToken(
        user.getEmail(),
        user.getRole().getName()
        );

        String refreshToken = createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getRole().getName()
        );
    }
        @Override
        public AuthResponse refresh(String token) {

        RefreshToken refreshToken =
                refreshTokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new UnauthorizedException("Invalid refresh token"));

        if (refreshToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

                throw new UnauthorizedException("Refresh token expired");
        }

        User user = refreshToken.getUser();

        String newAccessToken =
                jwtUtil.generateAccessToken(
                        user.getEmail(),
                        user.getRole().getName()
                );

        return new AuthResponse(
                newAccessToken,
                token,
                user.getRole().getName()
        );
        }
        @Override
        public void logout(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));

        refreshTokenRepository.deleteByUser(user);

        log.info("User {} logged out successfully", userEmail);
        }
}