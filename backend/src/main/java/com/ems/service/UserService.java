package com.ems.service;

import com.ems.dto.Dtos.*;
import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.exception.ApiException;
import com.ems.mapper.Mappers;
import com.ems.repository.UserRepository;
import com.ems.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser current;

    @Transactional(readOnly = true)
    public UserResponse me() { return Mappers.user(current.get()); }

    public UserResponse updateMe(ProfileUpdateRequest r) {
        User u = current.get();
        u.setFullName(r.fullName().trim());
        u.setPhone(blankToNull(r.phone()));
        if (r.newPassword() != null && !r.newPassword().isBlank()) u.setPassword(encoder.encode(r.newPassword()));
        return Mappers.user(users.save(u));
    }

    /** Admins see everyone (optionally filtered by role); managers only see active employees (for task assignment). */
    @Transactional(readOnly = true)
    public List<UserResponse> list(Role role) {
        User me = current.get();
        List<User> list;
        if (me.getRole() == Role.ADMIN) {
            list = role == null ? users.findAll(Sort.by("fullName")) : users.findByRoleOrderByFullName(role);
        } else {
            list = users.findByRoleAndActiveTrueOrderByFullName(Role.EMPLOYEE);
        }
        return list.stream().map(Mappers::user).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) { return Mappers.user(find(id)); }

    public UserResponse create(UserCreateRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("Email is already registered");
        User u = User.builder().fullName(r.fullName().trim()).email(email).password(encoder.encode(r.password()))
                .role(r.role()).department(blankToNull(r.department())).designation(blankToNull(r.designation()))
                .phone(blankToNull(r.phone())).salary(r.salary()).manager(resolveManager(r.managerId(), null))
                .active(true).build();
        return Mappers.user(users.save(u));
    }

    public UserResponse update(Long id, UserUpdateRequest r) {
        User me = current.get();
        User u = find(id);
        boolean active = r.active() == null ? u.isActive() : r.active();
        if (u.getId().equals(me.getId()) && (r.role() != Role.ADMIN || !active)) {
            throw ApiException.badRequest("You cannot demote or deactivate your own account");
        }
        u.setFullName(r.fullName().trim());
        u.setRole(r.role());
        u.setDepartment(blankToNull(r.department()));
        u.setDesignation(blankToNull(r.designation()));
        u.setPhone(blankToNull(r.phone()));
        u.setSalary(r.salary());
        u.setActive(active);
        u.setManager(resolveManager(r.managerId(), u.getId()));
        return Mappers.user(users.save(u));
    }

    /** "Delete" is a soft delete: history (tasks, leave, attendance) must remain intact. */
    public void deactivate(Long id) {
        User me = current.get();
        User u = find(id);
        if (u.getId().equals(me.getId())) throw ApiException.badRequest("You cannot deactivate your own account");
        u.setActive(false);
        users.save(u);
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User " + id + " not found"));
    }

    private User resolveManager(Long managerId, Long selfId) {
        if (managerId == null) return null;
        if (managerId.equals(selfId)) throw ApiException.badRequest("A user cannot be their own manager");
        User m = find(managerId);
        if (m.getRole() == Role.EMPLOYEE) throw ApiException.badRequest("Manager must have the MANAGER or ADMIN role");
        return m;
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
