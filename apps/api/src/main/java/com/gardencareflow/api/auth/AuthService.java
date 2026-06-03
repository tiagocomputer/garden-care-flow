package com.gardencareflow.api.auth;

import com.gardencareflow.api.auth.dto.AuthResponse;
import com.gardencareflow.api.auth.dto.LoginRequest;
import com.gardencareflow.api.auth.dto.RefreshRequest;
import com.gardencareflow.api.auth.dto.RegisterRequest;
import com.gardencareflow.api.auth.dto.UserResponse;
import com.gardencareflow.api.common.ConflictException;
import com.gardencareflow.api.common.NotFoundException;
import com.gardencareflow.api.security.JwtService;
import com.gardencareflow.api.user.User;
import com.gardencareflow.api.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("E-mail já cadastrado");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        if (StringUtils.hasText(request.timezone())) {
            user.setTimezone(request.timezone());
        }
        if (StringUtils.hasText(request.locale())) {
            user.setLocale(request.locale());
        }
        userRepository.save(user);
        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest request) {
        final Claims claims;
        try {
            claims = jwtService.parse(request.refreshToken());
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Refresh token inválido");
        }
        if (!jwtService.isRefreshToken(claims)) {
            throw new BadCredentialsException("Token informado não é um refresh token");
        }
        UUID userId = UUID.fromString(claims.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String access = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        return AuthResponse.of(access, refresh, jwtService.accessTokenTtlSeconds(), UserResponse.from(user));
    }
}
