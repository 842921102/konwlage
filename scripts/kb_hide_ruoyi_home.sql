-- RuoYi dashboard (/index) is removed in frontend router; default home is /kb/home.
-- menu_id=1 is 系统管理 — do NOT hide it. Use kb_restore_ruoyi_system_menus.sql instead.
USE knowl_db;
SET NAMES utf8mb4;

-- Ensure system management stays visible
UPDATE sys_menu SET visible = '1', status = '0', order_num = 90 WHERE menu_id = 1;
