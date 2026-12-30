package com.belongi.api.common.security;

import com.belongi.api.common.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentUserArgumentResolverTest {

    private final CurrentUserArgumentResolver resolver = new CurrentUserArgumentResolver();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void supportsParameter_annotatedAuthenticatedUser_returnsTrue() throws Exception {
        Method method = DummyController.class.getDeclaredMethod("withCurrentUser", AuthenticatedUser.class);
        MethodParameter parameter = new MethodParameter(method, 0);

        assertThat(resolver.supportsParameter(parameter)).isTrue();
    }

    @Test
    void resolveArgument_validUserJwt_returnsNonAdminAuthenticatedUser() throws Exception {
        setJwtAuthentication("42", "ROLE_USER");
        MethodParameter parameter = dummyParameter();

        Object result = resolver.resolveArgument(parameter, null, null, null);

        assertThat(result).isEqualTo(new AuthenticatedUser(42L, false));
    }

    @Test
    void resolveArgument_validAdminJwt_returnsAdminAuthenticatedUser() throws Exception {
        setJwtAuthentication("1", "ROLE_ADMIN");
        MethodParameter parameter = dummyParameter();

        Object result = resolver.resolveArgument(parameter, null, null, null);

        assertThat(result).isEqualTo(new AuthenticatedUser(1L, true));
    }

    @Test
    void resolveArgument_missingAuthentication_throwsUnauthorized() throws Exception {
        MethodParameter parameter = dummyParameter();

        assertThatThrownBy(() -> resolver.resolveArgument(parameter, null, null, null))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void resolveArgument_nonJwtPrincipal_throwsUnauthorized() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass")
        );
        MethodParameter parameter = dummyParameter();

        assertThatThrownBy(() -> resolver.resolveArgument(parameter, null, null, null))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void resolveArgument_invalidSubject_throwsUnauthorized() throws Exception {
        setJwtAuthentication("not-a-number", "ROLE_USER");
        MethodParameter parameter = dummyParameter();

        assertThatThrownBy(() -> resolver.resolveArgument(parameter, null, null, null))
                .isInstanceOf(UnauthorizedException.class);
    }

    private void setJwtAuthentication(String subject, String authority) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        JwtAuthenticationToken token = new JwtAuthenticationToken(
                jwt,
                List.of(new SimpleGrantedAuthority(authority))
        );
        SecurityContextHolder.getContext().setAuthentication(token);
    }

    private MethodParameter dummyParameter() throws Exception {
        Method method = DummyController.class.getDeclaredMethod("withCurrentUser", AuthenticatedUser.class);
        return new MethodParameter(method, 0);
    }

    private static class DummyController {
        @SuppressWarnings("unused")
        void withCurrentUser(@CurrentUser AuthenticatedUser user) {
        }
    }
}
