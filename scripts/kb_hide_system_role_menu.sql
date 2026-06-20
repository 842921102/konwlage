-- Hide native RuoYi role menu (/system/role); use KB portal route /kb/more/role (menu 2183) instead.
USE knowl_db;
SET NAMES utf8mb4;

UPDATE sys_menu SET visible = '0' WHERE menu_id = 101;
