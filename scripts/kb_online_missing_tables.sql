-- 线上补缺失表（安全：仅 CREATE IF NOT EXISTS，不删数据）
-- 适用：已跑过 kb_tables.sql 但未跑 phase3/phase4 的环境
USE knowl_db;
SET NAMES utf8mb4;

-- 来自 kb_phase3_upgrade.sql
CREATE TABLE IF NOT EXISTS kb_storage_config (
  id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  storage_type varchar(30) DEFAULT 'local' COMMENT 'local/minio/cos',
  local_path varchar(500) DEFAULT '' COMMENT 'local path',
  minio_endpoint varchar(200) DEFAULT '' COMMENT 'minio endpoint',
  minio_bucket varchar(100) DEFAULT '' COMMENT 'bucket',
  minio_access_key varchar(200) DEFAULT '' COMMENT 'access key',
  minio_secret_key varchar(200) DEFAULT '' COMMENT 'secret key',
  max_file_size bigint DEFAULT 52428800 COMMENT 'max file size bytes',
  allow_file_types varchar(200) DEFAULT 'pdf,docx,txt,md' COMMENT 'allowed types',
  status char(1) DEFAULT '0' COMMENT '0=enabled 1=disabled',
  remark varchar(500) DEFAULT NULL,
  create_by varchar(64) DEFAULT '',
  create_time datetime DEFAULT NULL,
  update_by varchar(64) DEFAULT '',
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='file storage config';

INSERT INTO kb_storage_config (storage_type, local_path, max_file_size, allow_file_types, status, create_by, create_time)
SELECT 'local', '/upload', 52428800, 'pdf,docx,txt,md', '0', 'admin', NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM kb_storage_config LIMIT 1);

-- 来自 kb_phase4_upgrade.sql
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

-- COS 字段（若表刚创建则一并补齐，来自 kb_storage_cos_upgrade.sql）
SET @db = DATABASE();
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_secret_id')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_secret_id varchar(200) DEFAULT '''' COMMENT ''腾讯云 SecretId'' AFTER minio_secret_key', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_secret_key')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_secret_key varchar(200) DEFAULT '''' COMMENT ''腾讯云 SecretKey'' AFTER cos_secret_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_region')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_region varchar(50) DEFAULT '''' COMMENT ''COS 区域'' AFTER cos_secret_key', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_bucket')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_bucket varchar(100) DEFAULT '''' COMMENT ''COS Bucket'' AFTER cos_region', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_path_prefix')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_path_prefix varchar(200) DEFAULT ''knowl/'' COMMENT ''COS 对象路径前缀'' AFTER cos_bucket', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
