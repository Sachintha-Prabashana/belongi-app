package com.belongi.api.seed.core;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(SeedProperties.class)
public class SeedOrchestrator implements ApplicationRunner {

    private final SeedProperties seedProperties;
    private final List<DataSeeder> seeders;

    @Override
    public void run(ApplicationArguments args) {
        if (!seedProperties.isEnabled()) {
            log.info("Data seeding is globally disabled (app.seed.enabled=false).");
            return;
        }

        List<DataSeeder> orderedSeeders = seeders.stream()
                .sorted(Comparator.comparingInt(DataSeeder::getOrder))
                .toList();

        log.info("Starting data seed pipeline ({} registered seeders).", orderedSeeders.size());

        for (DataSeeder seeder : orderedSeeders) {
            if (!seeder.isEnabled()) {
                log.debug("Skipping disabled seeder: {}", seeder.getName());
                continue;
            }

            long startMs = System.currentTimeMillis();
            log.info("Running seeder [order={}]: {}", seeder.getOrder(), seeder.getName());
            seeder.seed();
            long elapsedMs = System.currentTimeMillis() - startMs;
            log.info("Finished seeder '{}' in {} ms.", seeder.getName(), elapsedMs);
        }
    }
}
