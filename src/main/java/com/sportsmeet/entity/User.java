package com.sportsmeet.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role; // ADMIN, TEACHER, STUDENT
    private String realName;
    private String gender; // 添加性别字段: 男, 女
    private String className;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
