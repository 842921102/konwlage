-- 登录页底部文案配置（执行前请确保客户端字符集为 utf8mb4）
SET NAMES utf8mb4;

ALTER TABLE kb_enterprise
  ADD COLUMN login_footer_tip varchar(500) DEFAULT '' COMMENT '登录页底部说明' AFTER home_desc;

UPDATE kb_enterprise
SET login_footer_tip = '企业资料保存在客户自己的服务器环境中，平台方不托管客户业务资料。',
    copyright_info = '? 2026 企业知识库系统 All Rights Reserved'
WHERE id = 1
  AND (login_footer_tip IS NULL OR login_footer_tip = '');
