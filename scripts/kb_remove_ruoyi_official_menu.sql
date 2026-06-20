-- Remove RuoYi official website menu (menu_id=4); not used in KB portal.
USE knowl_db;
SET NAMES utf8mb4;

DELETE FROM sys_role_menu WHERE menu_id = 4;
DELETE FROM sys_menu WHERE menu_id = 4;
