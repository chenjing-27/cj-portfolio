-- 创建数据库
CREATE DATABASE IF NOT EXISTS classroom_rental DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE classroom_rental;

-- 楼宇信息表
CREATE TABLE building_info (
    building_id VARCHAR(10) PRIMARY KEY COMMENT '楼编号',
    building_name VARCHAR(50) NOT NULL COMMENT '楼名称',
    building_phone VARCHAR(20) COMMENT '联系电话',
    campus VARCHAR(20) NOT NULL COMMENT '所在校区'
) COMMENT '楼宇信息表';

-- 会议室信息表
CREATE TABLE classroom_info (
    classroom_id VARCHAR(20) PRIMARY KEY COMMENT '会议室编号',
    classroom_name VARCHAR(50) NOT NULL COMMENT '会议室名称',
    building_id VARCHAR(10) NOT NULL COMMENT '所属教学楼',
    floor INT NOT NULL COMMENT '所属楼层',
    capacity INT NOT NULL COMMENT '可用座位数',
    FOREIGN KEY (building_id) REFERENCES building_info(building_id) ON DELETE CASCADE
) COMMENT '会议室信息表';

-- 时段表
CREATE TABLE time_slot (
    slot_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '时段编号',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间'
) COMMENT '时段表';

-- 会议室可用时段表
CREATE TABLE classroom_availability (
    availability_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '可用时段编号',
    classroom_id VARCHAR(20) NOT NULL COMMENT '会议室编号',
    date DATE NOT NULL COMMENT '日期',
    slot_id INT NOT NULL COMMENT '时段编号',
    FOREIGN KEY (classroom_id) REFERENCES classroom_info(classroom_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id) ON DELETE CASCADE,
    UNIQUE KEY unique_availability (classroom_id, date, slot_id)
) COMMENT '会议室可用时段表';

-- 学生信息表
CREATE TABLE student_info (
    student_id VARCHAR(20) PRIMARY KEY COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '姓名',
    student_password VARCHAR(100) NOT NULL COMMENT '登录密码',
    major VARCHAR(50) NOT NULL COMMENT '专业',
    grade VARCHAR(20) NOT NULL COMMENT '年段',
    student_class VARCHAR(20) NOT NULL COMMENT '班级',
    student_phone VARCHAR(20) COMMENT '手机号'
) COMMENT '学生信息表';

-- 预约信息表
CREATE TABLE reservation_info (
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    classroom_id VARCHAR(20) NOT NULL COMMENT '会议室编号',
    date DATE NOT NULL COMMENT '预约日期',
    slot_id INT NOT NULL COMMENT '预约时段',
    status INT DEFAULT 1 COMMENT '状态（0:空闲，2：已预约，1:使用中，-1:缺席）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建预约时间',
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE CASCADE,
    FOREIGN KEY (classroom_id) REFERENCES classroom_info(classroom_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id) ON DELETE CASCADE,
    UNIQUE KEY unique_reservation (student_id, classroom_id, date, slot_id)
) COMMENT '预约信息表';

-- 管理员信息表
CREATE TABLE admin_info (
    admin_id VARCHAR(20) PRIMARY KEY COMMENT '管理员编号',
    admin_name VARCHAR(50) NOT NULL COMMENT '姓名',
    admin_password VARCHAR(100) NOT NULL COMMENT '登录密码'
) COMMENT '管理员信息表';

-- 黑名单表
CREATE TABLE blacklist (
    student_id VARCHAR(20) NOT NULL COMMENT '学生编号',
    start_date DATE NOT NULL COMMENT '开始时间',
    end_date DATE NOT NULL COMMENT '结束时间',
    status INT DEFAULT 1 COMMENT '状态（1:生效，-1:失效）',
    admin_id VARCHAR(20) NOT NULL COMMENT '设置的管理员编号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建黑名单时间',
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES admin_info(admin_id) ON DELETE CASCADE
) COMMENT '黑名单表';

-- 操作日志表
CREATE TABLE operation_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志编号',
    admin_id VARCHAR(20) NOT NULL COMMENT '操作管理员编号',
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    operation_content VARCHAR(200) NOT NULL COMMENT '操作内容',
    student_id VARCHAR(20) COMMENT '影响学生编号',
    FOREIGN KEY (admin_id) REFERENCES admin_info(admin_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE SET NULL
) COMMENT '操作日志表';

-- 插入时间段数据（8:00-22:00）
INSERT INTO time_slot (start_time, end_time) VALUES
('08:00:00', '09:00:00'),
('09:00:00', '10:00:00'),
('10:00:00', '11:00:00'),
('11:00:00', '12:00:00'),
('12:00:00', '13:00:00'),
('13:00:00', '14:00:00'),
('14:00:00', '15:00:00'),
('15:00:00', '16:00:00'),
('16:00:00', '17:00:00'),
('17:00:00', '18:00:00'),
('18:00:00', '19:00:00'),
('19:00:00', '20:00:00'),
('20:00:00', '21:00:00'),
('21:00:00', '22:00:00');

-- 创建索引
CREATE INDEX idx_reservation_student ON reservation_info(student_id);
CREATE INDEX idx_reservation_classroom ON reservation_info(classroom_id);
CREATE INDEX idx_reservation_date ON reservation_info(date);
CREATE INDEX idx_blacklist_student ON blacklist(student_id);
CREATE INDEX idx_blacklist_status ON blacklist(status);
CREATE INDEX idx_availability_classroom_date ON classroom_availability(classroom_id, date);
CREATE INDEX idx_operation_log_admin ON operation_log(admin_id);
CREATE INDEX idx_operation_log_time ON operation_log(operation_time);
