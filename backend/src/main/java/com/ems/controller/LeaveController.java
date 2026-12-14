package com.ems.controller;

import com.ems.dto.Dtos.*;
import com.ems.service.LeaveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@Tag(name = "Leave")
public class LeaveController {
    private final LeaveService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse apply(@Valid @RequestBody LeaveApplyRequest r) { return service.apply(r); }

    @GetMapping("/me")
    public List<LeaveResponse> mine() { return service.mine(); }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<LeaveResponse> pending() { return service.pending(); }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public LeaveResponse review(@PathVariable Long id, @Valid @RequestBody LeaveReviewRequest r) {
        return service.review(id, r);
    }
}
