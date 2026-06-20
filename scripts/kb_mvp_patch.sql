-- MVP schema patch: align chat tables with codegen mappers

alter table kb_chat_message
  add column if not exists create_by varchar(64) default '' after feedback_status,
  add column if not exists update_by varchar(64) default '' after create_time,
  add column if not exists update_time datetime default null after update_by,
  add column if not exists remark varchar(500) default null after update_time;

alter table kb_chat_reference
  add column if not exists create_by varchar(64) default '' after dify_segment_id,
  add column if not exists create_time datetime default null after create_by,
  add column if not exists update_by varchar(64) default '' after create_time,
  add column if not exists update_time datetime default null after update_by,
  add column if not exists remark varchar(500) default null after update_time;
