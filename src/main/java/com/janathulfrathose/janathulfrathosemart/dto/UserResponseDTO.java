package com.janathulfrathose.janathulfrathosemart.dto;

import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;

import java.time.LocalDateTime;

/** User data sent to the client. Never carries the password hash. */
public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private LocalDateTime createdAt;

    public static UserResponseDTO from(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.id = user.getId();
        dto.name = user.getName();
        dto.email = user.getEmail();
        dto.role = user.getRole();
        dto.createdAt = user.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}