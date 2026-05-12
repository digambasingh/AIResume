package com.digambarsoftwaresolutions.auth.config;

import com.digambarsoftwaresolutions.auth.entity.Provider;
import com.digambarsoftwaresolutions.auth.entity.Role;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;
import com.digambarsoftwaresolutions.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        // Automatically fix the job_matches table by dropping the redundant 'bookmarked' column
        try {
            log.info("Checking for redundant 'bookmarked' column in job_matches...");
            jdbcTemplate.execute("ALTER TABLE job_matches DROP COLUMN bookmarked");
            log.info("✅ Successfully dropped redundant 'bookmarked' column.");
        } catch (Exception e) {
            log.debug("Redundant column 'bookmarked' already removed or table doesn't exist.");
        }

        if (!userRepository.existsByEmail("admin@resumeai.com")) {
            UserEntity admin = UserEntity.builder()
                    .fullName("Admin User").email("admin@resumeai.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN).provider(Provider.LOCAL)
                    .subscription(SubscriptionPlan.PREMIUM).isActive(true).build();
            userRepository.save(admin);
            log.info("✅ Admin user created: admin@resumeai.com / admin123");
        }
    }
}
