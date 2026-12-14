package com.ems.service;

import com.ems.dto.Dtos.*;
import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.exception.ApiException;
import com.ems.mapper.Mappers;
import com.ems.repository.UserRepository;
import com.ems.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtTokenProvider tokens;

    @Value("${app.registration-enabled}")
    private boolean registrationEnabled;

    /** Public self-registration always creates an EMPLOYEE; elevated roles are granted by an admin. */
    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (!registrationEnabled) throw ApiException.forbidden("Self-registration is disabled");
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("Email is already registered");
        User u = users.save(User.builder().fullName(r.fullName().trim()).email(email)
                .password(encoder.encode(r.password())).role(Role.EMPLOYEE).active(true).build());
        return respond(u);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim(), r.password()));
        User u = users.findByEmailIgnoreCase(r.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        return respond(u);
    }

    private AuthResponse respond(User u) {
        return new AuthResponse(tokens.generateToken(u), "Bearer", tokens.getExpiresInSeconds(), Mappers.user(u));
    }
}
