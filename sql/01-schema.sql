-- =============================================================
-- 居民健康管理与慢病干预平台 - 数据库建表脚本
-- 数据库：community_health    字符集：utf8mb4
-- 说明：主键采用雪花算法生成，以 19 位字符串存储，避免前端 JS 精度丢失
-- =============================================================
CREATE DATABASE IF NOT EXISTS community_health
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE community_health;


-- 重复执行时先清理旧表，保证脚本可反复运行
DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS sys_dict;
DROP TABLE IF EXISTS health_alert;
DROP TABLE IF EXISTS intervention_record;
DROP TABLE IF EXISTS followup_record;
DROP TABLE IF EXISTS followup_plan;
DROP TABLE IF EXISTS chronic_disease;
DROP TABLE IF EXISTS physical_exam;
DROP TABLE IF EXISTS resident;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -------------------------------------------------------------
-- 1. 系统用户表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              VARCHAR(20)  NOT NULL COMMENT '主键（雪花ID）',
    username        VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password        VARCHAR(100) NOT NULL COMMENT '密码（BCrypt）',
    real_name       VARCHAR(50)  NOT NULL COMMENT '姓名',
    phone           VARCHAR(20)           COMMENT '联系电话',
    role_code       VARCHAR(50)  NOT NULL COMMENT '角色编码',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    last_login_time DATETIME              COMMENT '最后登录时间',
    remark          VARCHAR(255)          COMMENT '备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- -------------------------------------------------------------
-- 2. 角色表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          VARCHAR(20) NOT NULL COMMENT '主键',
    role_code   VARCHAR(50) NOT NULL COMMENT '角色编码：ADMIN/DOCTOR/MANAGER/STATISTIC',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    remark      VARCHAR(255)         COMMENT '备注',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

-- -------------------------------------------------------------
-- 3. 菜单权限表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          VARCHAR(20) NOT NULL COMMENT '主键',
    parent_id   VARCHAR(20)          COMMENT '父级ID，空或0为顶级',
    menu_name   VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path        VARCHAR(100)         COMMENT '前端路由',
    icon        VARCHAR(50)          COMMENT '图标（Element Plus 图标名）',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    menu_type   TINYINT     NOT NULL DEFAULT 1 COMMENT '类型：0目录 1菜单 2按钮',
    permission  VARCHAR(100)         COMMENT '权限标识',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_parent (parent_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '菜单权限表';

-- -------------------------------------------------------------
-- 4. 角色菜单关联表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id          VARCHAR(20) NOT NULL COMMENT '主键',
    role_id     VARCHAR(20) NOT NULL COMMENT '角色ID',
    menu_id     VARCHAR(20) NOT NULL COMMENT '菜单ID',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色菜单关联表';

-- -------------------------------------------------------------
-- 5. 居民健康档案表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS resident;
CREATE TABLE resident (
    id             VARCHAR(20)  NOT NULL COMMENT '主键',
    archive_no     VARCHAR(30)  NOT NULL COMMENT '档案编号：JK+yyyyMM+4位流水',
    name           VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender         TINYINT      NOT NULL DEFAULT 1 COMMENT '性别：1男 2女',
    birth_date     DATE                  COMMENT '出生日期',
    id_card        VARCHAR(20)           COMMENT '身份证号',
    phone          VARCHAR(20)           COMMENT '联系电话',
    address        VARCHAR(255)          COMMENT '现住址',
    past_history   VARCHAR(500)          COMMENT '既往史',
    family_history VARCHAR(500)          COMMENT '家族史',
    health_tags    VARCHAR(255)          COMMENT '健康标签，逗号分隔',
    remark         VARCHAR(255)          COMMENT '备注',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_archive_no (archive_no),
    UNIQUE KEY uk_id_card (id_card),
    KEY idx_name (name),
    KEY idx_phone (phone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '居民健康档案表';

-- -------------------------------------------------------------
-- 6. 体检记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS physical_exam;
CREATE TABLE physical_exam (
    id              VARCHAR(20)   NOT NULL COMMENT '主键',
    resident_id     VARCHAR(20)   NOT NULL COMMENT '居民ID',
    exam_date       DATE          NOT NULL COMMENT '体检日期',
    exam_type       VARCHAR(20)            COMMENT '体检类型：体检/门诊',
    height          DECIMAL(5, 1)          COMMENT '身高 cm',
    weight          DECIMAL(5, 1)          COMMENT '体重 kg',
    bmi             DECIMAL(4, 1)          COMMENT 'BMI',
    sbp             INT                    COMMENT '收缩压 mmHg',
    dbp             INT                    COMMENT '舒张压 mmHg',
    fbg             DECIMAL(4, 1)          COMMENT '空腹血糖 mmol/L',
    hba1c           DECIMAL(4, 1)          COMMENT '糖化血红蛋白 %',
    tc              DECIMAL(4, 2)          COMMENT '总胆固醇 mmol/L',
    tg              DECIMAL(4, 2)          COMMENT '甘油三酯 mmol/L',
    hdl             DECIMAL(4, 2)          COMMENT '高密度脂蛋白 mmol/L',
    ldl             DECIMAL(4, 2)          COMMENT '低密度脂蛋白 mmol/L',
    abnormal_flag   TINYINT       NOT NULL DEFAULT 0 COMMENT '是否异常：1是 0否',
    abnormal_items  VARCHAR(255)           COMMENT '异常指标，逗号分隔',
    conclusion      VARCHAR(500)           COMMENT '体检结论',
    examiner        VARCHAR(50)            COMMENT '体检医生',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resident (resident_id),
    KEY idx_exam_date (exam_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '体检记录表';

-- -------------------------------------------------------------
-- 7. 慢病档案表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS chronic_disease;
CREATE TABLE chronic_disease (
    id            VARCHAR(20) NOT NULL COMMENT '主键',
    resident_id   VARCHAR(20) NOT NULL COMMENT '居民ID',
    disease_type  VARCHAR(50) NOT NULL COMMENT '病种：高血压/糖尿病',
    grade         VARCHAR(20)          COMMENT '分级分期',
    diagnose_date DATE                 COMMENT '确诊日期',
    manage_status VARCHAR(20) NOT NULL DEFAULT '管理中' COMMENT '管理状态',
    doctor_name   VARCHAR(50)          COMMENT '责任医生',
    remark        VARCHAR(255)         COMMENT '备注',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resident (resident_id),
    KEY idx_disease (disease_type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '慢病档案表';

-- -------------------------------------------------------------
-- 8. 随访计划表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS followup_plan;
CREATE TABLE followup_plan (
    id            VARCHAR(20) NOT NULL COMMENT '主键',
    chronic_id    VARCHAR(20) NOT NULL COMMENT '慢病档案ID',
    resident_id   VARCHAR(20) NOT NULL COMMENT '居民ID',
    cycle_type    VARCHAR(30)          COMMENT '随访周期描述',
    cycle_days    INT                  COMMENT '周期天数',
    followup_type VARCHAR(20)          COMMENT '随访方式：门诊/电话/上门',
    doctor_name   VARCHAR(50)          COMMENT '责任医生',
    start_date    DATE                 COMMENT '计划开始日期',
    end_date      DATE                 COMMENT '计划结束日期',
    next_date     DATE                 COMMENT '下次随访日期',
    status        VARCHAR(20) NOT NULL DEFAULT '待执行' COMMENT '状态',
    remark        VARCHAR(255)         COMMENT '备注',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resident (resident_id),
    KEY idx_chronic (chronic_id),
    KEY idx_next_date (next_date),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '随访计划表';

-- -------------------------------------------------------------
-- 9. 随访记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS followup_record;
CREATE TABLE followup_record (
    id                     VARCHAR(20)   NOT NULL COMMENT '主键',
    plan_id                VARCHAR(20)   NOT NULL COMMENT '随访计划ID',
    resident_id            VARCHAR(20)   NOT NULL COMMENT '居民ID',
    chronic_id             VARCHAR(20)            COMMENT '慢病档案ID',
    followup_date          DATE          NOT NULL COMMENT '随访日期',
    followup_type          VARCHAR(20)            COMMENT '随访方式',
    symptoms               VARCHAR(500)           COMMENT '症状体征',
    sbp                    INT                    COMMENT '收缩压 mmHg',
    dbp                    INT                    COMMENT '舒张压 mmHg',
    fbg                    DECIMAL(4, 1)          COMMENT '空腹血糖 mmol/L',
    hba1c                  DECIMAL(4, 1)          COMMENT '糖化血红蛋白 %',
    weight                 DECIMAL(5, 1)          COMMENT '体重 kg',
    medication_compliance  VARCHAR(20)            COMMENT '服药依从性',
    lifestyle_guide        VARCHAR(500)           COMMENT '生活方式指导',
    next_date              DATE                   COMMENT '下次随访日期',
    doctor_name            VARCHAR(50)            COMMENT '随访医生',
    remark                 VARCHAR(255),
    create_time            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted                TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_plan (plan_id),
    KEY idx_resident (resident_id),
    KEY idx_followup_date (followup_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '随访记录表';

-- -------------------------------------------------------------
-- 10. 干预记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS intervention_record;
CREATE TABLE intervention_record (
    id                VARCHAR(20)  NOT NULL COMMENT '主键',
    resident_id       VARCHAR(20)  NOT NULL COMMENT '居民ID',
    followup_id       VARCHAR(20)           COMMENT '关联随访记录ID',
    intervention_type VARCHAR(50)           COMMENT '干预类型',
    content           VARCHAR(1000)         COMMENT '干预内容',
    effect            VARCHAR(500)          COMMENT '干预效果',
    intervention_date DATE                  COMMENT '干预日期',
    doctor_name       VARCHAR(50)           COMMENT '干预医生',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted           TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resident (resident_id),
    KEY idx_followup (followup_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '干预记录表';

-- -------------------------------------------------------------
-- 11. 健康预警表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS health_alert;
CREATE TABLE health_alert (
    id              VARCHAR(20)  NOT NULL COMMENT '主键',
    resident_id     VARCHAR(20)  NOT NULL COMMENT '居民ID',
    source_type     VARCHAR(20)           COMMENT '来源：体检/随访',
    source_id       VARCHAR(20)           COMMENT '来源记录ID',
    indicator       VARCHAR(50)           COMMENT '异常指标',
    indicator_value VARCHAR(50)           COMMENT '指标值',
    reference_range VARCHAR(50)           COMMENT '参考范围',
    alert_level     VARCHAR(20)           COMMENT '预警等级：高/中/低',
    status          VARCHAR(20)  NOT NULL DEFAULT '待处置' COMMENT '状态',
    handle_user     VARCHAR(50)           COMMENT '处置人',
    handle_time     DATETIME              COMMENT '处置时间',
    handle_remark   VARCHAR(500)          COMMENT '处置意见',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_resident (resident_id),
    KEY idx_status (status),
    KEY idx_source (source_type, source_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '健康预警表';

-- -------------------------------------------------------------
-- 12. 数据字典表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    id          VARCHAR(20) NOT NULL COMMENT '主键',
    dict_type   VARCHAR(50) NOT NULL COMMENT '字典类型',
    dict_code   VARCHAR(50) NOT NULL COMMENT '字典编码',
    dict_name   VARCHAR(50) NOT NULL COMMENT '字典名称',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_type_code (dict_type, dict_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据字典表';

-- -------------------------------------------------------------
-- 13. 操作日志表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id             VARCHAR(20)  NOT NULL COMMENT '主键',
    user_id        VARCHAR(20)           COMMENT '操作人ID',
    username       VARCHAR(50)           COMMENT '操作人账号',
    module         VARCHAR(50)           COMMENT '业务模块',
    operation_type VARCHAR(20)           COMMENT '操作类型',
    content        VARCHAR(500)          COMMENT '操作内容',
    request_url    VARCHAR(255)          COMMENT '请求地址',
    request_method VARCHAR(10)           COMMENT '请求方式',
    ip             VARCHAR(50)           COMMENT '客户端IP',
    cost_time      BIGINT                COMMENT '耗时（毫秒）',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_create_time (create_time),
    KEY idx_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 表间关系说明：
-- resident 1:N physical_exam / chronic_disease / followup_plan / health_alert
-- chronic_disease 1:N followup_plan
-- followup_plan 1:N followup_record
-- followup_record 1:N intervention_record
-- sys_role 1:N sys_user（按 role_code 关联）
-- sys_role N:M sys_menu（通过 sys_role_menu）
-- 全部业务表保留 create_time / update_time / deleted 字段
-- =============================================================
