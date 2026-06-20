-- kb business tables
drop table if exists kb_enterprise;
create table kb_enterprise (
  id bigint not null auto_increment comment '主键',
  enterprise_name varchar(100) default '' comment '企业名称',
  credit_code varchar(50) default '' comment '统一社会信用代码',
  contact_name varchar(50) default '' comment '联系人',
  contact_phone varchar(30) default '' comment '联系电话',
  logo_url varchar(500) default '' comment '企业Logo',
  system_name varchar(100) default '' comment '系统名称',
  deployment_type varchar(30) default 'private' comment '部署类型',
  status char(1) default '0' comment '状态',
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='企业信息表';

drop table if exists kb_space;
create table kb_space (
  id bigint not null auto_increment,
  space_name varchar(100) default '',
  space_code varchar(100) default '',
  space_desc varchar(500) default '',
  category_id bigint default null,
  owner_user_id bigint default null,
  visible_scope varchar(30) default 'all',
  dify_dataset_id varchar(100) default '',
  status char(1) default '0',
  sort_order int default 0,
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='知识空间表';

drop table if exists kb_category;
create table kb_category (
  id bigint not null auto_increment,
  parent_id bigint default 0,
  category_name varchar(100) default '',
  category_code varchar(100) default '',
  sort_order int default 0,
  status char(1) default '0',
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='知识分类表';

drop table if exists kb_space_permission;
create table kb_space_permission (
  id bigint not null auto_increment,
  space_id bigint default null,
  permission_type varchar(30) default '',
  target_id bigint default null,
  can_view char(1) default '1',
  can_ask char(1) default '1',
  can_upload char(1) default '0',
  can_manage char(1) default '0',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='空间权限表';

drop table if exists kb_document;
create table kb_document (
  id bigint not null auto_increment,
  space_id bigint default null,
  category_id bigint default null,
  doc_name varchar(200) default '',
  doc_type varchar(30) default '',
  file_url varchar(500) default '',
  file_size bigint default 0,
  file_hash varchar(100) default '',
  version_no varchar(50) default '1.0',
  owner_user_id bigint default null,
  tags varchar(500) default '',
  effective_time datetime default null,
  expire_time datetime default null,
  dify_document_id varchar(100) default '',
  parse_status varchar(30) default 'pending',
  publish_status varchar(30) default 'draft',
  fail_reason varchar(500) default '',
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='文档表';

drop table if exists kb_document_version;
create table kb_document_version (
  id bigint not null auto_increment,
  document_id bigint default null,
  version_no varchar(50) default '',
  doc_name varchar(200) default '',
  file_url varchar(500) default '',
  file_size bigint default 0,
  change_desc varchar(500) default '',
  is_current char(1) default '1',
  create_by varchar(64) default '',
  create_time datetime default null,
  primary key (id)
) engine=innodb comment='文档版本表';

drop table if exists kb_document_tag;
create table kb_document_tag (
  id bigint not null auto_increment,
  tag_name varchar(100) default '',
  tag_code varchar(100) default '',
  color varchar(30) default '',
  sort_order int default 0,
  status char(1) default '0',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='文档标签表';

drop table if exists kb_parse_task;
create table kb_parse_task (
  id bigint not null auto_increment,
  document_id bigint default null,
  space_id bigint default null,
  task_status varchar(30) default 'pending',
  progress int default 0,
  dify_task_id varchar(100) default '',
  fail_reason varchar(500) default '',
  start_time datetime default null,
  finish_time datetime default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='文档解析任务表';

drop table if exists kb_publish_record;
create table kb_publish_record (
  id bigint not null auto_increment,
  document_id bigint default null,
  space_id bigint default null,
  publish_status varchar(30) default 'pending',
  audit_user_id bigint default null,
  audit_comment varchar(500) default '',
  publish_time datetime default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='知识发布记录表';

drop table if exists kb_chat_session;
create table kb_chat_session (
  id bigint not null auto_increment,
  session_title varchar(200) default '',
  space_id bigint default null,
  user_id bigint default null,
  dify_conversation_id varchar(100) default '',
  message_count int default 0,
  last_message_time datetime default null,
  status char(1) default '0',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='问答会话表';

drop table if exists kb_chat_message;
create table kb_chat_message (
  id bigint not null auto_increment,
  session_id bigint default null,
  space_id bigint default null,
  user_id bigint default null,
  question_content text,
  answer_content text,
  dify_message_id varchar(100) default '',
  hit_knowledge char(1) default '0',
  has_reference char(1) default '0',
  feedback_status varchar(30) default 'none',
  create_time datetime default null,
  primary key (id)
) engine=innodb comment='问答消息表';

drop table if exists kb_chat_reference;
create table kb_chat_reference (
  id bigint not null auto_increment,
  message_id bigint default null,
  document_id bigint default null,
  space_id bigint default null,
  document_name varchar(200) default '',
  quote_content text,
  score decimal(10,4) default null,
  page_no int default null,
  section_title varchar(200) default '',
  dify_segment_id varchar(100) default '',
  create_time datetime default null,
  primary key (id)
) engine=innodb comment='引用来源表';

drop table if exists kb_feedback;
create table kb_feedback (
  id bigint not null auto_increment,
  message_id bigint default null,
  space_id bigint default null,
  user_id bigint default null,
  feedback_type varchar(30) default '',
  feedback_content varchar(1000) default '',
  handle_status varchar(30) default 'pending',
  handler_user_id bigint default null,
  handle_result varchar(1000) default '',
  create_time datetime default null,
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='反馈表';

drop table if exists kb_issue;
create table kb_issue (
  id bigint not null auto_increment,
  issue_title varchar(200) default '',
  issue_content text,
  source_type varchar(30) default '',
  source_id bigint default null,
  space_id bigint default null,
  priority varchar(30) default 'normal',
  owner_user_id bigint default null,
  status varchar(30) default 'pending',
  handle_result varchar(1000) default '',
  related_document_id bigint default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='反馈工单表';

drop table if exists kb_faq;
create table kb_faq (
  id bigint not null auto_increment,
  space_id bigint default null,
  question varchar(500) default '',
  answer text,
  category_id bigint default null,
  related_document_id bigint default null,
  owner_user_id bigint default null,
  status char(1) default '0',
  sort_order int default 0,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='FAQ表';

drop table if exists kb_model_provider;
create table kb_model_provider (
  id bigint not null auto_increment,
  provider_name varchar(100) default '',
  provider_code varchar(100) default '',
  provider_type varchar(30) default 'api',
  api_base_url varchar(500) default '',
  api_key varchar(500) default '',
  status char(1) default '0',
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='模型供应商表';

drop table if exists kb_model_config;
create table kb_model_config (
  id bigint not null auto_increment,
  provider_id bigint default null,
  model_name varchar(100) default '',
  model_code varchar(100) default '',
  model_type varchar(30) default 'chat',
  is_default char(1) default '0',
  context_length int default 4096,
  temperature decimal(5,2) default 0.70,
  status char(1) default '0',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  del_flag char(1) default '0',
  primary key (id)
) engine=innodb comment='模型配置表';

drop table if exists kb_dify_config;
create table kb_dify_config (
  id bigint not null auto_increment,
  dify_base_url varchar(500) default '',
  api_key varchar(500) default '',
  app_id varchar(100) default '',
  dataset_id varchar(100) default '',
  status char(1) default '0',
  remark varchar(500) default null,
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='Dify配置表';

drop table if exists kb_license;
create table kb_license (
  id bigint not null auto_increment,
  license_no varchar(100) default '',
  enterprise_name varchar(100) default '',
  credit_code varchar(50) default '',
  license_version varchar(50) default '',
  max_users int default 100,
  max_spaces int default 50,
  max_documents int default 10000,
  start_time datetime default null,
  expire_time datetime default null,
  machine_code varchar(200) default '',
  license_content text,
  license_status varchar(30) default 'valid',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='授权信息表';

drop table if exists kb_audit_log;
create table kb_audit_log (
  id bigint not null auto_increment,
  log_type varchar(50) default '',
  business_id bigint default null,
  business_name varchar(200) default '',
  user_id bigint default null,
  user_name varchar(100) default '',
  dept_id bigint default null,
  operation varchar(500) default '',
  ipaddr varchar(128) default '',
  user_agent varchar(500) default '',
  create_by varchar(64) default '',
  create_time datetime default null,
  update_by varchar(64) default '',
  update_time datetime default null,
  primary key (id)
) engine=innodb comment='扩展审计日志表';

drop table if exists kb_backup_record;
create table kb_backup_record (
  id bigint not null auto_increment,
  backup_name varchar(200) default '',
  backup_type varchar(30) default 'manual',
  backup_scope varchar(30) default 'db',
  file_url varchar(500) default '',
  backup_status varchar(30) default 'success',
  file_size bigint default 0,
  fail_reason varchar(500) default '',
  create_by varchar(64) default '',
  create_time datetime default null,
  primary key (id)
) engine=innodb comment='备份记录表';
