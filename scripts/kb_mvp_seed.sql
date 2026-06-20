-- MVP demo data (apply with: mysql ... --default-character-set=utf8mb4)
USE knowl_db;
SET NAMES utf8mb4;

delete from kb_faq where create_by = 'seed';
delete from kb_document where create_by = 'seed';

insert into kb_document (space_id, category_id, doc_name, doc_type, file_url, file_size, version_no, owner_user_id, tags, parse_status, publish_status, create_by, create_time)
values
(1, 1, '员工手册 2026 版.pdf', 'pdf', '/profile/upload/seed/employee-handbook.pdf', 102400, '1.0', 1, '入职,制度', 'success', 'published', 'seed', date_sub(sysdate(), interval 2 hour)),
(1, 3, '报销制度说明.pdf', 'pdf', '/profile/upload/seed/expense-policy.pdf', 86000, '1.0', 1, '报销,财务', 'success', 'published', 'seed', date_sub(sysdate(), interval 1 day)),
(2, 2, '产品安装说明 v3.2.pdf', 'pdf', '/profile/upload/seed/install-guide.pdf', 156000, '3.2', 1, '产品,安装', 'success', 'published', 'seed', date_sub(sysdate(), interval 3 day)),
(2, 2, '产品 FAQ 汇总.docx', 'docx', '/profile/upload/seed/product-faq.docx', 45000, '1.0', 1, 'FAQ,产品', 'success', 'published', 'seed', date_sub(sysdate(), interval 5 day)),
(1, 1, '信息安全规范.pdf', 'pdf', '/profile/upload/seed/security-policy.pdf', 72000, '1.0', 1, '安全,规范', 'pending', 'pending', 'seed', sysdate());

insert into kb_faq (space_id, question, answer, category_id, status, sort_order, create_by, create_time)
values
(1, '新员工入职流程需要准备哪些资料？', '需准备身份证、学历证明、银行卡信息及劳动合同，详见员工手册第2章。', 1, '0', 1, 'seed', sysdate()),
(1, '请总结公司报销制度中的关键要求', '报销需在30天内提交，需附发票原件，部门负责人审批后交财务。', 3, '0', 2, 'seed', sysdate()),
(2, '查询产品资料库中关于安装说明的内容', '安装前请确认电源与环境要求，详细步骤见《产品安装说明 v3.2》。', 2, '0', 3, 'seed', sysdate()),
(1, '最近更新了哪些知识文档？', '可在首页「最近更新文档」或知识库文档管理中查看。', 1, '0', 4, 'seed', sysdate());

update kb_enterprise set system_name = '企业私有化 AI 知识库', enterprise_name = '示例科技有限公司' where id = 1;
