package com.productreview.microservice.service;

import com.productreview.microservice.dto.UserResponse;
import com.productreview.microservice.enums.Role;
import com.productreview.microservice.model.User;
import com.productreview.microservice.repository.ReviewRepository;
import com.productreview.microservice.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final ReviewRepository reviewRepo;

    public UserService(UserRepository userRepo, ReviewRepository reviewRepo) {
        this.userRepo = userRepo;
        this.reviewRepo = reviewRepo;
    }

    public List<UserResponse> getAll() {
        return userRepo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public UserResponse getById(Long id) {
        return toDto(find(id));
    }

    public UserResponse getMe(String username) {
        return toDto(userRepo.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("User not found")));
    }

    @Transactional
    public UserResponse toggleEnabled(Long id) {
        User u = find(id);
        u.setEnabled(!u.isEnabled());
        return toDto(userRepo.save(u));
    }

    @Transactional
    public UserResponse changeRole(Long id, String role) {
        User u = find(id);
        try {
            u.setRole(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }
        return toDto(userRepo.save(u));
    }

    private User find(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    private UserResponse toDto(User u) {
        UserResponse response = new UserResponse();
        response.setId(u.getId());
        response.setUsername(u.getUsername());
        response.setEmail(u.getEmail());
        response.setFullName(u.getFullName());
        response.setRole(u.getRole().name());
        response.setEnabled(u.isEnabled());
        response.setCreatedAt(u.getCreatedAt());
        response.setReviewCount(reviewRepo.findByUserId(u.getId()).size());
        return response;
    }
}
