-- Align kb chat tables with codegen mappers (feedback / references / sessions)
SET NAMES utf8mb4;
USE knowl_db;

SET @db = DATABASE();

-- kb_chat_message (idempotent)
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_message' AND COLUMN_NAME='create_by')=0,
  'ALTER TABLE kb_chat_message ADD COLUMN create_by varchar(64) DEFAULT '''' AFTER feedback_status', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_message' AND COLUMN_NAME='update_by')=0,
  'ALTER TABLE kb_chat_message ADD COLUMN update_by varchar(64) DEFAULT '''' AFTER create_time', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_message' AND COLUMN_NAME='update_time')=0,
  'ALTER TABLE kb_chat_message ADD COLUMN update_time datetime DEFAULT NULL AFTER update_by', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_message' AND COLUMN_NAME='remark')=0,
  'ALTER TABLE kb_chat_message ADD COLUMN remark varchar(500) DEFAULT NULL AFTER update_time', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- kb_chat_reference
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_reference' AND COLUMN_NAME='create_by')=0,
  'ALTER TABLE kb_chat_reference ADD COLUMN create_by varchar(64) DEFAULT '''' AFTER dify_segment_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_reference' AND COLUMN_NAME='update_by')=0,
  'ALTER TABLE kb_chat_reference ADD COLUMN update_by varchar(64) DEFAULT '''' AFTER create_time', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_reference' AND COLUMN_NAME='update_time')=0,
  'ALTER TABLE kb_chat_reference ADD COLUMN update_time datetime DEFAULT NULL AFTER update_by', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_chat_reference' AND COLUMN_NAME='remark')=0,
  'ALTER TABLE kb_chat_reference ADD COLUMN remark varchar(500) DEFAULT NULL AFTER update_time', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
