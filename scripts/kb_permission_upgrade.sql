-- 知识库权限体系升级：文档权限表、字段、字典、角色、菜单权限
USE knowl_db;
SET NAMES utf8mb4;

-- 1. kb_document 增加权限字段
SET @db = DATABASE();
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_document' AND COLUMN_NAME='permission_mode')=0,
  'ALTER TABLE kb_document ADD COLUMN permission_mode varchar(30) DEFAULT ''inherit'' COMMENT ''权限模式 inherit/private/custom/all'' AFTER publish_status', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_document' AND COLUMN_NAME='upload_user_id')=0,
  'ALTER TABLE kb_document ADD COLUMN upload_user_id bigint DEFAULT NULL COMMENT ''上传人ID'' AFTER permission_mode', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_document' AND COLUMN_NAME='is_public')=0,
  'ALTER TABLE kb_document ADD COLUMN is_public char(1) DEFAULT ''0'' COMMENT ''是否公开 0否1是'' AFTER upload_user_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE kb_document SET upload_user_id = owner_user_id WHERE upload_user_id IS NULL AND owner_user_id IS NOT NULL;
UPDATE kb_document SET permission_mode = 'inherit' WHERE permission_mode IS NULL OR permission_mode = '';

-- 2. kb_document_permission 表
CREATE TABLE IF NOT EXISTS kb_document_permission (
  id bigint NOT NULL AUTO_INCREMENT,
  document_id bigint DEFAULT NULL COMMENT '文档ID',
  space_id bigint DEFAULT NULL COMMENT '知识空间ID',
  permission_type varchar(30) DEFAULT '' COMMENT 'inherit/private/all/dept/role/user',
  target_id bigint DEFAULT NULL COMMENT '授权对象ID',
  can_view char(1) DEFAULT '1',
  can_download char(1) DEFAULT '1',
  can_ask char(1) DEFAULT '1',
  can_manage char(1) DEFAULT '0',
  create_by varchar(64) DEFAULT '',
  create_time datetime DEFAULT NULL,
  update_by varchar(64) DEFAULT '',
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_doc_id (document_id),
  KEY idx_space_id (space_id)
) ENGINE=InnoDB COMMENT='文档权限表';

-- 3. 空间权限类型字典补充 all
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (103, 0, '所有人', 'all', 'kb_space_permission_type', '', 'warning', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (35, '文档权限模式', 'kb_document_permission_mode', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(150, 1, '继承知识库', 'inherit', 'kb_document_permission_mode', '', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(151, 2, '仅自己可见', 'private', 'kb_document_permission_mode', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(152, 3, '所有人可见', 'all', 'kb_document_permission_mode', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(153, 4, '自定义', 'custom', 'kb_document_permission_mode', '', 'warning', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (36, '文档授权类型', 'kb_document_permission_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(160, 1, '继承', 'inherit', 'kb_document_permission_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(161, 2, '仅自己', 'private', 'kb_document_permission_type', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(162, 3, '所有人', 'all', 'kb_document_permission_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(163, 4, '部门', 'dept', 'kb_document_permission_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(164, 5, '角色', 'role', 'kb_document_permission_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(165, 6, '用户', 'user', 'kb_document_permission_type', '', 'info', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (37, '权限动作', 'kb_permission_action', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(170, 1, '可查看', 'view', 'kb_permission_action', '', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(171, 2, '可提问', 'ask', 'kb_permission_action', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(172, 3, '可上传', 'upload', 'kb_permission_action', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(173, 4, '可下载', 'download', 'kb_permission_action', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(174, 5, '可管理', 'manage', 'kb_permission_action', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (132, 3, '权限变更', 'permission_change', 'kb_audit_log_type', '', 'warning', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- 4. 权限相关接口菜单
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3110, '空间权限配置', 2107, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:space:permission', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3110);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3111, '文档权限配置', 2111, 5, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:permission', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3111);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3112, '权限检查', 2145, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:permission:check', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3112);

-- 5. 业务角色
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 10, '企业管理员', 'kb_admin', 3, '1', 1, 1, '0', '0', 'admin', sysdate(), '企业知识库全部管理权限'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key='kb_admin');

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 11, '知识库管理员', 'kb_library_admin', 4, '1', 1, 1, '0', '0', 'admin', sysdate(), '知识空间与文档管理'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key='kb_library_admin');

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 12, '知识维护人', 'kb_maintainer', 5, '1', 1, 1, '0', '0', 'admin', sysdate(), '上传维护文档与处理反馈'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key='kb_maintainer');

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
SELECT 13, '普通员工', 'kb_employee', 6, '1', 1, 1, '0', '0', 'admin', sysdate(), '搜索、问答、查看授权内容'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_key='kb_employee');

-- 企业管理员：全部知识库菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 10, menu_id FROM sys_menu WHERE menu_id >= 2000 AND menu_id < 3200
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=10 AND rm.menu_id=sys_menu.menu_id);

-- 知识库管理员
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 11, m.menu_id FROM sys_menu m WHERE m.menu_id IN (
  2000,2007,2001,2002,2108,2003,2124,2107,2111,2118,2110,2115,2127,2128,2129,2130,2131,
  3000,3001,3002,3003,3015,3016,3017,3018,3050,3051,3052,3055,3056,3057,3020,3021,
  3100,3102,3103,3104,3110,3111
) AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=11 AND rm.menu_id=m.menu_id);

-- 知识维护人
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 12, m.menu_id FROM sys_menu m WHERE m.menu_id IN (
  2000,2007,2001,2002,2108,2003,2124,2111,3015,3016,3017,3100,3111
) AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=12 AND rm.menu_id=m.menu_id);

-- 普通员工
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 13, m.menu_id FROM sys_menu m WHERE m.menu_id IN (
  2000,2007,2001,2002,2108,2003,2124,3100
) AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=13 AND rm.menu_id=m.menu_id);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id IN (3110,3111,3112)
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=sys_menu.menu_id);
