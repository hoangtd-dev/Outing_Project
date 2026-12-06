package com.outingco.identity.config;

import com.outingco.identity.service.seed.DefaultDataSeeder;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Runs the seed at start-up (after Flyway). A failure stops the service start (A-211: fail clearly). */
@Component
public class SeedRunner implements ApplicationRunner {

    private final DefaultDataSeeder seeder;

    public SeedRunner(DefaultDataSeeder seeder) {
        this.seeder = seeder;
    }

    @Override
    public void run(ApplicationArguments args) {
        seeder.seed();
    }
}
