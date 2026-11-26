package com.example.JfA.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.JfA.model.JobApplication;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
}
