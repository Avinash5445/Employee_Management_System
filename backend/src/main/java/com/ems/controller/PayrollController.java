package com.ems.controller;

import com.ems.dto.Dtos.PayslipResponse;
import com.ems.security.CurrentUser;
import com.ems.service.PayrollService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll")
public class PayrollController {
    private final PayrollService payroll;
    private final CurrentUser current;

    @GetMapping("/me")
    public PayslipResponse mine(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return payroll.payslip(current.get().getId(), month);
    }

    @GetMapping(value = "/me/payslip.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> minePdf(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return pdf(payroll.payslip(current.get().getId(), month));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public PayslipResponse forUser(@PathVariable Long userId,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return payroll.payslip(userId, month);
    }

    @GetMapping(value = "/{userId}/payslip.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> forUserPdf(@PathVariable Long userId,
                                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return pdf(payroll.payslip(userId, month));
    }

    private ResponseEntity<byte[]> pdf(PayslipResponse p) {
        byte[] bytes = payroll.payslipPdf(p);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("payslip-" + p.month() + ".pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(bytes.length)
                .body(bytes);
    }
}
