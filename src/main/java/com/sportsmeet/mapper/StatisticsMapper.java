package com.sportsmeet.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatisticsMapper {

    // 获取报名统计
    List<Map<String, Object>> getRegistrationStats();

    // 获取项目参与度统计
    List<Map<String, Object>> getSportParticipationStats();

    // 获取班级参与度统计
    List<Map<String, Object>> getClassParticipationStats();

    // 获取成绩统计
    List<Map<String, Object>> getScoreStats();

    // 获取男女参与比例
    Map<String, Object> getGenderParticipationRatio();

    // 获取项目类型分布
    List<Map<String, Object>> getSportTypeDistribution();
}