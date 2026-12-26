package com.example.lms.service;

import com.example.lms.dto.UserDtos.ProfileRequest;
import com.example.lms.dto.UserDtos.UserRequest;
import com.example.lms.dto.UserDtos.UserResponse;
import com.example.lms.entity.Profile;
import com.example.lms.entity.User;
import com.example.lms.exception.ConflictException;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final Lookup lookup;

    @Transactional
    public UserResponse create(UserRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already in use: " + email);
        }
        User user = new User();
        apply(user, request);
        userRepository.save(user);
        log.info("User created: id={}, role={}", user.getId(), user.getRole());
        return toResponse(user);
    }

    public UserResponse get(Long id) {
        return toResponse(lookup.user(id));
    }

    public List<UserResponse> list() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = lookup.user(id);
        String email = normalize(request.email());
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already in use: " + email);
        }
        apply(user, request);
        log.info("User updated: id={}", id);
        return toResponse(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = lookup.user(id);
        if (courseRepository.existsByTeacherId(id)) {
            throw new ConflictException("User " + id + " teaches courses; reassign them first");
        }
        userRepository.delete(user);
        log.info("User deleted: id={}", id);
    }

    @Transactional
    public UserResponse updateProfile(Long id, ProfileRequest request) {
        User user = lookup.user(id);
        Profile profile = user.getProfile();
        if (profile == null) {
            profile = new Profile();
            profile.setUser(user);
            user.setProfile(profile);
        }
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());
        userRepository.flush();
        return toResponse(user);
    }

    private void apply(User user, UserRequest request) {
        user.setName(request.name().trim());
        user.setEmail(normalize(request.email()));
        user.setRole(request.role());
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }

    private UserResponse toResponse(User u) {
        Profile p = u.getProfile();
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                p == null ? null : p.getBio(), p == null ? null : p.getAvatarUrl());
    }
}
