# Web Vue

基于 Vue 3 + TypeScript + Vite + Tailwind CSS 的项目模板

## 技术栈

- Vue 3 (Composition API)
- TypeScript
- Vite
- Tailwind CSS
- ESLint

## 项目结构

```
web-vue/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API 接口
│   ├── assets/            # 资源文件
│   ├── components/        # 通用组件
│   ├── router/            # 路由配置
│   ├── store/             # 状态管理
│   ├── types/             # TypeScript 类型定义
│   ├── utils/             # 工具函数
│   ├── views/             # 页面组件
│   ├── App.vue            # 根组件
│   ├── main.ts            # 入口文件
│   ├── style.css          # 全局样式（含 Tailwind）
│   └── vite-env.d.ts      # 环境变量类型声明
├── .env                   # 基础环境变量
├── .env.development       # 开发环境变量
├── .env.production        # 生产环境变量
├── .gitignore
├── eslint.config.js       # ESLint 配置
├── index.html
├── package.json
├── postcss.config.js      # PostCSS 配置
├── tailwind.config.js     # Tailwind CSS 配置
├── tsconfig.json          # TypeScript 配置
├── tsconfig.node.json     # Node TypeScript 配置
└── vite.config.ts         # Vite 配置
```

## 快速开始

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
npm run dev
```

### 构建生产版本

```bash
npm run build
```

### 预览构建结果

```bash
npm run preview
```

### 代码检查

```bash
npm run typecheck:creation-tool
```

## AI 创作小工具

- 登录后路由：`/app/creation-tool`
- 菜单位置：`聊天 > AI 创作小工具`
- 账号来源：`GET /api/user/current`
- 模型能力来源：`GET /api/user/creation-models`
- 令牌来源：`POST /api/token/list`，完整密钥仅通过 `GET /api/token/{id}/key` 载入运行内存
- 生成请求：经当前站点 `/token-api` 转发，不保存第三方 Base URL 或 API Key
- 本地历史：按 `creation-tool:<userId>:image-history` 和 `creation-tool:<userId>:video-history` 隔离

本功能不新增数据库表。图片、视频和图片输入功能只有在后端返回明确能力且模型已配置定价时才启用；没有真实能力数据时显示不可用状态，不使用默认模型或演示结果。

验证命令：

```bash
npm run typecheck:creation-tool
npm exec -- vitest run src/features/creation-tool src/stores/menu.test.ts --environment jsdom
npm run build
```

## 环境变量

项目支持以下环境变量：

- `VITE_APP_TITLE`: 应用标题
- `VITE_API_BASE_URL`: API 基础地址

环境变量文件：
- `.env`: 所有环境通用
- `.env.development`: 仅开发环境
- `.env.production`: 仅生产环境
