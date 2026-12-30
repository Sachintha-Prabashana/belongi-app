package com.belongi.api.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {
    private AccessToken accessToken = new AccessToken();
    private RefreshToken refreshToken = new RefreshToken();

    @Getter
    @Setter
    public static class AccessToken {
        private String issuer;
        private String secret;
        private long expiration;
    }

    @Getter
    @Setter
    public static class RefreshToken {
        private long expiration;
        private int length;
        private boolean rotationEnabled;
    }
}
