-- Phase 4: Permission, search, feedback loop, real analytics for knowl_db
USE knowl_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS kb_issue_handle_record (
  id bigint NOT NULL AUTO_INCREMENT,
  issue_id bigint DEFAULT NULL,
  handle_type varchar(30) DEFAULT '',
  handle_content varchar(2000) DEFAULT '',
  handler_user_id bigint DEFAULT NULL,
  handler_name varchar(100) DEFAULT '',
  related_document_id bigint DEFAULT NULL,
  related_faq_id bigint DEFAULT NULL,
  create_time datetime DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_issue_id (issue_id)
) ENGINE=InnoDB COMMENT='issue handle record';

SET @db = DATABASE();
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_issue' AND COLUMN_NAME='related_faq_id')=0,
  'ALTER TABLE kb_issue ADD COLUMN related_faq_id bigint DEFAULT NULL AFTER related_document_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (30, '空间权限类型', 'kb_space_permission_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(100, 1, '部门', 'dept', 'kb_space_permission_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(101, 2, '角色', 'role', 'kb_space_permission_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(102, 3, '用户', 'user', 'kb_space_permission_type', '', 'info', 'Y', '0', 'admin', sysdate(), '')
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
(120, 1, '分配负责人', 'assign', 'kb_issue_handle_type', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(121, 2, '标记处理中', 'process', 'kb_issue_handle_type', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(122, 3, '关联文档', 'link_doc', 'kb_issue_handle_type', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(123, 4, '创建FAQ', 'create_faq', 'kb_issue_handle_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(124, 5, '标记已解决', 'resolve', 'kb_issue_handle_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(125, 6, '关闭问题', 'close', 'kb_issue_handle_type', '', 'info', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (33, '文档访问日志类型', 'kb_audit_log_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(130, 1, '文档查看', 'document_view', 'kb_audit_log_type', '', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(131, 2, '文档下载', 'document_download', 'kb_audit_log_type', '', 'success', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (34, '搜索类型', 'kb_search_type', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(140, 1, '全部', 'all', 'kb_search_type', '', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(141, 2, '文档', 'document', 'kb_search_type', '', 'info', 'N', '0', 'admin', sysdate(), ''),
(142, 3, 'FAQ', 'faq', 'kb_search_type', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(143, 4, '历史问答', 'chat', 'kb_search_type', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(144, 5, 'AI提问', 'ai', 'kb_search_type', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3100, '首页搜索', 2007, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:search:query', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3100);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3101, '数据分析查看', 2004, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:analysis:view', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3101);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3102, '反馈处理', 2003, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:feedback:handle', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3102);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3103, '文档发布', 2111, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:publish', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3103);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3104, 'AI问答发送', 2001, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:chat:send', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3104);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3105, '设置查看', 2005, 1, '', '', '', '', 1, 0, 'F', '0', '0', 'kb:setting:view', '#', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3105);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id FROM sys_menu m WHERE m.menu_id IN (3100,3101,3102,3103,3104,3105)
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=m.menu_id);
