package com.sportsmeet.service.impl;

import com.sportsmeet.mapper.StatisticsMapper;
import com.sportsmeet.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 这里可以添加获取仪表盘统计数据的逻辑
        // 例如：总项目数、总报名数、待审核数等

        return stats;
    }

    @Override
    public List<Map<String, Object>> getRegistrationStats() {
        return statisticsMapper.getRegistrationStats();
    }

    @Override
    public List<Map<String, Object>> getSportParticipationStats() {
        return statisticsMapper.getSportParticipationStats();
    }

    @Override
    public List<Map<String, Object>> getClassParticipationStats() {
        return statisticsMapper.getClassParticipationStats();
    }

    @Override
    public List<Map<String, Object>> getScoreStats() {
        return statisticsMapper.getScoreStats();
    }

    @Override
    public Map<String, Object> getGenderParticipationRatio() {
        return statisticsMapper.getGenderParticipationRatio();
    }

    @Override
    public List<Map<String, Object>> getSportTypeDistribution() {
        return statisticsMapper.getSportTypeDistribution();
    }
}