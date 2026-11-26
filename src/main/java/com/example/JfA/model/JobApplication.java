package com.example.JfA.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "job_application")
public class JobApplication {
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @NotBlank
	    private String companyName;

	    @NotBlank
	    private String jobTitle;

	    private LocalDate appliedDate = LocalDate.now();

	    @NotNull
	    @Enumerated(EnumType.STRING)
	    private Stage stageReached = Stage.APPLIED;

	    @NotNull
	    @Enumerated(EnumType.STRING)
	    private Outcome outcome = Outcome.PENDING;

	    private String notes;
	    
	    public JobApplication() { }

	    public JobApplication(String companyName, String jobTitle, Stage stageReached, Outcome outcome) {
	        this.companyName = companyName;
	        this.jobTitle = jobTitle;
	        this.stageReached = stageReached;
	        this.outcome = outcome;
	    }

	    public Long getId() { return id; }
	    public void setId(Long id) { this.id = id; }

	    public String getCompanyName() { return companyName; }
	    public void setCompanyName(String companyName) { this.companyName = companyName; }

	    public String getJobTitle() { return jobTitle; }
	    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

	    public LocalDate getAppliedDate() { return appliedDate; }
	    public void setAppliedDate(LocalDate appliedDate) { this.appliedDate = appliedDate; }

	    public Stage getStageReached() { return stageReached; }
	    public void setStageReached(Stage stageReached) { this.stageReached = stageReached; }

	    public Outcome getOutcome() { return outcome; }
	    public void setOutcome(Outcome outcome) { this.outcome = outcome; }

	    public String getNotes() { return notes; }
	    public void setNotes(String notes) { this.notes = notes; }
}
