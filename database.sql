-- =============================================
-- 人事部招聘岗位管理系统 - 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS recruitment_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE recruitment_system;

-- 岗位表
DROP TABLE IF EXISTS job_position;
CREATE TABLE job_position (
  id          BIGINT        AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100)  NOT NULL COMMENT '岗位名称',
  description TEXT          COMMENT '岗位描述（职责、要求、加分项）',
  status      VARCHAR(20)   NOT NULL DEFAULT 'draft' COMMENT 'draft/pending/published/closed/archived',
  create_time DATETIME      DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  publish_time DATETIME     COMMENT '发布时间',
  close_time   DATETIME     COMMENT '关闭时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 岗位审批记录表
DROP TABLE IF EXISTS approval_record;
CREATE TABLE approval_record (
  id              BIGINT       AUTO_INCREMENT PRIMARY KEY,
  job_id          BIGINT       NOT NULL COMMENT '关联岗位ID',
  approver        VARCHAR(50)  COMMENT '审批人',
  approval_status VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  comments        VARCHAR(255) COMMENT '审批意见',
  approval_time   DATETIME     COMMENT '审批时间',
  create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (job_id) REFERENCES job_position(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位审批记录表';

-- 岗位统计快报表（可选，由统计接口实时计算填充）
DROP TABLE IF EXISTS job_statistics;
CREATE TABLE job_statistics (
  id              BIGINT         AUTO_INCREMENT PRIMARY KEY,
  stat_date       DATE           NOT NULL,
  total_positions INT            DEFAULT 0,
  published_count INT            DEFAULT 0,
  closed_count    INT            DEFAULT 0,
  avg_active_days DECIMAL(10,2)  DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位统计快报表';

-- 测试数据
INSERT INTO job_position (name, description, status, create_time, publish_time, close_time) VALUES
('Java开发工程师', '职责：1.负责后端服务设计与开发；2.参与系统架构设计。\n要求：1.本科及以上学历；2.3年以上Java开发经验；3.熟悉Spring Boot。\n加分项：有微服务经验者优先。', 'published', '2026-01-15 09:00:00', '2026-01-20 10:00:00', NULL),
('前端开发工程师', '职责：1.负责Web前端页面开发；2.与后端协作完成接口联调。\n要求：1.2年以上Vue/React经验；2.熟悉ES6+。\n加分项：有TypeScript项目经验。', 'published', '2026-02-01 09:00:00', '2026-02-05 14:00:00', NULL),
('产品经理', '职责：1.负责产品需求分析与规划；2.协调研发与设计团队。\n要求：1.3年以上产品经验；2.有B端产品经验。\n加分项：有招聘系统相关经验。', 'pending', '2026-03-10 09:00:00', NULL, NULL),
('测试工程师', '职责：1.编写测试用例与执行测试；2.自动化测试脚本开发。\n要求：1.2年以上测试经验；2.熟悉自动化测试框架。', 'draft', '2026-04-01 09:00:00', NULL, NULL),
('运维工程师', '职责：1.负责生产环境部署与维护；2.监控系统运行状态。\n要求：1.熟悉Linux系统；2.有Docker/K8s经验。', 'closed', '2025-11-01 09:00:00', '2025-11-15 09:00:00', '2026-02-28 18:00:00'),
('数据分析师', '职责：1.负责业务数据分析；2.输出数据报告。\n要求：1.熟练使用SQL/Python；2.有数据可视化经验。', 'archived', '2025-06-01 09:00:00', '2025-06-10 10:00:00', '2025-09-01 18:00:00');