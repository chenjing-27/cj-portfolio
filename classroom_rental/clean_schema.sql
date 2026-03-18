--清空数据库表结构或数据的脚本，方便开发、测试时重置数据库。

-- 创建数据库
CREATE DATABASE IF NOT EXISTS classroom_rental DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE classroom_rental;

-- 楼宇信息表
CREATE TABLE building_info (
    building_id VARCHAR(10) PRIMARY KEY,
    building_name VARCHAR(50) NOT NULL,
    building_phone VARCHAR(20),
    campus VARCHAR(20) NOT NULL
);

-- 会议室信息表
CREATE TABLE classroom_info (
    classroom_id VARCHAR(20) PRIMARY KEY,
    classroom_name VARCHAR(50) NOT NULL,
    building_id VARCHAR(10) NOT NULL,
    floor INT NOT NULL,
    capacity INT NOT NULL,
    FOREIGN KEY (building_id) REFERENCES building_info(building_id) ON DELETE CASCADE
);

-- 时段表
CREATE TABLE time_slot (
    slot_id INT PRIMARY KEY AUTO_INCREMENT,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL
);

-- 会议室可用时段表
CREATE TABLE classroom_availability (
    availability_id INT PRIMARY KEY AUTO_INCREMENT,
    classroom_id VARCHAR(20) NOT NULL,
    date DATE NOT NULL,
    slot_id INT NOT NULL,
    FOREIGN KEY (classroom_id) REFERENCES classroom_info(classroom_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id) ON DELETE CASCADE,
    UNIQUE KEY unique_availability (classroom_id, date, slot_id)
);

-- 学生信息表
CREATE TABLE student_info (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(50) NOT NULL,
    student_password VARCHAR(100) NOT NULL,
    major VARCHAR(50) NOT NULL,
    grade VARCHAR(20) NOT NULL,
    student_class VARCHAR(20) NOT NULL,
    student_phone VARCHAR(20)
);

-- 预约信息表
CREATE TABLE reservation_info (
    student_id VARCHAR(20) NOT NULL,
    classroom_id VARCHAR(20) NOT NULL,
    date DATE NOT NULL,
    slot_id INT NOT NULL,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE CASCADE,
    FOREIGN KEY (classroom_id) REFERENCES classroom_info(classroom_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id) ON DELETE CASCADE,
    UNIQUE KEY unique_reservation (student_id, classroom_id, date, slot_id)
);

-- 管理员信息表
CREATE TABLE admin_info (
    admin_id VARCHAR(20) PRIMARY KEY,
    admin_name VARCHAR(50) NOT NULL,
    admin_password VARCHAR(100) NOT NULL
);

-- 黑名单表
CREATE TABLE blacklist (
    student_id VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status INT DEFAULT 1,
    admin_id VARCHAR(20) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES admin_info(admin_id) ON DELETE CASCADE
);

-- 操作日志表
CREATE TABLE operation_log (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    admin_id VARCHAR(20) NOT NULL,
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    operation_type VARCHAR(50) NOT NULL,
    operation_content VARCHAR(200) NOT NULL,
    student_id VARCHAR(20),
    FOREIGN KEY (admin_id) REFERENCES admin_info(admin_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES student_info(student_id) ON DELETE SET NULL
);

-- 创建索引
CREATE INDEX idx_reservation_student ON reservation_info(student_id);
CREATE INDEX idx_reservation_classroom ON reservation_info(classroom_id);
CREATE INDEX idx_reservation_date ON reservation_info(date);
CREATE INDEX idx_blacklist_student ON blacklist(student_id);
CREATE INDEX idx_blacklist_status ON blacklist(status);
CREATE INDEX idx_availability_classroom_date ON classroom_availability(classroom_id, date);
CREATE INDEX idx_operation_log_admin ON operation_log(admin_id);
CREATE INDEX idx_operation_log_time ON operation_log(operation_time);