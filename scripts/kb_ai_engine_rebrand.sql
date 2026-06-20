-- AI 引擎配置菜单重命名（隐藏 Dify 字样，统一为 AI 引擎配置）
SET NAMES utf8mb4;

UPDATE sys_menu
SET menu_name = 'AI 引擎配置',
    path = 'aiEngine',
    component = 'kb/more/dify/index',
    remark = '内置 AI 引擎内网对接配置'
WHERE menu_id = 2158;

UPDATE kb_dify_config
SET remark = '请填写 AI 服务内网地址与 API Key 后启用'
WHERE remark LIKE '%Dify%' OR remark = '' OR remark IS NULL;
