-- 密码加密SQL脚本
-- 将明文密码更新为MD5加密格式

-- 更新学生密码为MD5格式
UPDATE student_info 
SET student_password = MD5(student_password) 
WHERE student_password IS NOT NULL 
AND LENGTH(student_password) != 32;

-- 更新管理员密码为MD5格式  
UPDATE admin_info 
SET admin_password = MD5(admin_password) 
WHERE admin_password IS NOT NULL 
AND LENGTH(admin_password) != 32;

-- 查看加密结果
SELECT '学生密码加密结果' as '类型';
SELECT student_id, student_name, 
       CASE 
           WHEN LENGTH(student_password) = 32 THEN 'MD5加密'
           ELSE '明文'
       END as '密码格式',
       LEFT(student_password, 16) as '密码示例'
FROM student_info 
WHERE student_password IS NOT NULL;

SELECT '管理员密码加密结果' as '类型';
SELECT admin_id, admin_name,
       CASE 
           WHEN LENGTH(admin_password) = 32 THEN 'MD5加密'
           ELSE '明文'
       END as '密码格式',
       LEFT(admin_password, 16) as '密码示例'
FROM admin_info 
WHERE admin_password IS NOT NULL;

-- 统计加密结果
SELECT '加密统计' as '类型';
SELECT 
    (SELECT COUNT(*) FROM student_info WHERE LENGTH(student_password) = 32) as '学生MD5数量',
    (SELECT COUNT(*) FROM student_info WHERE LENGTH(student_password) != 32 AND student_password IS NOT NULL) as '学生明文数量',
    (SELECT COUNT(*) FROM admin_info WHERE LENGTH(admin_password) = 32) as '管理员MD5数量',
    (SELECT COUNT(*) FROM admin_info WHERE LENGTH(admin_password) != 32 AND admin_password IS NOT NULL) as '管理员明文数量';
