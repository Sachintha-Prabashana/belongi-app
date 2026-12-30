package com.belongi.api.seed.admin;

import com.belongi.api.seed.core.SeedOrder;
import com.belongi.api.seed.core.SeedProperties;
import com.belongi.api.modules.user.entity.AccountStatus;
import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.entity.UserRole;
import com.belongi.api.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminDataSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private SeedProperties seedProperties;
    private MockEnvironment environment;
    private AdminDataSeeder seeder;

    @BeforeEach
    void setUp() {
        seedProperties = new SeedProperties();
        environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        seeder = new AdminDataSeeder(seedProperties, userRepository, passwordEncoder, environment);
    }

    @Test
    void metadata_reportsExpectedNameOrderAndEnabledFlag() {
        assertThat(seeder.getName()).isEqualTo("admin-seeder");
        assertThat(seeder.getOrder()).isEqualTo(SeedOrder.ADMIN);
        assertThat(seeder.isEnabled()).isFalse();

        seedProperties.getAdmin().setEnabled(true);
        assertThat(seeder.isEnabled()).isTrue();
    }

    @Test
    void seed_whenAdminAlreadyExists_skipsSeeding() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(true);

        seeder.seed();

        verify(userRepository).existsByRole(UserRole.ADMIN);
        verify(userRepository, never()).saveAndFlush(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void seed_validDevConfig_seedsNormalizedActiveVerifiedAdmin() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setEnabled(true);
        config.setFullName("  Belongi Admin  ");
        config.setEmail("  Admin@Belongi.COM  ");
        config.setPassword("AdminPass123!");
        config.setPhoneNumber("  +94771234567  ");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        when(userRepository.existsByEmail("admin@belongi.com")).thenReturn(false);
        when(passwordEncoder.encode("AdminPass123!")).thenReturn("encoded-bcrypt-hash");

        seeder.seed();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertThat(saved.getFullName()).isEqualTo("Belongi Admin");
        assertThat(saved.getEmail()).isEqualTo("admin@belongi.com");
        assertThat(saved.getPasswordHash()).isEqualTo("encoded-bcrypt-hash");
        assertThat(saved.getPhoneNumber()).isEqualTo("+94771234567");
        assertThat(saved.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(saved.getAccountStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(saved.getEmailVerified()).isTrue();
    }

    @Test
    void seed_whenFullNameMissing_throwsIllegalStateException() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("   ");
        config.setEmail("admin@belongi.com");
        config.setPassword("AdminPass123!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> seeder.seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_FULL_NAME");

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void seed_whenInvalidEmailFormat_throwsIllegalStateException() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("Belongi Admin");
        config.setEmail("not-an-email");
        config.setPassword("AdminPass123!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> seeder.seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid ADMIN_EMAIL");
    }

    @Test
    void seed_whenPasswordTooShortInDev_throwsIllegalStateException() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("Belongi Admin");
        config.setEmail("admin@belongi.com");
        config.setPassword("short7!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> seeder.seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 8 characters");
    }

    @Test
    void seed_whenPasswordTooShortInProd_throwsIllegalStateException() {
        environment.setActiveProfiles("prod");
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("Belongi Admin");
        config.setEmail("admin@belongi.com");
        config.setPassword("TenChar12!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> seeder.seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 12 characters");
    }

    @Test
    void seed_whenEmailAlreadyUsedByNonAdmin_throwsIllegalStateException() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("Belongi Admin");
        config.setEmail("user@belongi.com");
        config.setPassword("StrongPass123!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        when(userRepository.existsByEmail("user@belongi.com")).thenReturn(true);

        assertThatThrownBy(() -> seeder.seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-admin account already uses");

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void seed_whenConcurrentInsertThrowsDataIntegrityViolation_handlesGracefully() {
        SeedProperties.Admin config = seedProperties.getAdmin();
        config.setFullName("Belongi Admin");
        config.setEmail("admin@belongi.com");
        config.setPassword("StrongPass123!");

        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        when(userRepository.existsByEmail("admin@belongi.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123!")).thenReturn("encoded-hash");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatCode(() -> seeder.seed()).doesNotThrowAnyException();
    }
}
