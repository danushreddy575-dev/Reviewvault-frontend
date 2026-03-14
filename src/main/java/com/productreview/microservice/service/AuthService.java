package com.productreview.microservice.service;

import com.productreview.microservice.dto.AuthResponse;
import com.productreview.microservice.dto.LoginRequest;
import com.productreview.microservice.dto.RegisterRequest;
import com.productreview.microservice.enums.Role;
import com.productreview.microservice.model.User;
import com.productreview.microservice.repository.UserRepository;
import com.productreview.microservice.security.JwtUtils;
import com.productreview.microservice.security.UserDetailsServiceImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtils jwt;
    private final UserDetailsServiceImpl uds;

    public AuthService(UserRepository repo, PasswordEncoder encoder, AuthenticationManager authManager, JwtUtils jwt, UserDetailsServiceImpl uds) {
        this.repo = repo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
        this.uds = uds;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (repo.existsByUsername(r.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (repo.existsByEmail(r.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setUsername(r.getUsername());
        user.setEmail(r.getEmail());
        user.setPassword(encoder.encode(r.getPassword()));
        user.setFullName(r.getFullName());
        user.setRole(Role.ROLE_USER);
        user.setEnabled(true);

        user = repo.save(user);
        return buildResponse(user, uds.loadUserByUsername(user.getUsername()));
    }

    public AuthResponse login(LoginRequest r) {
        var auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(r.getUsername(), r.getPassword()));
        UserDetails ud = (UserDetails) auth.getPrincipal();
        User user = repo.findByUsername(ud.getUsername()).orElseThrow();
        return buildResponse(user, ud);
    }

    private AuthResponse buildResponse(User u, UserDetails ud) {
        AuthResponse response = new AuthResponse();
        response.setAccessToken(jwt.generateToken(ud));
        response.setTokenType("Bearer");
        response.setUserId(u.getId());
        response.setUsername(u.getUsername());
        response.setEmail(u.getEmail());
        response.setFullName(u.getFullName());
        response.setRole(u.getRole().name());
        return response;
    }
}
