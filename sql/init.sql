-- 创建数据库
CREATE DATABASE IF NOT EXISTS self_discipline DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE self_discipline;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `student_id` VARCHAR(20) UNIQUE NOT NULL COMMENT '学号',
  `name` VARCHAR(50) NOT NULL,
  `class_name` VARCHAR(50) NOT NULL,
  `major` VARCHAR(100),
  `password` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(20),
  `avatar_url` VARCHAR(500),
  `role` TINYINT DEFAULT 0 COMMENT '0-学生 1-辅导员 2-管理员',
  `total_score` INT DEFAULT 0 COMMENT '总积分',
  `continuous_days` INT DEFAULT 0 COMMENT '当前连续打卡天数',
  `max_continuous_days` INT DEFAULT 0 COMMENT '历史最高连续天数',
  `status` TINYINT DEFAULT 1 COMMENT '1-正常 0-禁用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_class (`class_name`),
  INDEX idx_student_id (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 任务类型表
CREATE TABLE IF NOT EXISTS `task_type` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `type_name` VARCHAR(50) NOT NULL COMMENT '类型名称（学习/生活/自律/考证）',
  `icon` VARCHAR(50),
  `default_weight` INT NOT NULL COMMENT '基础积分权重',
  `is_system` TINYINT DEFAULT 0 COMMENT '1-系统内置 0-用户自定义'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认任务类型
INSERT INTO `task_type` (`type_name`, `icon`, `default_weight`, `is_system`) VALUES
('学习', 'book', 20, 1),
('生活', 'life', 10, 1),
('自律', 'self-discipline', 15, 1),
('考证', 'certificate', 20, 1);

-- 3. 打卡任务表
CREATE TABLE IF NOT EXISTS `task` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `task_type_id` INT NOT NULL,
  `task_name` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `cycle_type` TINYINT DEFAULT 0 COMMENT '0-每日 1-每周 2-指定日期',
  `cycle_config` JSON COMMENT '周期配置（如周几、具体日期）',
  `start_time` TIME COMMENT '打卡开始时间',
  `end_time` TIME COMMENT '打卡截止时间',
  `weight` INT DEFAULT 10 COMMENT '单次积分权重',
  `is_template` TINYINT DEFAULT 0 COMMENT '1-系统模板 0-自定义',
  `creator_id` BIGINT COMMENT '创建人ID（管理员或学生）',
  `status` TINYINT DEFAULT 1 COMMENT '1-启用 0-停用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_creator (`creator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 用户-任务关联表
CREATE TABLE IF NOT EXISTS `user_task` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `task_id` BIGINT NOT NULL,
  `custom_weight` INT COMMENT '用户自定义权重（覆盖默认）',
  `remind_time` TIME COMMENT '自定义提醒时间',
  `status` TINYINT DEFAULT 1 COMMENT '1-进行中 0-已暂停 2-已完成',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY uk_user_task (`user_id`, `task_id`),
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 打卡记录表
CREATE TABLE IF NOT EXISTS `punch_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_task_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `task_id` BIGINT NOT NULL,
  `punch_date` DATE NOT NULL,
  `punch_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '实际打卡时间',
  `punch_type` TINYINT DEFAULT 0 COMMENT '0-正常 1-补卡 2-管理员代打',
  `content_text` TEXT COMMENT '文字心得',
  `image_urls` JSON COMMENT '图片URL列表',
  `video_url` VARCHAR(500) COMMENT '视频URL',
  `location` VARCHAR(200) COMMENT '打卡地点',
  `location_lat` DECIMAL(10,8) COMMENT '纬度',
  `location_lng` DECIMAL(11,8) COMMENT '经度',
  `ai_valid_score` DECIMAL(3,2) COMMENT 'AI核验可信度分值 0-1',
  `ai_validate_result` VARCHAR(50) COMMENT 'AI判定结果（正常/存疑/异常）',
  `status` TINYINT DEFAULT 0 COMMENT '0-待审核 1-通过 2-驳回 3-存疑待复审',
  `reviewer_id` BIGINT COMMENT '审核人ID',
  `review_remark` VARCHAR(255),
  `score_earned` INT DEFAULT 0 COMMENT '本次获得积分',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_user_date (`user_id`, `punch_date`),
  INDEX idx_task_date (`task_id`, `punch_date`),
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 用户目标表
CREATE TABLE IF NOT EXISTS `user_plan` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `plan_name` VARCHAR(100) NOT NULL,
  `plan_type` TINYINT DEFAULT 0 COMMENT '0-学期目标 1-月度目标 2-周目标',
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `description` TEXT,
  `status` TINYINT DEFAULT 1 COMMENT '1-进行中 0-已暂停 2-已完成',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 目标-任务关联表
CREATE TABLE IF NOT EXISTS `plan_task` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `task_id` BIGINT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_plan_task (`plan_id`, `task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 文件元数据表
CREATE TABLE IF NOT EXISTS `file_meta` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `file_url` VARCHAR(500) NOT NULL,
  `file_type` VARCHAR(50),
  `file_size` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. AI对话历史表
CREATE TABLE IF NOT EXISTS `ai_chat_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `session_id` VARCHAR(100),
  `role` VARCHAR(20) NOT NULL COMMENT 'user/assistant',
  `content` TEXT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_session (`user_id`, `session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. AI分析报告表
CREATE TABLE IF NOT EXISTS `ai_analysis_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `class_id` VARCHAR(50),
  `analysis_type` VARCHAR(50) NOT NULL,
  `input_data` JSON,
  `output_data` JSON,
  `status` TINYINT DEFAULT 1 COMMENT '1-成功 0-失败',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (`user_id`),
  INDEX idx_class (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `title` VARCHAR(100) NOT NULL,
  `content` TEXT,
  `type` TINYINT DEFAULT 0 COMMENT '0-系统通知 1-任务提醒 2-审核结果',
  `is_read` TINYINT DEFAULT 0 COMMENT '0-未读 1-已读',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_read (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;