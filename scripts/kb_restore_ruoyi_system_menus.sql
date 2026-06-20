-- Restore RuoYi native system / monitor / tool menus for super admin.
-- Note: RuoYi dashboard (/index) is frontend-only; menu_id=1 is 系统管理, NOT the dashboard.
USE knowl_db;
SET NAMES utf8mb4;

-- Top-level directories
UPDATE sys_menu SET visible = '1', status = '0', order_num = 90 WHERE menu_id = 1;
UPDATE sys_menu SET visible = '1', status = '0', order_num = 91 WHERE menu_id = 2;
UPDATE sys_menu SET visible = '1', status = '0', order_num = 92 WHERE menu_id = 3;
-- Hide external RuoYi website link
UPDATE sys_menu SET visible = '0', status = '1' WHERE menu_id = 4;

-- System management children (100-108)
UPDATE sys_menu SET visible = '1', status = '0' WHERE menu_id BETWEEN 100 AND 108;

-- System monitor children (109-114)
UPDATE sys_menu SET visible = '1', status = '0' WHERE menu_id BETWEEN 109 AND 114;

-- System tool children (115-117)
UPDATE sys_menu SET visible = '1', status = '0' WHERE menu_id BETWEEN 115 AND 117;

-- Button permissions under system menus (1000-1060 approx)
UPDATE sys_menu SET visible = '0', status = '0' WHERE menu_id BETWEEN 1000 AND 1060;

-- Grant admin role all native RuoYi menus
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id
FROM sys_menu m
WHERE m.menu_id BETWEEN 1 AND 117
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 1 AND rm.menu_id = m.menu_id
  );

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id
FROM sys_menu m
WHERE m.menu_id BETWEEN 1000 AND 1060
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 1 AND rm.menu_id = m.menu_id
  );
