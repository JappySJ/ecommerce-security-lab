package com.example.demoproject1loginpage.dto;

import com.example.demoproject1loginpage.domain.Role;

public class UserResponse {
    private final Long id;
    private final String username;
    private final Role role;

    public UserResponse(Long id, String username, Role role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }
}
