-- Phase 1 MVP menus for knowl_db
SET NAMES utf8mb4;

-- RuoYi native menus: keep system/monitor/tool visible for super admin (menu_id=1 is 系统管理, not dashboard)
update sys_menu set visible = '1', status = '0', order_num = 90 where menu_id = 1;
update sys_menu set visible = '1', status = '0', order_num = 91 where menu_id = 2;
update sys_menu set visible = '1', status = '0', order_num = 92 where menu_id = 3;
update sys_menu set visible = '0', status = '1' where menu_id = 4;
delete from sys_role_menu where menu_id = 4;
delete from sys_menu where menu_id = 4;
update sys_menu set visible = '1', status = '0' where menu_id between 100 and 117;

delete from sys_menu where menu_id >= 2000 and menu_id < 3090;

insert into sys_menu values('2000', '知识库门户', '0', '1', 'kb', 'KbPortalLayout', '', '', 1, 0, 'M', '1', '0', '', 'guide', 'admin', sysdate(), '', null, '');

-- Top level pages: /kb/home /kb/chat /kb/knowledge /kb/feedback /kb/analysis /kb/more
insert into sys_menu values('2007', '首页', '2000', '1', 'home', 'kb/home/index', '', '', 1, 0, 'C', '1', '0', '', 'dashboard', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2001', 'AI 问答', '2000', '2', 'chat', 'kb/chat/index', '', '', 1, 0, 'C', '1', '0', '', 'message', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2002', '知识库', '2000', '3', 'knowledge', 'ParentView', '', '', 1, 0, 'M', '1', '0', '', 'documentation', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2108', '知识库首页', '2002', '1', 'index', 'kb/knowledge/index', '', '', 1, 0, 'C', '1', '0', '', 'guide', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2003', '问题反馈', '2000', '4', 'feedback', 'ParentView', '', '', 1, 0, 'M', '1', '0', '', 'form', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2124', '反馈首页', '2003', '1', 'index', 'kb/feedback/index', '', '', 1, 0, 'C', '1', '0', '', 'guide', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2004', '数据分析', '2000', '5', 'analysis', 'kb/analysis/index', '', '', 1, 0, 'C', '1', '0', '', 'chart', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2005', '更多', '2000', '6', 'more', 'ParentView', '', '', 1, 0, 'M', '1', '0', '', 'more', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2189', '更多首页', '2005', '0', 'index', 'kb/more/index', '', '', 1, 0, 'C', '1', '0', '', 'more', 'admin', sysdate(), '', null, '');

-- Knowledge sub pages
insert into sys_menu values('2107', '知识空间', '2002', '1', 'space', 'kb/knowledge/space/index', '', '', 1, 0, 'C', '1', '0', 'kb:space:list', 'tree-table', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2111', '文档管理', '2002', '2', 'document', 'kb/knowledge/document/index', '', '', 1, 0, 'C', '1', '0', 'kb:document:list', 'documentation', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2118', '文档审核', '2002', '3', 'audit', 'kb/knowledge/audit/index', '', '', 1, 0, 'C', '1', '0', 'kb:document:edit', 'edit', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2110', 'FAQ 管理', '2002', '4', 'faq', 'kb/knowledge/faq/index', '', '', 1, 0, 'C', '1', '0', 'kb:faq:list', 'question', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2115', '标签分类', '2002', '5', 'tag', 'kb/knowledge/tag/index', '', '', 1, 0, 'C', '1', '0', 'kb:documentTag:list', 'price-tag', 'admin', sysdate(), '', null, '');

-- Feedback sub pages
insert into sys_menu values('2127', '反馈列表', '2003', '1', 'issue', 'kb/feedback/issue/index', '', '', 1, 0, 'C', '1', '0', 'kb:issue:list', 'bug', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2128', '待处理', '2003', '2', 'pendingIssue', 'kb/feedback/pending/index', '', '', 1, 0, 'C', '1', '0', 'kb:issue:list', 'time', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2129', '处理中', '2003', '3', 'processing', 'kb/feedback/processing/index', '', '', 1, 0, 'C', '1', '0', 'kb:issue:list', 'loading', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2130', '已解决', '2003', '4', 'resolved', 'kb/feedback/resolved/index', '', '', 1, 0, 'C', '1', '0', 'kb:issue:list', 'checkbox', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2131', '已关闭', '2003', '5', 'closed', 'kb/feedback/closed/index', '', '', 1, 0, 'C', '1', '0', 'kb:issue:list', 'switch-button', 'admin', sysdate(), '', null, '');

-- More sub pages
insert into sys_menu values('2165', '企业信息', '2005', '1', 'enterprise', 'kb/system/enterprise/index', '', '', 1, 0, 'C', '1', '0', 'kb:enterprise:query', 'office-building', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2166', '系统外观', '2005', '2', 'appearance', 'kb/system/appearance/index', '', '', 1, 0, 'C', '1', '0', '', 'theme', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2167', '文件存储', '2005', '3', 'storage', 'kb/system/storage/index', '', '', 1, 0, 'C', '1', '0', '', 'folder', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2138', '成员管理', '2005', '4', 'member', 'system/user/index', '', '', 1, 0, 'C', '1', '0', 'system:user:list', 'peoples', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2183', '角色权限', '2005', '5', 'role', 'system/role/index', '', '', 1, 0, 'C', '1', '0', 'system:role:list', 'peoples', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2145', '空间权限', '2005', '6', 'permSpace', 'kb/space/permission/index', '', '', 1, 0, 'C', '1', '0', 'kb:spacePermission:list', 'lock', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2186', '操作日志', '2005', '7', 'operlog', 'monitor/operlog/index', '', '', 1, 0, 'C', '1', '0', 'monitor:operlog:list', 'form', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2152', '访问日志', '2005', '8', 'docView', 'kb/audit/docView/index', '', '', 1, 0, 'C', '1', '0', '', 'eye', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2157', '模型配置', '2005', '9', 'modelConfig', 'kb/model/config/index', '', '', 1, 0, 'C', '1', '0', 'kb:modelConfig:list', 'component', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2158', 'AI 引擎配置', '2005', '10', 'aiEngine', 'kb/more/dify/index', '', '', 1, 0, 'C', '1', '0', 'kb:difyConfig:list', 'cpu', 'admin', sysdate(), '', null, '内置 AI 引擎内网对接');
insert into sys_menu values('2159', '脱敏配置', '2005', '11', 'masking', 'kb/model/masking/index', '', '', 1, 0, 'C', '1', '0', '', 'eye-open', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2171', '授权信息', '2005', '12', 'licenseInfo', 'kb/license/info/index', '', '', 1, 0, 'C', '1', '0', 'kb:license:list', 'validCode', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2172', '机器码', '2005', '13', 'machine', 'kb/license/info/index', '', '', 1, 0, 'C', '1', '0', 'kb:license:list', 'cpu', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2175', '备份恢复', '2005', '14', 'backup', 'kb/ops/backup/index', '', '', 1, 0, 'C', '1', '0', 'kb:backupRecord:list', 'download', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2176', '版本信息', '2005', '15', 'version', 'kb/system/enterprise/index', '', '', 1, 0, 'C', '1', '0', '', 'guide', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2177', '升级记录', '2005', '16', 'upgrade', 'kb/ops/backup/index', '', '', 1, 0, 'C', '1', '0', '', 'upload', 'admin', sysdate(), '', null, '');

insert into sys_menu values('2190', '高级配置', '2005', '17', 'admin', null, '', '', 1, 0, 'M', '1', '0', '', 'system', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2191', '用户管理', '2190', '1', 'user', 'system/user/index', '', '', 1, 0, 'C', '1', '0', 'system:user:list', 'user', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2192', '菜单管理', '2190', '2', 'menu', 'system/menu/index', '', '', 1, 0, 'C', '1', '0', 'system:menu:list', 'tree-table', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2193', '部门管理', '2190', '3', 'dept', 'system/dept/index', '', '', 1, 0, 'C', '1', '0', 'system:dept:list', 'tree', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2194', '岗位管理', '2190', '4', 'post', 'system/post/index', '', '', 1, 0, 'C', '1', '0', 'system:post:list', 'post', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2195', '字典管理', '2190', '5', 'dict', 'system/dict/index', '', '', 1, 0, 'C', '1', '0', 'system:dict:list', 'dict', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2188', '参数设置', '2190', '6', 'config', 'system/config/index', '', '', 1, 0, 'C', '1', '0', 'system:config:list', 'edit', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2197', '登录日志', '2190', '7', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '1', '0', 'monitor:logininfor:list', 'logininfor', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2198', '在线用户', '2190', '8', 'online', 'monitor/online/index', '', '', 1, 0, 'C', '1', '0', 'monitor:online:list', 'online', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2199', '定时任务', '2190', '9', 'job', 'monitor/job/index', '', '', 1, 0, 'C', '1', '0', 'monitor:job:list', 'job', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2200', '数据监控', '2190', '10', 'druid', 'monitor/druid/index', '', '', 1, 0, 'C', '1', '0', 'monitor:druid:list', 'druid', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2201', '服务监控', '2190', '11', 'server', 'monitor/server/index', '', '', 1, 0, 'C', '1', '0', 'monitor:server:list', 'server', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2202', '缓存监控', '2190', '12', 'cache', 'monitor/cache/index', '', '', 1, 0, 'C', '1', '0', 'monitor:cache:list', 'redis', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2203', '表单构建', '2190', '13', 'build', 'tool/build/index', '', '', 1, 0, 'C', '1', '0', 'tool:build:list', 'build', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2204', '代码生成', '2190', '14', 'gen', 'tool/gen/index', '', '', 1, 0, 'C', '1', '0', 'tool:gen:list', 'code', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2205', '系统接口', '2190', '15', 'swagger', 'tool/swagger/index', '', '', 1, 0, 'C', '1', '0', 'tool:swagger:list', 'swagger', 'admin', sysdate(), '', null, '');

-- Button perms (unchanged core)
insert into sys_menu values('3000', '空间查询', '2107', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:space:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3001', '空间新增', '2107', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:space:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3002', '空间修改', '2107', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:space:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3003', '空间删除', '2107', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:space:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3015', '文档查询', '2111', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3016', '文档新增', '2111', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3017', '文档修改', '2111', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3018', '文档删除', '2111', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:document:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3050', '反馈查询', '2127', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:issue:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3051', '反馈新增', '2127', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:issue:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3052', '反馈修改', '2127', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:issue:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3055', 'FAQ查询', '2110', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:faq:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3056', 'FAQ新增', '2110', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:faq:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3057', 'FAQ修改', '2110', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:faq:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3020', '标签查询', '2115', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:documentTag:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3021', '标签新增', '2115', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:documentTag:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3085', '企业查询', '2165', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:enterprise:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3086', '企业修改', '2165', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'kb:enterprise:edit', '#', 'admin', sysdate(), '', null, '');

delete from sys_role_menu where role_id = 1 and menu_id >= 2000 and menu_id < 3090;
insert into sys_role_menu (role_id, menu_id) select 1, menu_id from sys_menu where menu_id >= 2000 and menu_id < 3090;

-- Grant admin role RuoYi system menus
insert into sys_role_menu (role_id, menu_id)
select 1, menu_id from sys_menu where menu_id between 1 and 117
and not exists (select 1 from sys_role_menu rm where rm.role_id = 1 and rm.menu_id = sys_menu.menu_id);
insert into sys_role_menu (role_id, menu_id)
select 1, menu_id from sys_menu where menu_id between 1000 and 1060
and not exists (select 1 from sys_role_menu rm where rm.role_id = 1 and rm.menu_id = sys_menu.menu_id);
