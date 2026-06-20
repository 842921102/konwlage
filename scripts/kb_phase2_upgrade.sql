-- Phase 2: Dify integration schema upgrade for knowl_db
USE knowl_db;
SET NAMES utf8mb4;

-- kb_space sync fields (ignore if already exist)
SET @db = DATABASE();
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_space' AND COLUMN_NAME='sync_status')=0,
  'ALTER TABLE kb_space ADD COLUMN sync_status varchar(30) DEFAULT ''none'' COMMENT ''Dify sync: none/success/failed'' AFTER dify_dataset_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_space' AND COLUMN_NAME='sync_error')=0,
  'ALTER TABLE kb_space ADD COLUMN sync_error varchar(500) DEFAULT '''' COMMENT ''sync error'' AFTER sync_status', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_space' AND COLUMN_NAME='sync_time')=0,
  'ALTER TABLE kb_space ADD COLUMN sync_time datetime DEFAULT NULL COMMENT ''last sync time'' AFTER sync_error', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- dict: Dify sync status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (20, 'Dify同步状态', 'kb_dify_sync_status', '0', 'admin', sysdate(), '知识空间Dify同步状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(60, 1, '未同步', 'none', 'kb_dify_sync_status', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(61, 2, '已同步', 'success', 'kb_dify_sync_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(62, 3, '同步失败', 'failed', 'kb_dify_sync_status', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- dict: document parse status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (22, '文档解析状态', 'kb_doc_parse_status', '0', 'admin', sysdate(), '文档Dify解析状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(69, 1, '待解析', 'pending', 'kb_doc_parse_status', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(70, 2, '解析中', 'parsing', 'kb_doc_parse_status', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(71, 3, '解析成功', 'success', 'kb_doc_parse_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(72, 4, '解析失败', 'failed', 'kb_doc_parse_status', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- dict: document publish status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (23, '文档发布状态', 'kb_doc_publish_status', '0', 'admin', sysdate(), '文档发布状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(73, 1, '草稿', 'draft', 'kb_doc_publish_status', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(74, 2, '待审核', 'pending', 'kb_doc_publish_status', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(75, 3, '已发布', 'published', 'kb_doc_publish_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(76, 4, '已停用', 'disabled', 'kb_doc_publish_status', '', 'danger', 'N', '0', 'admin', sysdate(), ''),
(77, 5, '已过期', 'expired', 'kb_doc_publish_status', '', 'danger', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- dict: chat feedback status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (21, '问答反馈状态', 'kb_chat_feedback_status', '0', 'admin', sysdate(), 'AI问答反馈状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(63, 1, '无反馈', 'none', 'kb_chat_feedback_status', '', 'info', 'Y', '0', 'admin', sysdate(), ''),
(64, 2, '有帮助', 'useful', 'kb_chat_feedback_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(65, 3, '没解决', 'not-solved', 'kb_chat_feedback_status', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
(66, 4, '回答错误', 'wrong', 'kb_chat_feedback_status', '', 'danger', 'N', '0', 'admin', sysdate(), ''),
(67, 5, '资料过期', 'outdated', 'kb_chat_feedback_status', '', 'danger', 'N', '0', 'admin', sysdate(), ''),
(68, 6, '建议补充', 'suggest', 'kb_chat_feedback_status', '', 'primary', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- dict: issue status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (24, '问题处理状态', 'kb_issue_status', '0', 'admin', sysdate(), '问题反馈处理状态')
ON DUPLICATE KEY UPDATE dict_name=VALUES(dict_name);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
(78, 1, '待处理', 'pending', 'kb_issue_status', '', 'warning', 'Y', '0', 'admin', sysdate(), ''),
(79, 2, '处理中', 'processing', 'kb_issue_status', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
(80, 3, '已解决', 'resolved', 'kb_issue_status', '', 'success', 'N', '0', 'admin', sysdate(), ''),
(81, 4, '已关闭', 'closed', 'kb_issue_status', '', 'info', 'N', '0', 'admin', sysdate(), '')
ON DUPLICATE KEY UPDATE dict_label=VALUES(dict_label);

-- menu: Dify config under more
UPDATE sys_menu SET component = 'kb/more/dify/index', path = 'difyConfig', menu_name = 'Dify配置'
WHERE menu_id = 2158 OR (component = 'kb/model/dify/index' AND menu_name LIKE '%Dify%');
