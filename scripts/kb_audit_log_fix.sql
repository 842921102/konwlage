-- kb_audit_log 补齐 create_by / update_by / update_time（与 KbAuditLogMapper 一致）
ALTER TABLE kb_audit_log
  ADD COLUMN IF NOT EXISTS create_by varchar(64) DEFAULT '' COMMENT '创建者' AFTER user_agent,
  ADD COLUMN IF NOT EXISTS update_by varchar(64) DEFAULT '' COMMENT '更新者' AFTER create_time,
  ADD COLUMN IF NOT EXISTS update_time datetime DEFAULT NULL COMMENT '更新时间' AFTER update_by;
