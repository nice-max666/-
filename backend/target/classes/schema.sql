-- =============================================
-- 毕业选题系统 - MySQL 数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS graduation_topic 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE graduation_topic;

-- =============================================
-- 学生表
-- =============================================
DROP TABLE IF EXISTS topic_selections;
DROP TABLE IF EXISTS topics;
DROP TABLE IF EXISTS teachers;
DROP TABLE IF EXISTS students;

CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(50) PRIMARY KEY COMMENT '学号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    major VARCHAR(100) COMMENT '专业',
    class_name VARCHAR(50) COMMENT '班级',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- =============================================
-- 教师表
-- =============================================
CREATE TABLE IF NOT EXISTS teachers (
    teacher_id VARCHAR(50) PRIMARY KEY COMMENT '工号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    title VARCHAR(50) COMMENT '职称',
    department VARCHAR(100) COMMENT '院系',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- =============================================
-- 选题表
-- =============================================
CREATE TABLE IF NOT EXISTS topics (
    topic_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '选题ID',
    title VARCHAR(200) NOT NULL COMMENT '选题名称',
    description TEXT COMMENT '选题描述',
    requirements TEXT COMMENT '选题要求',
    teacher_id VARCHAR(50) COMMENT '指导教师工号',
    max_students INT NOT NULL DEFAULT 1 COMMENT '最大人数',
    current_students INT NOT NULL DEFAULT 0 COMMENT '已选人数',
    status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态(active/closed)',
    category VARCHAR(100) COMMENT '分类',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选题表';

-- =============================================
-- 选题申请表
-- =============================================
CREATE TABLE IF NOT EXISTS topic_selections (
    selection_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    student_id VARCHAR(50) COMMENT '学生学号',
    topic_id BIGINT COMMENT '选题ID',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态(pending/accepted/rejected)',
    apply_time TIMESTAMP COMMENT '申请时间',
    accept_time TIMESTAMP COMMENT '审核时间',
    remark VARCHAR(500) COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_topic_id (topic_id),
    INDEX idx_status (status),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE SET NULL,
    FOREIGN KEY (topic_id) REFERENCES topics(topic_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选题申请表';

-- =============================================
-- 插入初始测试数据
-- =============================================

-- 插入学生数据
INSERT INTO students (student_id, name, password, major, class_name, email, phone) VALUES
('2021001', '张三', '123456', '计算机科学与技术', '计科2101班', 'zhangsan@example.com', '13800138001'),
('2021002', '李四', '123456', '软件工程', '软工2102班', 'lisi@example.com', '13800138002'),
('2021003', '王五', '123456', '网络工程', '网工2101班', 'wangwu@example.com', '13800138003'),
('2021004', '赵六', '123456', '计算机科学与技术', '计科2101班', 'zhaoliu@example.com', '13800138004'),
('2021005', '钱七', '123456', '软件工程', '软工2102班', 'qianqi@example.com', '13800138005');

-- 插入教师数据
INSERT INTO teachers (teacher_id, name, password, title, department, email, phone) VALUES
('T001', '李明', '123456', '教授', '计算机学院', 'liming@example.com', '13900139001'),
('T002', '王芳', '123456', '副教授', '计算机学院', 'wangfang@example.com', '13900139002'),
('T003', '张伟', '123456', '讲师', '软件学院', 'zhangwei@example.com', '13900139003'),
('T004', '刘洋', '123456', '教授', '网络工程学院', 'liuyang@example.com', '13900139004');

-- 插入选题数据
INSERT INTO topics (title, description, requirements, teacher_id, max_students, current_students, status, category) VALUES
('基于人工智能的图像识别系统设计', '设计并实现一个基于深度学习的图像识别系统，支持多种物体分类。', '熟悉Python、TensorFlow/PyTorch，了解CNN原理。', 'T001', 3, 0, 'active', '人工智能'),
('电商平台后端架构设计与实现', '设计一个高可用的电商平台后端系统，包含订单管理、商品管理等模块。', '熟悉Spring Boot、MySQL、Redis，了解微服务架构。', 'T002', 2, 0, 'active', 'Web开发'),
('智能家居控制系统开发', '开发一个智能家居控制系统，支持设备联动和远程控制。', '熟悉物联网技术、MQTT协议、嵌入式开发。', 'T003', 2, 0, 'active', '物联网'),
('大数据分析平台建设', '构建一个大数据分析平台，支持海量数据的实时处理和可视化展示。', '熟悉Hadoop、Spark、Hive，了解数据仓库概念。', 'T004', 3, 0, 'active', '大数据'),
('区块链技术在供应链中的应用研究', '研究区块链技术在供应链管理中的应用，实现溯源和防伪功能。', '了解区块链原理、智能合约开发。', 'T001', 2, 0, 'active', '区块链'),
('社交网络数据挖掘与分析', '分析社交网络数据，挖掘用户行为模式和社区结构。', '熟悉数据挖掘算法、图论知识。', 'T002', 2, 0, 'active', '数据挖掘'),
('移动应用安全防护机制研究', '研究移动应用的安全威胁和防护机制。', '了解Android/iOS开发，熟悉安全漏洞分析。', 'T003', 1, 0, 'active', '网络安全'),
('边缘计算在智能交通中的应用', '探索边缘计算技术在智能交通系统中的应用。', '了解边缘计算架构、实时数据处理。', 'T004', 2, 0, 'active', '边缘计算');

-- 插入选题申请数据
INSERT INTO topic_selections (student_id, topic_id, status, apply_time, accept_time, remark) VALUES
('2021001', 1, 'pending', '2024-03-01 10:00:00', NULL, '对AI方向很感兴趣'),
('2021002', 2, 'accepted', '2024-03-02 14:30:00', '2024-03-03 09:00:00', '希望参与电商项目'),
('2021003', 3, 'rejected', '2024-03-01 11:00:00', NULL, '申请理由充分'),
('2021004', 1, 'pending', '2024-03-03 15:00:00', NULL, '想学习深度学习'),
('2021005', 4, 'accepted', '2024-03-04 09:00:00', '2024-03-04 10:00:00', '对大数据感兴趣');

-- 更新已接受申请的选题人数
UPDATE topics SET current_students = 2 WHERE topic_id = 1;
UPDATE topics SET current_students = 1 WHERE topic_id = 2;
UPDATE topics SET current_students = 1 WHERE topic_id = 4;

-- =============================================
-- 创建视图：选题详情视图（包含教师信息）
-- =============================================
DROP VIEW IF EXISTS v_topic_details;
CREATE VIEW v_topic_details AS
SELECT 
    t.topic_id,
    t.title,
    t.description,
    t.requirements,
    t.max_students,
    t.current_students,
    t.status,
    t.category,
    t.created_at,
    te.name AS teacher_name,
    te.title AS teacher_title
FROM topics t
LEFT JOIN teachers te ON t.teacher_id = te.teacher_id;

-- =============================================
-- 创建视图：学生申请详情视图
-- =============================================
DROP VIEW IF EXISTS v_selection_details;
CREATE VIEW v_selection_details AS
SELECT 
    s.selection_id,
    s.student_id,
    st.name AS student_name,
    s.topic_id,
    t.title AS topic_title,
    s.status,
    s.apply_time,
    s.accept_time,
    s.remark
FROM topic_selections s
LEFT JOIN students st ON s.student_id = st.student_id
LEFT JOIN topics t ON s.topic_id = t.topic_id;

SELECT '数据库初始化完成' AS message;