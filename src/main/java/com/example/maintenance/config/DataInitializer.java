package com.example.maintenance.config;

import com.example.maintenance.entity.User;
import com.example.maintenance.repository.MaintenanceRuleRepository;
import com.example.maintenance.repository.SparePartRepository;
import com.example.maintenance.repository.UserRepository;
import com.example.maintenance.service.DefaultDataProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final SparePartRepository sparePartRepository;
    private final MaintenanceRuleRepository ruleRepository;
    private final DefaultDataProvider defaultDataProvider;

    public DataInitializer(UserRepository userRepository,
                           SparePartRepository sparePartRepository,
                           MaintenanceRuleRepository ruleRepository,
                           DefaultDataProvider defaultDataProvider) {
        this.userRepository = userRepository;
        this.sparePartRepository = sparePartRepository;
        this.ruleRepository = ruleRepository;
        this.defaultDataProvider = defaultDataProvider;
    }

    @Override
    public void run(String... args) {
        List<User> users = userRepository.findAll();
        int seeded = 0;
        for (User u : users) {
            int templateParts = sparePartRepository.findTemplatesByOwnerId(u.getId()).size();
            int templateRules = ruleRepository.findTemplatesByOwnerIdWithSpareParts(u.getId()).size();
            if (templateParts == 0 && templateRules == 0) {
                defaultDataProvider.seedTemplatesFor(u);
                seeded++;
            }
        }
        if (seeded > 0) {
            log.info("Created default maintenance templates for {} existing user(s)", seeded);
        }
    }
}
