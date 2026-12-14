package com.ems.config;

import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seeds the first admin (and optional demo users) on an empty database. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${app.seed.admin-email}") private String adminEmail;
    @Value("${app.seed.admin-password}") private String adminPassword;
    @Value("${app.seed.demo-data}") private boolean demo;

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        User admin = users.save(build("System Admin", adminEmail, adminPassword, Role.ADMIN, "Administration", "Administrator", "150000", null));
        log.warn("Seeded admin account '{}'. Change its password immediately in production.", adminEmail);
        if (demo) {
            User mgr = users.save(build("Maya Manager", "manager@ems.local", "Manager@123", Role.MANAGER, "Engineering", "Engineering Manager", "120000", admin));
            users.save(build("Eli Employee", "employee@ems.local", "Employee@123", Role.EMPLOYEE, "Engineering", "Software Engineer", "75000", mgr));
            users.save(build("Esha Employee", "esha@ems.local", "Employee@123", Role.EMPLOYEE, "Engineering", "QA Engineer", "62000", mgr));
            log.warn("Seeded demo users manager@ems.local / employee@ems.local. Disable with SEED_DEMO_DATA=false.");
        }
    }

    private User build(String name, String email, String pw, Role role, String dept, String title, String salary, User manager) {
        return User.builder().fullName(name).email(email).password(encoder.encode(pw)).role(role)
                .department(dept).designation(title).salary(new BigDecimal(salary)).manager(manager).active(true).build();
    }
}
