package com.ems.controller;

import com.ems.dto.Dtos.*;
import com.ems.entity.Role;
import com.ems.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Employees")
public class UserController {
    private final UserService users;

    @GetMapping("/me")
    @Operation(summary = "Current user's profile")
    public UserResponse me() { return users.me(); }

    @PutMapping("/me")
    @Operation(summary = "Self-service profile update (name, phone, password)")
    public UserResponse updateMe(@Valid @RequestBody ProfileUpdateRequest r) { return users.updateMe(r); }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "List users (admin: all, optional role filter; manager: active employees)")
    public List<UserResponse> list(@RequestParam(required = false) Role role) { return users.list(role); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse get(@PathVariable Long id) { return users.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse create(@Valid @RequestBody UserCreateRequest r) { return users.create(r); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest r) { return users.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate a user (soft delete)")
    public void deactivate(@PathVariable Long id) { users.deactivate(id); }
}
