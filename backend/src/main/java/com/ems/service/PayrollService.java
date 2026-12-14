package com.ems.service;

import com.ems.config.AppClock;
import com.ems.dto.Dtos.PayslipResponse;
import com.ems.entity.LeaveRequest;
import com.ems.entity.LeaveStatus;
import com.ems.entity.LeaveType;
import com.ems.entity.User;
import com.ems.exception.ApiException;
import com.ems.repository.LeaveRepository;
import com.ems.repository.UserRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Mock payroll: basic + 40% HRA + 10% allowances = gross.
 * Deductions: 12% PF on basic, flat income-tax slab on gross (0% up to 25k, 5% up to 50k, else 10%),
 * and a pro-rata deduction (basic/30 per day) for approved UNPAID leave in the month.
 */
@Service
@RequiredArgsConstructor
public class PayrollService {
    private static final BigDecimal HRA = new BigDecimal("0.40");
    private static final BigDecimal ALLOW = new BigDecimal("0.10");
    private static final BigDecimal PF = new BigDecimal("0.12");

    private final UserRepository users;
    private final LeaveRepository leaves;
    private final AppClock clock;

    @Transactional(readOnly = true)
    public PayslipResponse payslip(Long userId, YearMonth month) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        return calculate(u, month == null ? YearMonth.from(clock.today()) : month);
    }

    PayslipResponse calculate(User u, YearMonth ym) {
        BigDecimal basic = money(u.getSalary() == null ? BigDecimal.ZERO : u.getSalary());
        BigDecimal hra = money(basic.multiply(HRA));
        BigDecimal allowances = money(basic.multiply(ALLOW));
        BigDecimal gross = basic.add(hra).add(allowances);
        BigDecimal pf = money(basic.multiply(PF));
        BigDecimal taxRate = gross.compareTo(new BigDecimal("25000")) <= 0 ? BigDecimal.ZERO
                : gross.compareTo(new BigDecimal("50000")) <= 0 ? new BigDecimal("0.05") : new BigDecimal("0.10");
        BigDecimal tax = money(gross.multiply(taxRate));

        long unpaidDays = unpaidDays(u.getId(), ym);
        BigDecimal unpaid = money(basic.divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(unpaidDays)));
        BigDecimal deductions = pf.add(tax).add(unpaid);
        BigDecimal net = gross.subtract(deductions).max(BigDecimal.ZERO);

        return new PayslipResponse(u.getId(), u.getFullName(), u.getDesignation(), ym.toString(), basic, hra,
                allowances, gross, pf, tax, unpaidDays, unpaid, deductions, net);
    }

    private long unpaidDays(Long userId, YearMonth ym) {
        LocalDate first = ym.atDay(1), last = ym.atEndOfMonth();
        long total = 0;
        for (LeaveRequest l : leaves.findOverlapping(userId, LeaveType.UNPAID, LeaveStatus.APPROVED, first, last)) {
            LocalDate s = l.getStartDate().isBefore(first) ? first : l.getStartDate();
            LocalDate e = l.getEndDate().isAfter(last) ? last : l.getEndDate();
            total += ChronoUnit.DAYS.between(s, e) + 1;
        }
        return total;
    }

    /** Renders the payslip as a (mock) PDF document. */
    public byte[] payslipPdf(PayslipResponse p) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 48, 48, 56, 48);
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font small = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9);

            doc.add(new Paragraph("Payslip - " + p.month(), title));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Employee: " + p.employeeName(), normal));
            doc.add(new Paragraph("Designation: " + (p.designation() == null ? "-" : p.designation()), normal));
            doc.add(new Paragraph(" "));

            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            row(t, "Earnings", "Amount", bold, bold);
            row(t, "Basic", p.basic().toPlainString(), normal, normal);
            row(t, "House rent allowance (40%)", p.hra().toPlainString(), normal, normal);
            row(t, "Other allowances (10%)", p.allowances().toPlainString(), normal, normal);
            row(t, "Gross", p.gross().toPlainString(), bold, bold);
            row(t, "Deductions", "Amount", bold, bold);
            row(t, "Provident fund (12% of basic)", p.providentFund().toPlainString(), normal, normal);
            row(t, "Income tax", p.incomeTax().toPlainString(), normal, normal);
            row(t, "Unpaid leave (" + p.unpaidLeaveDays() + " days)", p.unpaidLeaveDeduction().toPlainString(), normal, normal);
            row(t, "Total deductions", p.totalDeductions().toPlainString(), bold, bold);
            row(t, "NET PAY", p.net().toPlainString(), bold, bold);
            doc.add(t);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Computer-generated sample payslip. Figures are illustrative, not a statutory calculation.", small));
            doc.close();
            return out.toByteArray();
        } catch (IOException | DocumentException e) {
            throw new IllegalStateException("Could not generate payslip PDF", e);
        }
    }

    private static void row(PdfPTable t, String l, String r, Font lf, Font rf) {
        PdfPCell a = new PdfPCell(new Phrase(l, lf));
        PdfPCell b = new PdfPCell(new Phrase(r, rf));
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        a.setPadding(6);
        b.setPadding(6);
        t.addCell(a);
        t.addCell(b);
    }

    private static BigDecimal money(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP); }
}
