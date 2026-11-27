package com.polishpro.backend.config;

import com.polishpro.backend.entity.ServiceCategory;
import com.polishpro.backend.repository.ServiceCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ServiceSeeder implements CommandLineRunner {

    private final ServiceCategoryRepository categoryRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;   // already seeded
        }

        categoryRepository.save(ServiceCategory.builder()
                .code("home").title("Home Cleaning")
                .description("Regular upkeep for every room, kitchen and bathroom.")
                .imageKey("home").build());

        categoryRepository.save(ServiceCategory.builder()
                .code("office").title("Office Cleaning")
                .description("Spotless workspaces, scheduled around your team.")
                .imageKey("office").build());

        categoryRepository.save(ServiceCategory.builder()
                .code("deep").title("Deep Cleaning")
                .description("Thorough scrubbing from top to bottom.")
                .imageKey("deep").build());

        System.out.println("Service categories seeded");
    }
}