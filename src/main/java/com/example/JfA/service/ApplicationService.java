package com.example.JfA.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.JfA.model.JobApplication;
import com.example.JfA.repository.JobApplicationRepository;

@Service
public class ApplicationService {

    private final JobApplicationRepository repository;

    public ApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public List<JobApplication> getAll() {
        return repository.findAll();
    }

    public JobApplication create(JobApplication application) {
        application.setId(null); // make sure it is treated as NEW
        return repository.save(application);
    }

    public JobApplication update(Long id, JobApplication data) {
        JobApplication existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        existing.setCompanyName(data.getCompanyName());
        existing.setJobTitle(data.getJobTitle());
        existing.setAppliedDate(data.getAppliedDate());
        existing.setStageReached(data.getStageReached());
        existing.setOutcome(data.getOutcome());
        existing.setNotes(data.getNotes());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}