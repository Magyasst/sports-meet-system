package com.sportsmeet.service;

import java.util.List;
import java.util.Map;

public interface StatisticsService {

    Map<String, Object> getDashboardStats();

    List<Map<String, Object>> getRegistrationStats();

    List<Map<String, Object>> getSportParticipationStats();

    List<Map<String, Object>> getClassParticipationStats();

    List<Map<String, Object>> getScoreStats();

    Map<String, Object> getGenderParticipationRatio();

    List<Map<String, Object>> getSportTypeDistribution();
}