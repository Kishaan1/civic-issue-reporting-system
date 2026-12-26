package com.project.civic.dto;

import java.util.Map;

public record AnalyticsDto(Map<String, Long> byCategory, Map<String, Long> byStatus, Map<String, Long> last7Days) {}
