-- Menu restructure migration for knowl_db
SET NAMES utf8mb4;
USE knowl_db;

UPDATE sys_menu SET visible = '1', order_num = 50 WHERE menu_id = 1;
UPDATE sys_menu SET visible = '1', order_num = 51 WHERE menu_id = 2;
UPDATE sys_menu SET visible = '1', order_num = 52 WHERE menu_id = 3;
UPDATE sys_menu SET visible = '1', order_num = 53 WHERE menu_id = 4;

UPDATE sys_menu SET menu_name = 'AI 工作台', order_num = 2 WHERE menu_id = 2001;
UPDATE sys_menu SET menu_name = '组织权限', path = 'orgPermission', order_num = 9, icon = 'peoples' WHERE menu_id = 2008;
UPDATE sys_menu SET menu_name = '安全审计', path = 'audit', order_num = 10 WHERE menu_id = 2010;
UPDATE sys_menu SET menu_name = '模型配置', path = 'modelConfig', order_num = 11 WHERE menu_id = 2011;
UPDATE sys_menu SET menu_name = '系统运维', path = 'ops', order_num = 12, icon = 'server' WHERE menu_id = 2012;

UPDATE sys_menu SET status = '1', visible = '1' WHERE menu_id IN (2009, 2013, 2014);

UPDATE sys_menu SET menu_name = 'AI 问答' WHERE menu_id = 2103;
UPDATE sys_menu SET menu_name = 'FAQ 管理' WHERE menu_id = 2110;
UPDATE sys_menu SET parent_id = 2008, order_num = 8 WHERE menu_id = 2145;
UPDATE sys_menu SET parent_id = 2008, order_num = 9 WHERE menu_id = 2146;

INSERT INTO sys_menu VALUES('2180', '部门管理', '2008', '2', 'dept', 'system/dept/index', '', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 2, menu_name = '部门管理', component = 'system/dept/index', perms = 'system:dept:list';
INSERT INTO sys_menu VALUES('2181', '岗位管理', '2008', '3', 'post', 'system/post/index', '', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 3, menu_name = '岗位管理', component = 'system/post/index', perms = 'system:post:list';
INSERT INTO sys_menu VALUES('2182', '账号管理', '2008', '4', 'user', 'system/user/index', '', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 4, menu_name = '账号管理', component = 'system/user/index', perms = 'system:user:list';
INSERT INTO sys_menu VALUES('2183', '角色管理', '2008', '5', 'role', 'system/role/index', '', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 5, menu_name = '角色管理', component = 'system/role/index', perms = 'system:role:list';
INSERT INTO sys_menu VALUES('2184', '菜单权限', '2008', '6', 'menu', 'system/menu/index', '', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 6, menu_name = '菜单权限', component = 'system/menu/index', perms = 'system:menu:list';
INSERT INTO sys_menu VALUES('2185', '数据权限', '2008', '7', 'dataPermission', 'kb/org/dataPermission/index', '', '', 1, 0, 'C', '0', '0', '', 'dict', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2008, order_num = 7, menu_name = '数据权限', component = 'kb/org/dataPermission/index';

INSERT INTO sys_menu VALUES('2186', '操作日志', '2010', '1', 'operlog', 'monitor/operlog/index', '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2010, order_num = 1, menu_name = '操作日志', component = 'monitor/operlog/index', perms = 'monitor:operlog:list';
INSERT INTO sys_menu VALUES('2187', '登录日志', '2010', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2010, order_num = 2, menu_name = '登录日志', component = 'monitor/logininfor/index', perms = 'monitor:logininfor:list';
UPDATE sys_menu SET order_num = 3 WHERE menu_id = 2152;
UPDATE sys_menu SET order_num = 4 WHERE menu_id = 2153;
UPDATE sys_menu SET order_num = 5 WHERE menu_id = 2154;
UPDATE sys_menu SET order_num = 6 WHERE menu_id = 2155;
UPDATE sys_menu SET menu_name = '异常行为记录', path = 'abnormal', order_num = 7 WHERE menu_id = 2156;

UPDATE sys_menu SET order_num = 1 WHERE menu_id = 2158;
UPDATE sys_menu SET order_num = 2 WHERE menu_id = 2157;
UPDATE sys_menu SET order_num = 3 WHERE menu_id = 2159;
UPDATE sys_menu SET menu_name = '外部 API', order_num = 4 WHERE menu_id = 2160;
UPDATE sys_menu SET menu_name = 'Dify 配置', order_num = 5 WHERE menu_id = 2164;
UPDATE sys_menu SET order_num = 6 WHERE menu_id = 2161;
UPDATE sys_menu SET order_num = 7 WHERE menu_id = 2162;
UPDATE sys_menu SET order_num = 8 WHERE menu_id = 2163;

UPDATE sys_menu SET parent_id = 2012, order_num = 1 WHERE menu_id = 2165;
UPDATE sys_menu SET parent_id = 2012, order_num = 2 WHERE menu_id = 2166;
UPDATE sys_menu SET parent_id = 2012, order_num = 3 WHERE menu_id = 2167;
UPDATE sys_menu SET parent_id = 2012, order_num = 4 WHERE menu_id = 2168;
INSERT INTO sys_menu VALUES('2188', '系统参数', '2012', '5', 'config', 'system/config/index', '', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2012, order_num = 5, menu_name = '系统参数', component = 'system/config/index', perms = 'system:config:list';
INSERT INTO sys_menu VALUES('2189', '字典配置', '2012', '6', 'dict', 'system/dict/index', '', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', sysdate(), '', null, '')
ON DUPLICATE KEY UPDATE parent_id = 2012, order_num = 6, menu_name = '字典配置', component = 'system/dict/index', perms = 'system:dict:list';
UPDATE sys_menu SET parent_id = 2012, order_num = 7 WHERE menu_id = 2171;
UPDATE sys_menu SET parent_id = 2012, order_num = 8, menu_name = 'License 管理' WHERE menu_id = 2172;
UPDATE sys_menu SET parent_id = 2012, order_num = 9 WHERE menu_id = 2173;
UPDATE sys_menu SET parent_id = 2012, order_num = 10 WHERE menu_id = 2174;
UPDATE sys_menu SET parent_id = 2012, order_num = 11 WHERE menu_id = 2175;
UPDATE sys_menu SET parent_id = 2012, order_num = 12 WHERE menu_id = 2176;
UPDATE sys_menu SET parent_id = 2012, order_num = 13 WHERE menu_id = 2177;
UPDATE sys_menu SET parent_id = 2012, order_num = 14 WHERE menu_id = 2178;
UPDATE sys_menu SET parent_id = 2012, order_num = 15 WHERE menu_id = 2179;

UPDATE sys_menu SET menu_name = '异常行为查询' WHERE menu_id = 3085;
UPDATE sys_menu SET menu_name = '异常行为新增' WHERE menu_id = 3086;
UPDATE sys_menu SET menu_name = '异常行为修改' WHERE menu_id = 3087;
UPDATE sys_menu SET menu_name = '异常行为删除' WHERE menu_id = 3088;
UPDATE sys_menu SET menu_name = '异常行为导出' WHERE menu_id = 3089;
