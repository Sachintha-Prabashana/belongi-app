package com.belongi.api.seed.core;

public interface DataSeeder {

    /**
     * Human-readable name used in startup logs.
     */
    String getName();

    /**
     * Lower values execute first. See {@link SeedOrder}.
     */
    int getOrder();

    /**
     * Whether this seeder is enabled in the current environment configuration.
     */
    boolean isEnabled();

    /**
     * Idempotent seeding operation. Must be safe to execute on every application startup.
     */
    void seed();
}
