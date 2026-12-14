package com.ems.dto;

import com.ems.entity.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** All request/response payloads, grouped to keep the project compact. */
public final class Dtos {
    private Dtos() {}

    // ---- auth & users ----
    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record UserResponse(Long id, String fullName, String email, Role role, String department,
                               String designation, String phone, BigDecimal salary, boolean active,
                               Long managerId, String managerName, LocalDate joinedOn) {}

    public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {}

    public record UserCreateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull Role role,
            @Size(max = 255) String department,
            @Size(max = 255) String designation,
            @Size(max = 30) String phone,
            @PositiveOrZero BigDecimal salary,
            Long managerId) {}

    public record UserUpdateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotNull Role role,
            @Size(max = 255) String department,
            @Size(max = 255) String designation,
            @Size(max = 30) String phone,
            @PositiveOrZero BigDecimal salary,
            Long managerId,
            Boolean active) {}

    public record ProfileUpdateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 30) String phone,
            @Size(min = 8, max = 72) String newPassword) {}

    // ---- attendance ----
    public record AttendanceResponse(Long id, Long userId, String userName, LocalDate workDate,
                                     Instant clockIn, Instant clockOut, Double hoursWorked) {}

    // ---- leave ----
    public record LeaveApplyRequest(
            @NotNull LeaveType type,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotBlank @Size(max = 500) String reason) {}

    public record LeaveReviewRequest(@NotNull Boolean approved, @Size(max = 500) String comment) {}

    public record LeaveResponse(Long id, Long employeeId, String employeeName, LeaveType type,
                                LocalDate startDate, LocalDate endDate, long days, String reason,
                                LeaveStatus status, String reviewedByName, String reviewComment, Instant createdAt) {}

    // ---- tasks ----
    public record TaskRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 5000) String description,
            @NotNull TaskPriority priority,
            @NotNull LocalDate dueDate,
            @NotNull Long assignedToId) {}

    public record AssignRequest(@NotNull Long assignedToId) {}

    public record StatusRequest(@NotNull TaskStatus status) {}

    public record TaskResponse(Long id, String title, String description, TaskStatus status, TaskPriority priority,
                               LocalDate dueDate, boolean overdue, Long createdById, String createdByName,
                               Long assignedToId, String assignedToName, long commentCount,
                               Instant createdAt, Instant updatedAt) {}

    public record CommentRequest(@NotBlank @Size(max = 2000) String message, Long parentId) {}

    public record CommentResponse(Long id, Long taskId, Long authorId, String authorName, Role authorRole,
                                  String message, Long parentId, Instant createdAt) {}

    // ---- payroll ----
    public record PayslipResponse(Long employeeId, String employeeName, String designation, String month,
                                  BigDecimal basic, BigDecimal hra, BigDecimal allowances, BigDecimal gross,
                                  BigDecimal providentFund, BigDecimal incomeTax, long unpaidLeaveDays,
                                  BigDecimal unpaidLeaveDeduction, BigDecimal totalDeductions, BigDecimal net) {}
}
