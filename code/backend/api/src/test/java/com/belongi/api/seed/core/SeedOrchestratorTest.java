package com.belongi.api.seed.core;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SeedOrchestratorTest {

    @Test
    void run_executesEnabledSeedersInAscendingOrder() {
        SeedProperties properties = new SeedProperties();
        properties.setEnabled(true);

        List<String> executionLog = new ArrayList<>();
        DataSeeder categorySeeder = stubSeeder("category-seeder", SeedOrder.CATEGORY, true, executionLog);
        DataSeeder adminSeeder = stubSeeder("admin-seeder", SeedOrder.ADMIN, true, executionLog);
        DataSeeder disabledSeeder = stubSeeder("disabled-seeder", 150, false, executionLog);

        SeedOrchestrator orchestrator = new SeedOrchestrator(
                properties,
                List.of(categorySeeder, disabledSeeder, adminSeeder)
        );

        orchestrator.run(new DefaultApplicationArguments());

        assertThat(executionLog).containsExactly("admin-seeder", "category-seeder");
    }

    @Test
    void run_whenGloballyDisabled_skipsAllSeeders() {
        SeedProperties properties = new SeedProperties();
        properties.setEnabled(false);

        List<String> executionLog = new ArrayList<>();
        DataSeeder adminSeeder = stubSeeder("admin-seeder", SeedOrder.ADMIN, true, executionLog);

        SeedOrchestrator orchestrator = new SeedOrchestrator(properties, List.of(adminSeeder));

        orchestrator.run(new DefaultApplicationArguments());

        assertThat(executionLog).isEmpty();
    }

    private DataSeeder stubSeeder(String name, int order, boolean enabled, List<String> log) {
        return new DataSeeder() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public int getOrder() {
                return order;
            }

            @Override
            public boolean isEnabled() {
                return enabled;
            }

            @Override
            public void seed() {
                log.add(name);
            }
        };
    }
}
