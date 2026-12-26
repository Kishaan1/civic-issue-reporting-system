package com.project.civic.entity;

public enum Category {
    POTHOLE("Potholes & Damaged Roads"), GARBAGE("Garbage Overflow"), WATER_LEAKAGE("Water Leakage"),
    DRAINAGE("Blocked Drainage"), STREETLIGHT("Damaged Streetlight"), SANITATION("Public Sanitation"),
    INFRASTRUCTURE("Broken Public Infrastructure"), OTHER("Other Civic Issue");

    private final String label;
    Category(String label) { this.label = label; }
    public String getLabel() { return label; }
}
