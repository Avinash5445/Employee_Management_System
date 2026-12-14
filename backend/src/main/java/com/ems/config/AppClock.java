package com.ems.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/** Business-time "today", so attendance/due dates follow the company's time zone rather than the server's. */
@Component
public class AppClock {
    private final ZoneId zone;

    public AppClock(@Value("${app.timezone}") String tz) { this.zone = ZoneId.of(tz); }

    public LocalDate today() { return LocalDate.now(zone); }
}
