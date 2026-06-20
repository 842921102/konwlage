-- Fix "更多" submenu routes: parent must be directory (M) for children to register in Vue Router
USE knowl_db;
SET NAMES utf8mb4;

UPDATE sys_menu
SET menu_type = 'M', component = 'ParentView'
WHERE menu_id = 2005;

INSERT INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
  is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark
) VALUES (
  '2189', '更多首页', '2005', '0', 'index', 'kb/more/index', '', '',
  1, 0, 'C', '1', '0', '', 'more', 'admin', sysdate(), ''
) ON DUPLICATE KEY UPDATE
  menu_name = VALUES(menu_name),
  parent_id = VALUES(parent_id),
  order_num = VALUES(order_num),
  path = VALUES(path),
  component = VALUES(component),
  menu_type = 'C',
  visible = '1',
  status = '0';

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (1, 2189);
