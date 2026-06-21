-- UTF-8 fixup for online DB (GBK migration scripts fail on utf8mb4 columns)
SET NAMES utf8mb4;
USE knowl_db;

-- phase2 dict
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (20, 'Dify同步状态', 'kb_dify_sync_status', '0', 'admin', sysdate(), '知识空间Dify同步状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(60, 1, '未同步', 'none', 'kb_dify_sync_status', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(61, 2, '已同步', 'success', 'kb_dify_sync_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(62, 3, '同步失败', 'failed', 'kb_dify_sync_status', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- phase4 dicts
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (30, '空间权限类型', 'kb_space_permission_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(100, 1, '部门', 'dept', 'kb_space_permission_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(101, 2, '角色', 'role', 'kb_space_permission_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(102, 3, '用户', 'user', 'kb_space_permission_type', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(103, 0, '所有人', 'all', 'kb_space_permission_type', '', 'warning', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (31, '问题来源类型', 'kb_issue_source_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(110, 1, 'AI回答反馈', 'feedback', 'kb_issue_source_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(111, 2, '搜索无结果', 'search_no_result', 'kb_issue_source_type', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(112, 3, '用户提交', 'user_submit', 'kb_issue_source_type', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(113, 4, '管理员创建', 'admin_create', 'kb_issue_source_type', '', 'success', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (32, '问题处理类型', 'kb_issue_handle_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(120, 1, '回复', 'reply', 'kb_issue_handle_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(121, 2, '转文档', 'to_document', 'kb_issue_handle_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(122, 3, '转FAQ', 'to_faq', 'kb_issue_handle_type', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(123, 4, '关闭', 'close', 'kb_issue_handle_type', '', 'warning', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- phase3 button perms
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3090, '手动备份', 2175, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:backupRecord:add', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3090);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3092, '存储查询', 2167, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:storage:query', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3092);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3093, '升级查询', 2177, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:upgrade:list', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3093);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3094, '授权编辑', 2171, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:license:edit', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3094);

-- more menu routes
UPDATE sys_menu SET menu_type = 'M', component = 'ParentView' WHERE menu_id = 2005;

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

-- AI engine rebrand
UPDATE sys_menu
SET menu_name = 'AI 引擎配置',
    path = 'aiEngine',
    component = 'kb/more/dify/index',
    remark = '内置 AI 引擎内网对接配置'
WHERE menu_id = 2158;

UPDATE kb_dify_config
SET remark = '请填写 AI 服务内网地址与 API Key 后启用'
WHERE remark LIKE '%Dify%' OR remark = '' OR remark IS NULL;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id IN (3090, 3092, 3093, 3094)
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=sys_menu.menu_id);
