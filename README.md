# 企业私有化 AI 知识库系统 (KnowLage)

基于 RuoYi-Vue 前后端分离框架搭建的 **全新独立** 企业 AI 知识库基础工程。

## 项目定位

- To B 私有化部署的企业 AI 知识库系统
- 当前阶段：基础工程、数据库、菜单、模块包结构、基础 CRUD
- 后续对接：Dify（AI/RAG 底座）、License 离线授权

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17 + Spring Boot + RuoYi-Vue |
| 前端 | Vue 2 + Element UI |
| 数据库 | MySQL `knowl_db` |
| 缓存 | Redis |

## 快速启动

### 0. 获取代码

```bash
git clone https://gitee.com/mcoolzh/knowlage.git
cd knowlage
```

### 1. 初始化数据库

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/knowl_db.sql
```

> 数据库名称必须为 **knowl_db**（不是 knowledge_db / knowlage_db）

### 2. 修改数据库连接

编辑 `ruoyi-admin/src/main/resources/application-druid.yml`：

```yaml
url: jdbc:mysql://localhost:3306/knowl_db?...
username: root
password: 你的密码
```

### 3. 启动 Redis

```bash
redis-server
```

### 4. 启动后端

```bash
cd ruoyi-admin
mvn spring-boot:run
```

默认端口：`8080`

### 5. 启动前端

```bash
cd ruoyi-ui
npm install
npm run dev
```

默认端口：`80` 或 `8081`（见控制台输出）

### 6. 登录

- 账号：`admin`
- 密码：`admin123`

## 模块结构

### 后端包 `com.ruoyi.kb.*`

| 包名 | 说明 |
|------|------|
| `kb.dashboard` | 首页总览 |
| `kb.ai` | AI 工作台 |
| `kb.space` | 知识空间、分类、FAQ |
| `kb.document` | 文档资产 |
| `kb.publish` | 知识发布 |
| `kb.qa` | 问答中心 |
| `kb.feedback` | 反馈工单 |
| `kb.analysis` | 运营分析 |
| `kb.permission` | 权限扩展 |
| `kb.audit` | 安全中心扩展日志 |
| `kb.model` | 模型中心 |
| `kb.system` | 系统业务配置 |
| `kb.license` | 授权中心 |
| `kb.ops` | 运维中心 |
| `kb.dify` | Dify 接口预留 |

### 前端目录

- 页面：`ruoyi-ui/src/views/kb/`
- API：`ruoyi-ui/src/api/kb/`

### 业务表

所有业务表使用 `kb_` 前缀，共 21 张表。详见 `sql/knowl_db.sql`。

## 第一期 CRUD 页面

1. 知识空间 / 知识分类 / 空间权限
2. 文档列表 / 标签管理 / 解析任务
3. 发布记录 / 问答记录 / 会话记录 / 引用来源
4. 问题池 / FAQ 管理
5. 模型供应商 / 模型配置 / Dify 配置
6. 授权信息 / 备份记录 / 扩展审计日志

## 预留服务

- `com.ruoyi.kb.dify.service.DifyService` — Dify API 预留（当前返回模拟数据）
- `com.ruoyi.kb.license.service.LicenseService` — License 授权预留（当前返回模拟数据）

## 注意事项

- **保留** RuoYi 原有系统管理、监控、工具菜单与功能
- **新增** 15 个知识库一级菜单，不混入历史项目功能
- 不修改 `sys_` 表结构，业务扩展使用 `kb_` 表
