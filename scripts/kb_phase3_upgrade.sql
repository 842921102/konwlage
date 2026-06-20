-- Phase 3: Private deployment schema upgrade for knowl_db
USE knowl_db;
SET NAMES utf8mb4;

SET @db = DATABASE();

-- kb_enterprise appearance fields
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='login_title')=0,
  'ALTER TABLE kb_enterprise ADD COLUMN login_title varchar(100) DEFAULT '''' COMMENT ''login page title'' AFTER system_name', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='copyright_info')=0,
  'ALTER TABLE kb_enterprise ADD COLUMN copyright_info varchar(200) DEFAULT '''' COMMENT ''copyright'' AFTER login_title', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='login_bg_url')=0,
  'ALTER TABLE kb_enterprise ADD COLUMN login_bg_url varchar(500) DEFAULT '''' COMMENT ''login bg'' AFTER copyright_info', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='theme_color')=0,
  'ALTER TABLE kb_enterprise ADD COLUMN theme_color varchar(20) DEFAULT ''#2563EB'' COMMENT ''theme color'' AFTER login_bg_url', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='kb_enterprise' AND COLUMN_NAME='home_desc')=0,
  'ALTER TABLE kb_enterprise ADD COLUMN home_desc varchar(500) DEFAULT '''' COMMENT ''home description'' AFTER theme_color', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- kb_storage_config
CREATE TABLE IF NOT EXISTS kb_storage_config (
  id bigint NOT NULL AUTO_INCREMENT COMMENT 'primary key',
  storage_type varchar(30) DEFAULT 'local' COMMENT 'local/minio',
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
SELECT 'local', '/upload', 52428800, 'pdf,docx,txt,md', '0', 'admin', sysdate()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM kb_storage_config LIMIT 1);

-- kb_version_info
CREATE TABLE IF NOT EXISTS kb_version_info (
  id bigint NOT NULL AUTO_INCREMENT,
  product_name varchar(100) DEFAULT 'Enterprise Private AI Knowledge Base',
  current_version varchar(50) DEFAULT 'v1.0.0',
  build_no varchar(50) DEFAULT '2025061801',
  release_date datetime DEFAULT NULL,
  deployment_type varchar(30) DEFAULT 'cloud_private',
  java_version varchar(50) DEFAULT '',
  db_version varchar(50) DEFAULT 'knowl_db',
  dify_version varchar(50) DEFAULT '',
  remark varchar(500) DEFAULT NULL,
  create_time datetime DEFAULT NULL,
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='version info';

INSERT INTO kb_version_info (product_name, current_version, build_no, release_date, deployment_type, java_version, db_version, dify_version, create_time)
SELECT 'Enterprise Private AI Knowledge Base', 'v1.0.0', '2025061801', sysdate(), 'cloud_private', '17', 'knowl_db', '', sysdate()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM kb_version_info LIMIT 1);

-- kb_upgrade_record
CREATE TABLE IF NOT EXISTS kb_upgrade_record (
  id bigint NOT NULL AUTO_INCREMENT,
  from_version varchar(50) DEFAULT '',
  to_version varchar(50) DEFAULT '',
  upgrade_type varchar(30) DEFAULT 'manual' COMMENT 'manual/offline/online',
  package_name varchar(200) DEFAULT '',
  package_path varchar(500) DEFAULT '',
  backup_path varchar(500) DEFAULT '',
  upgrade_status varchar(30) DEFAULT 'pending' COMMENT 'pending/running/success/failed/rollback',
  fail_reason varchar(500) DEFAULT '',
  operator varchar(64) DEFAULT '',
  start_time datetime DEFAULT NULL,
  finish_time datetime DEFAULT NULL,
  create_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='upgrade record';

-- kb_schema_version
CREATE TABLE IF NOT EXISTS kb_schema_version (
  id bigint NOT NULL AUTO_INCREMENT,
  version_no varchar(50) DEFAULT '',
  script_name varchar(200) DEFAULT '',
  execute_status varchar(30) DEFAULT 'success' COMMENT 'success/failed',
  execute_time datetime DEFAULT NULL,
  error_message varchar(500) DEFAULT '',
  remark varchar(500) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='schema migration log';

INSERT INTO kb_schema_version (version_no, script_name, execute_status, execute_time, remark)
SELECT 'v1.0.0', 'kb_phase3_upgrade.sql', 'success', sysdate(), 'phase 3 init'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM kb_schema_version WHERE script_name='kb_phase3_upgrade.sql');

-- menu: point to kb/more/* pages
UPDATE sys_menu SET component='kb/more/enterprise/index', path='enterprise' WHERE menu_id=2165;
UPDATE sys_menu SET component='kb/more/appearance/index', path='appearance' WHERE menu_id=2166;
UPDATE sys_menu SET component='kb/more/storage/index', path='storage' WHERE menu_id=2167;
UPDATE sys_menu SET component='kb/more/dify/index', path='difyConfig' WHERE menu_id=2158;
UPDATE sys_menu SET component='kb/more/license/index', path='licenseInfo' WHERE menu_id=2171;
UPDATE sys_menu SET component='kb/more/machine/index', path='machine' WHERE menu_id=2172;
UPDATE sys_menu SET component='kb/more/backup/index', path='backup' WHERE menu_id=2175;
UPDATE sys_menu SET component='kb/more/version/index', path='version' WHERE menu_id=2176;
UPDATE sys_menu SET component='kb/more/upgrade/index', path='upgrade' WHERE menu_id=2177;

-- backup button perms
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
