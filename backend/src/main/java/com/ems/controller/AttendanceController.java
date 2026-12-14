package com.ems.controller;

import com.ems.dto.Dtos.AttendanceResponse;
import com.ems.service.AttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance")
public class AttendanceController {
    private final AttendanceService service;

    @PostMapping("/clock-in")
    public AttendanceResponse clockIn() { return service.clockIn(); }

    @PostMapping("/clock-out")
    public AttendanceResponse clockOut() { return service.clockOut(); }

    @GetMapping("/today")
    public ResponseEntity<AttendanceResponse> today() {
        AttendanceResponse r = service.today();
        return r == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(r);
    }

    @GetMapping("/me")
    public List<AttendanceResponse> mine(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.mine(from, to);
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<AttendanceResponse> team(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.team(date);
    }
}
