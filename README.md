# new-api-yzjs

AI API 中转网关：统一管理多家上游模型渠道，提供 OpenAI 兼容的对话、图片、视频与任务型媒体生成接口，并内置计费、额度、渠道管理与前端管理后台。

## 功能特性

- 多上游渠道接入：灵境、元启、看海等，支持模型列表同步与按渠道路由
- 多协议兼容：`/v1/chat/completions`、`/v1/images/generations`、`/v3/contents/generations/tasks` 等
- 任务型媒体生成：异步创建 / 状态查询 / 定时结算，支持参考图、参考视频、参考音频素材
- 计费闭环：预扣费、实际结算、失败退款，支持阶梯定价
- 管理后台：渠道、令牌、用户、日志、价格同步、数据看板等（Vue 前端）

## 项目结构

```
.
├── src/                  # Java 后端（Spring Boot 3.4.3 / JDK 17）
│   └── main/java/com/newapi/
│       ├── yzjs/         # 网关核心：relay 转发、渠道、计费、任务插件
│       └── payment/      # 支付模块
├── sql/                  # 建表与数据修复脚本
└── web-vue/              # 前端管理后台（Vue 3 + TS + Vite + Tailwind）
```

## 快速开始

### 后端

环境要求：JDK 17、MySQL、Redis、MinIO。

```bash
mvn -DskipTests package
java -jar target/new-api-1.0.0.jar --spring.profiles.active=local
```

默认端口 `8095`，接口前缀 `/token-api`，例如 `http://localhost:8095/token-api/v1/chat/completions`。

数据库表结构见 `sql/create.sql`，其他增量脚本按文件名顺序执行。

### 前端

```bash
cd web-vue
npm install
npm run dev
```

前端通过 `.env` 中的 `VITE_API_BASE_URL=/token-api` 指向后端；生产构建 `npm run build`。

## 配置说明

后端配置位于 `src/main/resources/application-{profile}.yml`。仓库中的密钥与内网地址已脱敏为环境变量占位符，部署前请通过环境变量或启动参数提供真实值：

| 环境变量 | 用途 |
| --- | --- |
| `JWT_SECRET` | JWT 签名密钥 |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 数据库连接 |
| `REDIS_HOST` | Redis 地址 |
| `MINIO_URL` / `MINIO_PUBLIC_URL` | MinIO 地址与对外素材直链前缀（灵境要求 HTTPS） |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | MinIO 凭证 |
| `SMTP_ACCOUNT` / `SMTP_TOKEN` | 邮箱通知账号与授权码 |
| `SWAGGER_OAUTH_TOKEN_URL` | Swagger OAuth 登录地址 |

`MINIO_PUBLIC_URL` 必须是上游平台可访问的公网 HTTPS 域名，用于上传参考素材后生成直链。

## 主要接口

- `POST /token-api/v1/chat/completions` — 对话补全
- `POST /token-api/v1/images/generations` — 图片生成
- `POST /token-api/v3/contents/generations/tasks` — 视频任务创建（灵境 MUX）
- `POST /token-api/v1/tasks/{pluginKey}` — 任务插件（元启、看海）
- `POST /token-api/v1/materials/upload` — 参考素材上传，返回公网直链

完整接口文档见 Swagger UI：`http://localhost:8095/token-api/swagger-ui.html`。

## 注意事项

- 本仓库不含任何真实上游密钥；渠道密钥请通过数据库或管理后台配置。
- `target/`、`node_modules/`、`dist/`、`logs/` 等依赖与构建产物已由 `.gitignore` 排除。
