-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS sports_meet DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sports_meet;

-- 2. 先创建user表
CREATE TABLE IF NOT EXISTS `user` (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    class_name VARCHAR(50),
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

-- 3. 再创建sport表
CREATE TABLE IF NOT EXISTS sport (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     name VARCHAR(100) NOT NULL,
    type ENUM('田赛', '径赛') NOT NULL,
    gender ENUM('男子', '女子') NOT NULL,
    max_participants INT NOT NULL,
    description TEXT,
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

-- 4. 最后创建registration表（此时外键引用的表都已存在）
CREATE TABLE IF NOT EXISTS registration (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            student_id BIGINT NOT NULL,
                                            sport_id BIGINT NOT NULL,
                                            status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    result VARCHAR(100),
    score INT,
    ranking INT,
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES `user`(id),
    FOREIGN KEY (sport_id) REFERENCES sport(id)
    );

-- 5. 插入数据
INSERT INTO `user` (username, password, role, real_name, class_name, phone) VALUES
                                                                                ('admin', 'admin123', 'ADMIN', '系统管理员', NULL, '13800138000'),
                                                                                ('teacher1', 'teacher123', 'TEACHER', '张老师', NULL, '13900139000'),
                                                                                ('student1', 'student123', 'STUDENT', '李小明', '高三(1)班', '13700137000'),
                                                                                ('student2', 'student123', 'STUDENT', '王小红', '高三(2)班', '13600136000');

INSERT INTO sport (name, type, gender, max_participants, description) VALUES
                                                                          ('100米短跑', '径赛', '男子', 20, '男子100米短跑比赛'),
                                                                          ('跳高', '田赛', '男子', 15, '男子跳高比赛'),
                                                                          ('800米长跑', '径赛', '女子', 25, '女子800米长跑比赛'),
                                                                          ('铅球', '田赛', '女子', 12, '女子铅球比赛');