package com.belongi.api.seed.core;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.seed")
public class SeedProperties {

    private boolean enabled = true;
    private Admin admin = new Admin();
    private Category category = new Category();

    @Getter
    @Setter
    public static class Admin {
        private boolean enabled = false;
        private String fullName;
        private String email;
        private String password;
        private String phoneNumber;
    }

    @Getter
    @Setter
    public static class Category {
        private boolean enabled = true;
    }
}
