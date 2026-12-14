package com.ems.mapper;

import com.ems.dto.Dtos.*;
import com.ems.entity.*;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

/** Entity -> DTO conversions. Call inside a transaction (lazy associations are touched). */
public final class Mappers {
    private Mappers() {}

    public static UserResponse user(User u) {
        User m = u.getManager();
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.getDepartment(),
                u.getDesignation(), u.getPhone(), u.getSalary(), u.isActive(),
                m == null ? null : m.getId(), m == null ? null : m.getFullName(), u.getJoinedOn());
    }

    public static AttendanceResponse attendance(Attendance a) {
        Double hours = a.getClockOut() == null ? null
                : Math.round(Duration.between(a.getClockIn(), a.getClockOut()).toMinutes() / 6.0) / 10.0;
        return new AttendanceResponse(a.getId(), a.getUser().getId(), a.getUser().getFullName(),
                a.getWorkDate(), a.getClockIn(), a.getClockOut(), hours);
    }

    public static LeaveResponse leave(LeaveRequest l) {
        User r = l.getReviewedBy();
        long days = ChronoUnit.DAYS.between(l.getStartDate(), l.getEndDate()) + 1;
        return new LeaveResponse(l.getId(), l.getEmployee().getId(), l.getEmployee().getFullName(), l.getType(),
                l.getStartDate(), l.getEndDate(), days, l.getReason(), l.getStatus(),
                r == null ? null : r.getFullName(), l.getReviewComment(), l.getCreatedAt());
    }

    public static CommentResponse comment(TaskComment c) {
        return new CommentResponse(c.getId(), c.getTask().getId(), c.getAuthor().getId(), c.getAuthor().getFullName(),
                c.getAuthor().getRole(), c.getMessage(), c.getParent() == null ? null : c.getParent().getId(), c.getCreatedAt());
    }
}
