package com.ems.service;

import com.ems.config.AppClock;
import com.ems.dto.Dtos.*;
import com.ems.entity.*;
import com.ems.exception.ApiException;
import com.ems.mapper.Mappers;
import com.ems.repository.LeaveRepository;
import com.ems.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveService {
    private final LeaveRepository repo;
    private final CurrentUser current;
    private final AppClock clock;

    public LeaveResponse apply(LeaveApplyRequest r) {
        User me = current.get();
        if (r.endDate().isBefore(r.startDate())) throw ApiException.badRequest("End date must not be before start date");
        if (r.startDate().isBefore(clock.today())) throw ApiException.badRequest("Leave cannot start in the past");
        if (repo.existsOverlap(me.getId(), List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED), r.startDate(), r.endDate())) {
            throw ApiException.conflict("You already have a pending or approved leave overlapping these dates");
        }
        LeaveRequest l = LeaveRequest.builder().employee(me).type(r.type()).startDate(r.startDate())
                .endDate(r.endDate()).reason(r.reason().trim()).status(LeaveStatus.PENDING).build();
        return Mappers.leave(repo.save(l));
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> mine() {
        return repo.findByEmployeeIdOrderByCreatedAtDesc(current.get().getId()).stream().map(Mappers::leave).toList();
    }

    /** Admin: all pending requests. Manager: pending requests of direct reports. */
    @Transactional(readOnly = true)
    public List<LeaveResponse> pending() {
        User me = current.get();
        List<LeaveRequest> list = me.getRole() == Role.ADMIN
                ? repo.findAllByStatus(LeaveStatus.PENDING)
                : repo.findByStatusAndManager(LeaveStatus.PENDING, me.getId());
        return list.stream().map(Mappers::leave).toList();
    }

    public LeaveResponse review(Long id, LeaveReviewRequest r) {
        User me = current.get();
        LeaveRequest l = repo.findById(id).orElseThrow(() -> ApiException.notFound("Leave request not found"));
        if (l.getStatus() != LeaveStatus.PENDING) throw ApiException.conflict("This request has already been reviewed");
        User emp = l.getEmployee();
        if (emp.getId().equals(me.getId())) throw ApiException.forbidden("You cannot review your own leave request");
        boolean directManager = emp.getManager() != null && emp.getManager().getId().equals(me.getId());
        if (me.getRole() != Role.ADMIN && !directManager) {
            throw ApiException.forbidden("Only the employee's manager or an admin can review this request");
        }
        l.setStatus(r.approved() ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        l.setReviewedBy(me);
        l.setReviewComment(r.comment() == null || r.comment().isBlank() ? null : r.comment().trim());
        return Mappers.leave(repo.save(l));
    }
}
