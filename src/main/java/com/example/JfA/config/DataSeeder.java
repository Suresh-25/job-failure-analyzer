package com.example.JfA.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.example.JfA.model.JobApplication;
import com.example.JfA.model.Outcome;
import com.example.JfA.model.Stage;
import com.example.JfA.repository.JobApplicationRepository;

@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final JobApplicationRepository repository;

    public DataSeeder(JobApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return; // data already exists
        }
        add(30, Stage.APPLIED, Outcome.NO_RESPONSE);   // 30 no response
        add(12, Stage.APPLIED, Outcome.REJECTED);      // 12 rejected before interview
        add(2, Stage.SCREENING, Outcome.REJECTED);     // stopped at screening
        add(4, Stage.TECHNICAL, Outcome.REJECTED);     // stopped at technical
        add(1, Stage.FINAL_ROUND, Outcome.REJECTED);   // lost in final
        add(1, Stage.FINAL_ROUND, Outcome.PENDING);    // waiting after final
    }

    private void add(int times, Stage stage, Outcome outcome) {
        for (int i = 1; i <= times; i++) {
            repository.save(new JobApplication("Company " + stage + "-" + i, "Java Developer", stage, outcome));
        }
    }
}
