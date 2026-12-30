package com.belongi.api.seed.admin;

import com.belongi.api.seed.core.DataSeeder;
import com.belongi.api.seed.core.SeedOrder;
import com.belongi.api.seed.core.SeedProperties;
import com.belongi.api.modules.user.entity.AccountStatus;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.entity.UserRole;
import com.belongi.api.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminDataSeeder implements DataSeeder {

    private static final int DEV_MIN_PASSWORD_LENGTH = 8;
    private static final int PROD_MIN_PASSWORD_LENGTH = 12;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final SeedProperties seedProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Override
    public String getName() {
        return "admin-seeder";
    }

    @Override
    public int getOrder() {
        return SeedOrder.ADMIN;
    }

    @Override
    public boolean isEnabled() {
        return seedProperties.getAdmin().isEnabled();
    }

    @Override
    public void seed() {
        if (userRepository.existsByRole(UserRole.ADMIN)) {
            log.info("Admin user already exists. Skipping admin seed.");
            return;
        }

        SeedProperties.Admin config = seedProperties.getAdmin();
        String fullName = normalizeRequired(config.getFullName(), "ADMIN_FULL_NAME");
        String email = normalizeRequired(config.getEmail(), "ADMIN_EMAIL").toLowerCase(Locale.ROOT);
        String rawPassword = config.getPassword();

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalStateException("Invalid ADMIN_EMAIL format for admin seeding.");
        }

        boolean isProd = environment.acceptsProfiles(Profiles.of("prod"));
        int minPasswordLength = isProd ? PROD_MIN_PASSWORD_LENGTH : DEV_MIN_PASSWORD_LENGTH;
        if (rawPassword == null || rawPassword.isBlank() || rawPassword.length() < minPasswordLength) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must be provided and at least " + minPasswordLength + " characters long."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Cannot seed admin: a non-admin account already uses the configured ADMIN_EMAIL."
            );
        }

        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setPhoneNumber(normalizeOptional(config.getPhoneNumber()));
        admin.setRole(UserRole.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setEmailVerified(true);

        try {
            userRepository.saveAndFlush(admin);
            log.info("Initial ADMIN account seeded successfully for email: {}", email);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Admin seed skipped due to concurrent initialization for email: {}", email);
        }
    }

    private String normalizeRequired(String value, String envKey) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    envKey + " must be configured when app.seed.admin.enabled=true."
            );
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
