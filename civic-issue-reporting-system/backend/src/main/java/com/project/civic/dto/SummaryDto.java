package com.project.civic.dto;

public record SummaryDto(long total, long pending, long underReview, long inProgress, long resolved, long rejected) {}
