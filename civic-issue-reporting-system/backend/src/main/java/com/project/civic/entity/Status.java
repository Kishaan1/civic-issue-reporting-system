package com.project.civic.entity;

public enum Status {
    PENDING("Pending"), UNDER_REVIEW("Under Review"), IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"), REJECTED("Rejected");

    private final String label;
    Status(String label) { this.label = label; }
    public String getLabel() { return label; }
}
