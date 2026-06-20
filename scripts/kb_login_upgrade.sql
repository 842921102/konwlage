-- Login & social bind upgrade for knowl_db
USE knowl_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS kb_user_social_bind (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint DEFAULT NULL COMMENT 'RuoYi user id',
  provider varchar(30) DEFAULT '' COMMENT 'dingtalk/wecom/wechat',
  open_id varchar(128) DEFAULT '',
  union_id varchar(128) DEFAULT '',
  external_user_id varchar(128) DEFAULT '',
  external_union_id varchar(128) DEFAULT '',
  nickname varchar(100) DEFAULT '',
  avatar varchar(500) DEFAULT '',
  mobile varchar(30) DEFAULT '',
  email varchar(100) DEFAULT '',
  bind_status varchar(30) DEFAULT 'bound' COMMENT 'bound/unbound/disabled',
  last_login_time datetime DEFAULT NULL,
  create_by varchar(64) DEFAULT '',
  create_time datetime DEFAULT NULL,
  update_by varchar(64) DEFAULT '',
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_provider_open (provider, open_id),
  KEY idx_user_id (user_id),
  KEY idx_mobile (mobile)
) ENGINE=InnoDB COMMENT='third-party account bind';

CREATE TABLE IF NOT EXISTS kb_login_config (
  id bigint NOT NULL AUTO_INCREMENT,
  provider varchar(30) DEFAULT '' COMMENT 'password/dingtalk/wecom/wechat',
  enabled char(1) DEFAULT '0',
  client_id varchar(200) DEFAULT '',
  client_secret varchar(500) DEFAULT '',
  corp_id varchar(200) DEFAULT '',
  agent_id varchar(200) DEFAULT '',
  redirect_uri varchar(500) DEFAULT '',
  scope varchar(200) DEFAULT '',
  bind_mode varchar(30) DEFAULT 'mobile_auto' COMMENT 'mobile_auto/manual_bind/apply_join',
  is_admin_login char(1) DEFAULT '0',
  is_employee_login char(1) DEFAULT '1',
  remark varchar(500) DEFAULT '',
  create_by varchar(64) DEFAULT '',
  create_time datetime DEFAULT NULL,
  update_by varchar(64) DEFAULT '',
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_provider (provider)
) ENGINE=InnoDB COMMENT='login provider config';

CREATE TABLE IF NOT EXISTS kb_social_bind_apply (
  id bigint NOT NULL AUTO_INCREMENT,
  provider varchar(30) DEFAULT '',
  open_id varchar(128) DEFAULT '',
  nickname varchar(100) DEFAULT '',
  mobile varchar(30) DEFAULT '',
  dept_name varchar(100) DEFAULT '',
  apply_reason varchar(500) DEFAULT '',
  status varchar(30) DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  create_time datetime DEFAULT NULL,
  update_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='social bind apply (reserved)';

INSERT INTO kb_login_config (provider, enabled, bind_mode, is_admin_login, is_employee_login, remark, create_by, create_time)
VALUES
('password', '1', 'manual_bind', '1', '0', 'admin password login', 'admin', sysdate()),
('dingtalk', '1', 'mobile_auto', '0', '1', 'mock enabled phase1', 'admin', sysdate()),
('wecom', '1', 'mobile_auto', '0', '1', 'mock enabled phase1', 'admin', sysdate()),
('wechat', '1', 'manual_bind', '0', '1', 'wechat open platform qr login', 'admin', sysdate())
ON DUPLICATE KEY UPDATE enabled=VALUES(enabled);

UPDATE kb_login_config SET scope = 'snsapi_base' WHERE provider = 'wecom' AND (scope IS NULL OR scope = '');
UPDATE kb_login_config SET scope = 'snsapi_login', bind_mode = IF(bind_mode IS NULL OR bind_mode = '', 'manual_bind', bind_mode)
  WHERE provider = 'wechat' AND (scope IS NULL OR scope = '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT 3120, '\u767b\u5f55\u914d\u7f6e', 2005, 18, 'loginConfig', 'kb/more/loginConfig/index', '', '', 1, 0, 'C', '0', '0', 'kb:loginConfig:list', 'logininfor', 'admin', sysdate(), ''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3120);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time)
SELECT 3121, 'Login config edit', 3120, 1, '', '', 1, 0, 'F', '0', '0', 'kb:loginConfig:edit', '#', 'admin', sysdate()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=3121);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id IN (3120, 3121)
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=sys_menu.menu_id);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 10, menu_id FROM sys_menu WHERE menu_id IN (3120, 3121)
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id=10 AND rm.menu_id=sys_menu.menu_id);

UPDATE sys_user SET phonenumber = '15888888888' WHERE user_name = 'admin' AND (phonenumber IS NULL OR phonenumber = '');
