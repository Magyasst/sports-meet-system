package com.sportsmeet.controller;

import com.sportsmeet.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(statisticsService.getDashboardStats());
    }

    @GetMapping("/registrations")
    public ResponseEntity<List<Map<String, Object>>> getRegistrationStats() {
        return ResponseEntity.ok(statisticsService.getRegistrationStats());
    }

    @GetMapping("/sport-participation")
    public ResponseEntity<List<Map<String, Object>>> getSportParticipationStats() {
        return ResponseEntity.ok(statisticsService.getSportParticipationStats());
    }

    @GetMapping("/class-participation")
    public ResponseEntity<List<Map<String, Object>>> getClassParticipationStats() {
        return ResponseEntity.ok(statisticsService.getClassParticipationStats());
    }

    @GetMapping("/scores")
    public ResponseEntity<List<Map<String, Object>>> getScoreStats() {
        return ResponseEntity.ok(statisticsService.getScoreStats());
    }

    @GetMapping("/gender-ratio")
    public ResponseEntity<Map<String, Object>> getGenderParticipationRatio() {
        return ResponseEntity.ok(statisticsService.getGenderParticipationRatio());
    }

    @GetMapping("/sport-type-distribution")
    public ResponseEntity<List<Map<String, Object>>> getSportTypeDistribution() {
        return ResponseEntity.ok(statisticsService.getSportTypeDistribution());
    }
}