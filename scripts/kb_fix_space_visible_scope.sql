-- 修复历史知识空间：误设为 user 且无显式空间权限的，改为全部可见
USE knowl_db;
SET NAMES utf8mb4;

UPDATE kb_space s
SET s.visible_scope = 'all',
    s.update_time = NOW()
WHERE s.del_flag = '0'
  AND (s.visible_scope IS NULL OR s.visible_scope = '' OR s.visible_scope = 'user')
  AND NOT EXISTS (
    SELECT 1 FROM kb_space_permission p WHERE p.space_id = s.id
  );
