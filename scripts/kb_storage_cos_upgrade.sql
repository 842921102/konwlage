-- ÌÚÑ¶ÔÆ COS ´æ´¢ÅäÖÃ×Ö¶Î
SET NAMES utf8mb4;
USE knowl_db;

SET @db = DATABASE();

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_secret_id')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_secret_id varchar(200) DEFAULT '''' COMMENT ''ÌÚÑ¶ÔÆ SecretId'' AFTER minio_secret_key', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_secret_key')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_secret_key varchar(200) DEFAULT '''' COMMENT ''ÌÚÑ¶ÔÆ SecretKey'' AFTER cos_secret_id', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_region')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_region varchar(50) DEFAULT '''' COMMENT ''COS µØÓò'' AFTER cos_secret_key', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_bucket')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_bucket varchar(100) DEFAULT '''' COMMENT ''COS Bucket'' AFTER cos_region', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_storage_config' AND COLUMN_NAME='cos_path_prefix')=0,
  'ALTER TABLE kb_storage_config ADD COLUMN cos_path_prefix varchar(200) DEFAULT ''knowl/'' COMMENT ''COS ¶ÔÏóÂ·¾¶Ç°×º'' AFTER cos_bucket', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
