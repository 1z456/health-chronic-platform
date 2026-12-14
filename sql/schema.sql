-- ============================================================
-- 居民健康管理与慢病干预平台 数据库脚本
-- MySQL 8.0
-- ============================================================
CREATE DATABASE IF NOT EXISTS health_chronic
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE health_chronic;

-- 1. 系统用户（医护/管理员）
CREATE TABLE admin_user (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
  username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希密码',
  real_name   VARCHAR(50)  COMMENT '真实姓名',
  role        VARCHAR(20)  DEFAULT 'DOCTOR' COMMENT 'ADMIN/DOCTOR/NURSE',
  phone       VARCHAR(20),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  deleted     TINYINT DEFAULT 0
) COMMENT '系统用户表';

-- 2. 居民健康档案
CREATE TABLE resident (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  name           VARCHAR(50) NOT NULL COMMENT '姓名',
  id_card        VARCHAR(18) UNIQUE COMMENT '身份证',
  gender         VARCHAR(4) COMMENT '性别',
  birth_date     DATE COMMENT '出生日期',
  phone          VARCHAR(20),
  address        VARCHAR(200),
  blood_type     VARCHAR(10),
  allergic_history TEXT COMMENT '过敏史',
  family_history  TEXT COMMENT '家族病史',
  doctor_id      BIGINT COMMENT '责任医生',
  create_time    DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted        TINYINT DEFAULT 0
) COMMENT '居民健康档案';

-- 3. 慢病档案
CREATE TABLE chronic_disease (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  resident_id   BIGINT NOT NULL,
  disease_type  VARCHAR(30) COMMENT 'HYPERTENSION/DIABETES',
  diagnose_date DATE COMMENT '确诊日期',
  stage         VARCHAR(50) COMMENT '分级/分期',
  medication    TEXT COMMENT '用药情况',
  notes         TEXT,
  create_time   DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted       TINYINT DEFAULT 0
) COMMENT '慢病档案';

-- 4. 体检/测量数据
CREATE TABLE examination (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  resident_id BIGINT NOT NULL,
  exam_date   DATE COMMENT '测量日期',
  height      DOUBLE COMMENT '身高 cm',
  weight      DOUBLE COMMENT '体重 kg',
  systolic    DOUBLE COMMENT '收缩压 mmHg',
  diastolic   DOUBLE COMMENT '舒张压 mmHg',
  blood_sugar DOUBLE COMMENT '空腹血糖 mmol/L',
  bmi         DOUBLE COMMENT 'BMI',
  remark      VARCHAR(500),
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
  deleted     TINYINT DEFAULT 0
) COMMENT '体检测量数据';

-- 5. 随访计划
CREATE TABLE followup_plan (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  resident_id BIGINT NOT NULL,
  disease_id  BIGINT COMMENT '关联慢病档案',
  plan_date   DATE COMMENT '计划随访日期',
  status      VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/DONE/OVERDUE',
  content     TEXT COMMENT '随访内容',
  doctor_id   BIGINT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  finish_time DATETIME,
  deleted     TINYINT DEFAULT 0
) COMMENT '慢病随访计划';

-- 默认管理员密码 admin123（BCrypt 哈希，首次可直接执行）
INSERT INTO admin_user (username, password, real_name, role)
VALUES ('admin',
        '$2a$10$7EqJtq98hPqEX7fNZaFWoOeZpYfU6XxYxQcQH0RqS.2vWnLm6KpS',
        '系统管理员', 'ADMIN');
