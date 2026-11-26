package com.example.JfA.model;

public enum Stage {
    APPLIED("Applied"),
    SCREENING("Screening / HR Call"),
    TECHNICAL("Technical Interview"),
    FINAL_ROUND("Final Round"),
    OFFER("Offer");

    private final String label;

    Stage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
