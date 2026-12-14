package com.ems.service;

import com.ems.config.AppClock;
import com.ems.dto.Dtos.AttendanceResponse;
import com.ems.entity.Attendance;
import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.exception.ApiException;
import com.ems.mapper.Mappers;
import com.ems.repository.AttendanceRepository;
import com.ems.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** One clock-in and one clock-out per user per business day. */
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {
    private final AttendanceRepository repo;
    private final CurrentUser current;
    private final AppClock clock;

    public AttendanceResponse clockIn() {
        User me = current.get();
        LocalDate today = clock.today();
        if (repo.findByUserIdAndWorkDate(me.getId(), today).isPresent()) {
            throw ApiException.conflict("You have already clocked in today");
        }
        return Mappers.attendance(repo.save(Attendance.builder()
                .user(me).workDate(today).clockIn(Instant.now()).build()));
    }

    public AttendanceResponse clockOut() {
        User me = current.get();
        Attendance a = repo.findByUserIdAndWorkDate(me.getId(), clock.today())
                .orElseThrow(() -> ApiException.conflict("You have not clocked in today"));
        if (a.getClockOut() != null) throw ApiException.conflict("You have already clocked out today");
        a.setClockOut(Instant.now());
        return Mappers.attendance(repo.save(a));
    }

    @Transactional(readOnly = true)
    public AttendanceResponse today() {
        return repo.findByUserIdAndWorkDate(current.get().getId(), clock.today()).map(Mappers::attendance).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> mine(LocalDate from, LocalDate to) {
        LocalDate today = clock.today();
        LocalDate end = to == null ? today : to;
        LocalDate start = from == null ? end.withDayOfMonth(1) : from;
        if (start.isAfter(end)) throw ApiException.badRequest("'from' must not be after 'to'");
        return repo.findByUserIdAndWorkDateBetweenOrderByWorkDateDesc(current.get().getId(), start, end)
                .stream().map(Mappers::attendance).toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> team(LocalDate date) {
        User me = current.get();
        LocalDate d = date == null ? clock.today() : date;
        List<Attendance> rows = me.getRole() == Role.ADMIN ? repo.findAllByDate(d) : repo.findByDateAndManager(d, me.getId());
        return rows.stream().map(Mappers::attendance).toList();
    }
}
