-- Restore "更多" submenu under menu_id=2005 (kb_menu_migrate.sql moves them to 2008/2010/2012)
SET NAMES utf8mb4;
USE knowl_db;

UPDATE sys_menu SET status = '1', visible = '0' WHERE menu_id IN (2008, 2010, 2012, 2009, 2013, 2014);

UPDATE sys_menu SET parent_id = 2005, order_num = 1, path = 'enterprise', component = 'kb/more/enterprise/index', menu_type = 'C', visible = '1', status = '0', menu_name = '企业信息' WHERE menu_id = 2165;
UPDATE sys_menu SET parent_id = 2005, order_num = 2, path = 'appearance', component = 'kb/more/appearance/index', menu_type = 'C', visible = '1', status = '0', menu_name = '系统外观' WHERE menu_id = 2166;
UPDATE sys_menu SET parent_id = 2005, order_num = 3, path = 'storage', component = 'kb/more/storage/index', menu_type = 'C', visible = '1', status = '0', menu_name = '文件存储' WHERE menu_id = 2167;
UPDATE sys_menu SET parent_id = 2005, order_num = 4, path = 'member', component = 'system/user/index', menu_type = 'C', visible = '1', status = '0', menu_name = '成员管理' WHERE menu_id = 2138;
UPDATE sys_menu SET parent_id = 2005, order_num = 5, path = 'role', component = 'system/role/index', menu_type = 'C', visible = '1', status = '0', menu_name = '角色权限' WHERE menu_id = 2183;
UPDATE sys_menu SET parent_id = 2005, order_num = 6, path = 'permSpace', component = 'kb/space/permission/index', menu_type = 'C', visible = '1', status = '0', menu_name = '空间权限' WHERE menu_id = 2145;
UPDATE sys_menu SET parent_id = 2005, order_num = 7, path = 'operlog', component = 'monitor/operlog/index', menu_type = 'C', visible = '1', status = '0', menu_name = '操作日志' WHERE menu_id = 2186;
UPDATE sys_menu SET parent_id = 2005, order_num = 8, path = 'docView', component = 'kb/audit/docView/index', menu_type = 'C', visible = '1', status = '0', menu_name = '访问日志' WHERE menu_id = 2152;
UPDATE sys_menu SET parent_id = 2005, order_num = 9, path = 'modelConfig', component = 'kb/model/config/index', menu_type = 'C', visible = '1', status = '0', menu_name = '模型配置' WHERE menu_id = 2157;
UPDATE sys_menu SET parent_id = 2005, order_num = 10, path = 'aiEngine', component = 'kb/more/dify/index', menu_type = 'C', visible = '1', status = '0', menu_name = 'AI 引擎配置' WHERE menu_id = 2158;
UPDATE sys_menu SET parent_id = 2005, order_num = 11, path = 'masking', component = 'kb/model/masking/index', menu_type = 'C', visible = '1', status = '0', menu_name = '脱敏配置' WHERE menu_id = 2159;
UPDATE sys_menu SET parent_id = 2005, order_num = 12, path = 'licenseInfo', component = 'kb/more/license/index', menu_type = 'C', visible = '1', status = '0', menu_name = '授权信息' WHERE menu_id = 2171;
UPDATE sys_menu SET parent_id = 2005, order_num = 13, path = 'machine', component = 'kb/more/machine/index', menu_type = 'C', visible = '1', status = '0', menu_name = '机器码' WHERE menu_id = 2172;
UPDATE sys_menu SET parent_id = 2005, order_num = 14, path = 'backup', component = 'kb/more/backup/index', menu_type = 'C', visible = '1', status = '0', menu_name = '备份恢复' WHERE menu_id = 2175;
UPDATE sys_menu SET parent_id = 2005, order_num = 15, path = 'version', component = 'kb/more/version/index', menu_type = 'C', visible = '1', status = '0', menu_name = '版本信息' WHERE menu_id = 2176;
UPDATE sys_menu SET parent_id = 2005, order_num = 16, path = 'upgrade', component = 'kb/more/upgrade/index', menu_type = 'C', visible = '1', status = '0', menu_name = '升级记录' WHERE menu_id = 2177;
UPDATE sys_menu SET parent_id = 2005, order_num = 0, path = 'index', component = 'kb/more/index', menu_type = 'C', visible = '1', status = '0', menu_name = '更多首页' WHERE menu_id = 2189;
UPDATE sys_menu SET parent_id = 2005, order_num = 17, path = 'admin', component = 'ParentView', menu_type = 'M', visible = '1', status = '0', menu_name = '高级配置' WHERE menu_id = 2190;
UPDATE sys_menu SET parent_id = 2005, order_num = 18, path = 'loginConfig', component = 'kb/more/loginConfig/index', menu_type = 'C', visible = '1', status = '0', menu_name = '登录配置' WHERE menu_id = 3120;
UPDATE sys_menu SET parent_id = 2190, order_num = 6, path = 'config', component = 'system/config/index', menu_type = 'C', visible = '1', status = '0', menu_name = '参数设置' WHERE menu_id = 2188;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, m.menu_id FROM sys_menu m
WHERE m.menu_id >= 2000 AND m.status = '0'
AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = 1 AND rm.menu_id = m.menu_id);
