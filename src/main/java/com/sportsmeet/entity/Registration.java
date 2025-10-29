package com.sportsmeet.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Registration {
    private Long id;
    private Long studentId;
    private Long sportId;
    private String status; // PENDING, APPROVED, REJECTED
    private String result;
    private Integer score;
    private Integer ranking;
    private LocalDateTime registerTime;
    private LocalDateTime updateTime;
    
    // 关联字段
    private String studentName;
    private String className;
    private String sportName;
}
