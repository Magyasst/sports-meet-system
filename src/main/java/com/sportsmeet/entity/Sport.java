package com.sportsmeet.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Sport {
    private Long id;
    private String name;
    private String type; // 田赛/径赛
    private String gender; // 男子/女子
    private Integer maxParticipants;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
