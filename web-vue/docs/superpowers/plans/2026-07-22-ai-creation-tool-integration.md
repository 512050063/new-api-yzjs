# AI 创作工具合并实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将独立 AI 创作工具作为 `/app/creation-tool` 懒加载页面合并到中转站前端，并让所有模型请求使用当前登录账号已有令牌，经中转站现有额度、定价和日志链路处理。

**Architecture:** 保留独立工具的 React 工作台和生命周期逻辑，用 Vue 包装组件挂载 React 根节点。新增中转站适配层，负责读取当前登录用户的模型、令牌和余额，并通过 `/token-api` 调用既有 RelayController；独立工具的第三方渠道配置、默认 API Key、`/api/ai-proxy` 和模型名称能力推断全部从嵌入入口隔离。模型能力只使用后端有明确来源的数据，没有来源的图片、视频和图片输入能力显示为空状态。

**Tech Stack:** Vue 3、Vue Router、Pinia、Vite、React 19、ReactDOM、Ant Design、Zustand、TypeScript、Tailwind CSS 3、Spring Boot、MyBatis-Plus、JUnit。

---

## 实施前的已核对边界

- `new-api-yzjs/src/main/java/com/newapi/yzjs/controller/UserController.java` 的 `/api/user/models` 当前从启用渠道模型字符串返回候选模型，现有实现不是严格按用户 ID 过滤；最终生成请求仍由令牌鉴权、渠道选择、定价和额度校验控制。
- `new-api-yzjs/src/main/java/com/newapi/yzjs/controller/RelayController.java` 已存在 `/v1/chat/completions`、`/v1/images/generations`、`/v1/videos/generations`、`/v1/videos` 和 `/v3/contents/generations/tasks` 创建/查询链路。
- `new-api-yzjs/src/main/java/com/newapi/yzjs/entity/Pricing.java` 没有持久化端点能力字段；`PricingServiceImpl.convertToVo` 会在缺少数据时将 `supportedEndpointTypes` 默认成 `chat/completions`，这不能作为图片或视频能力依据。
- `new-api-yzjs/sql/newapi.sql` 的 `models.endpoints` 样本为 `[]`，`abilities` 表也没有端点类型字段。因此本阶段不把任何模型按名称推断为图片、视频或图片输入模型，不新增假数据，不修改数据库结构。
- 标准视频文档的标题路径和请求示例存在 `/v1/videos/generations` 与 `/v1/videos` 差异。实现前先验证真实返回；在没有真实契约前不做静默双路径重试。

## 文件变更总览

### 前端 `D:\AI\workspace\邱敏项目\web-vue`

- Modify: `package.json`, `package-lock.json`, `vite.config.ts`, `tsconfig.json`
- Modify: `src/router/index.ts`, `src/components/layout/AppSidebar.vue`, `src/components/layout/RecursiveMenu.vue`, `src/stores/menu.ts`, `src/locales/zh-CN.ts`, `src/locales/en-US.ts`
- Create: `src/features/creation-tool/CreationTool.vue`
- Create: `src/features/creation-tool/react/CreationToolRoot.tsx`, `src/features/creation-tool/react/creation-tool.css`
- Create: `src/features/creation-tool/bridge/creation-tool-session.ts`, `src/features/creation-tool/bridge/creation-tool-api.ts`, `src/features/creation-tool/bridge/creation-tool-config.ts`
- Create/Modify: `src/features/creation-tool/react/pages/creation-tool/**`, `src/features/creation-tool/react/components/**`, `src/features/creation-tool/react/hooks/**`, `src/features/creation-tool/react/lib/**`, `src/features/creation-tool/react/services/**`, `src/features/creation-tool/react/stores/**`, `src/features/creation-tool/react/types/**`
- Create: focused tests under `src/features/creation-tool/bridge/*.test.ts` and `src/features/creation-tool/react/**.test.ts`

### 后端 `D:\AI\workspace\邱敏项目\new-api-yzjs`

- Create: `src/main/java/com/newapi/yzjs/entity/vo/CreationModelVo.java`
- Modify: `src/main/java/com/newapi/yzjs/controller/UserController.java`
- Create: `src/test/java/com/newapi/yzjs/controller/CreationModelControllerTest.java`
- Modify only when required by the actual build/API contract: `src/main/java/com/newapi/yzjs/controller/RelayController.java` and its existing route tests. No SQL table or column change.

### Explicitly excluded from the merge

- Independent project `server/ai-proxy.mjs` and all `/api/ai-proxy` calls.
- Independent default third-party Base URL/API Key values and channel editor code that writes them.
- Independent `main.tsx`, `router.tsx`, `vite.config.ts`, `src/styles/globals.css` and `src/components/layout/client-root-init.tsx` behaviors that import local credentials from URL parameters.
- Any `newapi.sql` change, new database table, API Key/JWT/WebDAV credential persistence, or fake image/video/model data.

### Task 1: Lock the dependency and React embedding boundary

**Files:**
- Modify: `D:\AI\workspace\邱敏项目\web-vue\package.json`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\package-lock.json`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\vite.config.ts`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\tsconfig.json`
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\CreationTool.vue`
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\CreationToolRoot.tsx`
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\creation-tool.css`

- [ ] **Step 1: Add only dependencies required by the copied feature closure.**

  Add `react`, `react-dom`, `antd`, `lucide-react`, `zustand`, `nanoid`, `localforage`, `clsx`, `tailwind-merge`, `copy-to-clipboard` and the React type packages. Keep the existing Vue, Element Plus and Axios versions. Run `npm install` in `D:\AI\workspace\邱敏项目\web-vue` and verify `npm ls --depth=0` contains one resolved React and ReactDOM version.

- [ ] **Step 2: Register the React plugin without importing the independent app entrypoint.**

  Add `@vitejs/plugin-react` to the existing Vite plugin list. Keep the existing Vue plugin, `/token-api` proxy and `/v1` proxy unchanged. Extend TypeScript JSX support while retaining Vue SFC support. Do not copy the independent Tailwind 4/PostCSS imports into `web-vue`.

- [ ] **Step 3: Mount and unmount one React root from the Vue route component.**

  `CreationTool.vue` must create a root in `onMounted`, render `CreationToolRoot`, and call `root.unmount()` in `onBeforeUnmount`. The host element must be named `.creation-tool-host` and the React root must be scoped under `.creation-tool-react-root`, so Ant Design and workbench styles cannot alter the Vue sidebar or header.

- [ ] **Step 4: Add a smoke test for the host lifecycle.**

  Test the bridge contract with a fake root factory: mounting calls `createRoot` once, unmounting calls `unmount` once, and remounting does not retain the old root. Run `npm run build`; expected result is a Vite build with both Vue and React entry chunks and no JSX parser error.

### Task 2: Add the authenticated route and chat-sidebar entry

**Files:**
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\router\index.ts`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\components\layout\AppSidebar.vue`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\components\layout\RecursiveMenu.vue`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\stores\menu.ts`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\locales\zh-CN.ts`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\locales\en-US.ts`
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\stores\menu.test.ts`

- [ ] **Step 1: Add the guarded route.**

  Add child route `path: 'creation-tool'`, name `CreationTool`, component `() => import('@/features/creation-tool/CreationTool.vue')` under the existing `/app` route. Do not add a public route. The existing `requiresAuth` guard must redirect an unauthenticated request to `/sign-in?redirectTo=/app/creation-tool`.

- [ ] **Step 2: Add the static fallback menu item.**

  Under the existing chat group add `/app/creation-tool` with a stable Element Plus icon and the `layout.menu.creationTool` translation key. Update `activeMenu` so this route remains selected when the React workbench changes its internal tab state.

- [ ] **Step 3: Merge the item into dynamic menus without writing to the database.**

  In `menu.ts`, add a pure `mergeCreationToolMenu(menus)` function. It must find the dynamic `聊天` group by its name or the existing `/app/playground` child, insert one synthetic child with a negative fixed ID, preserve server menu order, and deduplicate by URL. If the group does not exist, append one synthetic chat group containing only the new item. `loadUserMenus()` must pass the response through this function before assigning `menus.value`.

- [ ] **Step 4: Add both locale labels and dynamic URL mapping.**

  Add `layout.menu.creationTool` in Chinese and English. Add `/app/creation-tool` to `RecursiveMenu.vue`'s URL map. The dynamic menu must show the localized label even when the server returns a Chinese name.

- [ ] **Step 5: Test permissions and deduplication.**

  Test an empty menu, a menu with a `聊天` group, and a menu that already contains `/app/creation-tool`. Expected result: one route entry, no database menu record required, and no entry for a logged-out user.

### Task 3: Add the real account/model/token bridge

**Files:**
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-api.ts`
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-session.ts`
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-config.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\stores\use-config-store.ts`
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-api.test.ts`
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-config.test.ts`

- [ ] **Step 1: Define the bridge contract around existing endpoints.**

  Use the existing `src/utils/axios.ts` service for JWT-authenticated account data:

  ```ts
  GET  /api/user/current
  GET  /api/user/models
  POST /api/token/list       { pageNum: 1, pageSize: 100 }
  GET  /api/token/{id}/key
  ```

  Normalize the current response envelope into `CreationSession` with `userId`, `quota`, `models`, and token records. The persisted selection contains only `tokenId`; the returned token key is runtime memory only.

- [ ] **Step 2: Namespace all persisted preferences by the logged-in user ID.**

  Use keys of the form `creation-tool:<userId>:preferences`, `creation-tool:<userId>:image-history`, and `creation-tool:<userId>:video-history`. On user ID change, abort active requests, clear the in-memory API key, dispose the old storage instances, and load the new namespace. No key named `apiKey`, `Authorization`, JWT, Base URL or channel secret may be written to localStorage, IndexedDB, WebDAV or URL parameters.

- [ ] **Step 3: Replace unsafe independent defaults.**

  The embedded config store must start with empty models, empty token selection, `/token-api` as the only relay base path, and no third-party channel array. It may persist display preferences such as size, quality, duration and selected token ID. `normalizePersistedAiConfig` must never recreate `gpt-image-2`, `grok-imagine-video`, `gpt-5.5`, OpenAI URL or a default API key.

- [ ] **Step 4: Resolve the default model and token from real data.**

  After session load, keep a previously selected token only when it exists in the fresh token list; otherwise select the first active token. Keep a previously selected model only when it exists in the fresh model list; otherwise select the first model. When there is no token or model, show the exact empty state and keep all generation buttons disabled.

- [ ] **Step 5: Test the credential boundary without sending a generation request.**

  Mock the four account endpoints and assert that the API key appears only in the in-memory request adapter, never in serialized store output. Assert expired/missing token responses produce a disabled state and no `/v1/*` request.

### Task 4: Add a source-grounded model capability response

**Files:**
- Create: `D:\AI\workspace\邱敏项目\new-api-yzjs\src\main\java\com\newapi\yzjs\entity\vo\CreationModelVo.java`
- Modify: `D:\AI\workspace\邱敏项目\new-api-yzjs\src\main\java\com\newapi\yzjs\controller\UserController.java`
- Create: `D:\AI\workspace\邱敏项目\new-api-yzjs\src\test\java\com\newapi\yzjs\controller\CreationModelControllerTest.java`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-tool-api.ts`
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\creation-models.test.ts`

- [ ] **Step 1: Add a read-only endpoint with no schema change.**

  Add `GET /api/user/creation-models` beside the existing `/api/user/models`. Build the candidate set from `channelService.getEnabledChannels()` and the channel `models` strings, deduplicated by exact model name. For each model query the existing `IPricingService.getPricingByModelName(modelName)` and return `model`, `hasPricing`, `supportedEndpointTypes`, and `capabilities`.

- [ ] **Step 2: Use only confirmed capability values.**

  Return `chat/completions` and `text` only where the model is a real enabled candidate and the existing chat relay route is available. Return an empty list for image/video/image-input capability because the current `Pricing` schema, `models.endpoints` sample, and `abilities` schema do not provide reliable data for those capabilities. Do not inspect model names for keywords and do not copy `PricingVo`'s fallback endpoint field into image/video capability.

- [ ] **Step 3: Preserve pricing truth.**

  `hasPricing` is true only when the existing pricing service returns a real pricing record; no default price is created. The endpoint may return an unpriced model so the UI can explain why it is disabled, but the UI must not send a generation request for it.

- [ ] **Step 4: Add backend contract tests.**

  Test that the controller route, DTO fields and empty capability behavior are present, that no `CREATE TABLE`/`ALTER TABLE` statement is required, and that source code contains no keyword-based capability classifier. Run `mvn test -Dtest=CreationModelControllerTest` in the backend; expected result is PASS.

- [ ] **Step 5: Consume this endpoint in the React bridge.**

  Use the capability response to populate the model picker. Text workbench options require `text` and `hasPricing`; image, video and reverse-image options require their explicit capability and `hasPricing`. With the current database, those three lists must be empty and show a factual empty state.

### Task 5: Port the React workbench without the independent app shell

**Files:**
- Copy and adapt: `D:\AI\workspace\有趣小项目\ai-creation-tool\src\pages\creation-tool\index.tsx` to `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\pages\creation-tool\index.tsx`
- Copy and adapt: `D:\AI\workspace\有趣小项目\ai-creation-tool\src\pages\creation-tool\image-workbench\**` to the matching React feature directory
- Copy and adapt: `D:\AI\workspace\有趣小项目\ai-creation-tool\src\pages\creation-tool\video-workbench\**` to the matching React feature directory
- Copy and adapt: `D:\AI\workspace\有趣小项目\ai-creation-tool\src\components\image-settings-panel.tsx`, `video-settings-panel.tsx`, `model-picker.tsx`
- Copy and adapt: `D:\AI\workspace\有趣小项目\ai-creation-tool\src\hooks\use-copy-text.ts`, `src\lib\image-utils.ts`, `src\lib\image-reference-prompt.ts`, `src\lib\seedance-video.ts`, `src\lib\video-settings-normalizers.ts`, `src\lib\workbench-theme.ts`, and their type dependencies
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\components\CurrentStationConfigPanel.tsx`
- Modify: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\pages\creation-tool\index.tsx`

- [ ] **Step 1: Copy the tested workbench logic and resolve imports into the feature namespace.**

  Preserve the image/video lifecycle, history drawer, reference upload cleanup and error-state components. Change imports from independent `@/` to the embedded feature alias or relative paths. Do not copy `main.tsx`, React Router, independent `AppProviders`, URL credential initializer or server code.

- [ ] **Step 2: Replace the channel editor with the current-station panel.**

  `CurrentStationConfigPanel` shows the current user name, quota snapshot, active token name, masked token suffix, real model list and preference controls. It has no Base URL input, API Key input, “新增渠道”, “测试渠道”, or third-party provider selector. A link to `/app/keys` is the only token creation/management action.

- [ ] **Step 3: Wire the four user-facing tabs.**

  Keep 生图工作台, 视频工作台, 图片反推提示词, and 配置与用户偏好. The first three tabs render their existing controls but disable submit when their capability list is empty or unpriced. Use factual messages such as “当前中转站未登记可用的图片生成模型”，not a default model or fake result. Local history remains available for existing records even when new generation is unavailable.

- [ ] **Step 4: Load the existing theme without changing the Vue document.**

  Wrap the React page in `ConfigProvider` and `App` using the existing app theme, but apply dark/light class only to `.creation-tool-react-root`. Do not set `document.body.style.fontFamily`, `document.documentElement` global color variables, or global `html/body` overflow from the independent app.

- [ ] **Step 5: Add UI contract tests.**

  Assert the page contains the four tabs, no third-party Base URL/API Key input, disabled empty-capability actions, and the current-station label. Run the migrated independent workbench unit tests after updating their import roots.

### Task 6: Adapt image, reverse-image and video requests to the real relay

**Files:**
- Create: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\relay-client.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\services\api\image.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\services\api\video.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\services\api\chat-completion-fallback.ts`
- Modify: copied image/video workbench hooks and lifecycle files that call these services
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\relay-client.test.ts`

- [ ] **Step 1: Build one authenticated relay client.**

  Every generation request must call the existing Axios service with `skipErrorHandler: true` and an explicit runtime header:

  ```ts
  Authorization: `Bearer ${runtimeTokenKey}`
  Content-Type: application/json
  ```

  The client exposes only `/v1/chat/completions`, `/v1/images/generations`, `/v3/contents/generations/tasks`, and its documented task query endpoint until standard video verification is complete.

- [ ] **Step 2: Adapt image reverse prompting without probing.**

  Send a real image-capable chat model only when the capability response explicitly contains image input. Build the existing OpenAI multimodal message with text plus `image_url` data. A missing capability stops before the request and records no local success state.

- [ ] **Step 3: Adapt image generation response parsing.**

  Send the real selected model, prompt, count, size and quality to `/v1/images/generations` and accept only `data[].url` or documented `data[].b64_json`. An envelope without a media result is an error. Do not synthesize a URL or mark a failed request as success.

- [ ] **Step 4: Adapt MUX video creation and polling.**

  Send the documented `content[]`, `model`, duration, ratio, resolution and audio fields to `/v3/contents/generations/tasks`; preserve returned `task_id`; poll `/v3/contents/generations/tasks/{task_id}`; render a result only when the documented success state includes a URL. Keep the backend's existing async settlement and logs as the source of quota state.

- [ ] **Step 5: Verify standard video before enabling its adapter.**

  First perform a non-billing route/configuration check against the documented endpoint and inspect the actual response shape. Only then implement `/v1/videos/generations` or `/v1/videos` in the adapter and add the corresponding task query contract. Do not send a real video generation request without the user's explicit approval because it can consume quota.

- [ ] **Step 6: Test request headers and no-fake-result behavior.**

  Mock requests and assert the current runtime token is the only bearer credential, no `x-ai-proxy-target-base-url` is sent, no independent provider URL is used, and malformed/failed envelopes reject. These tests must not contact a paid upstream.

### Task 7: Isolate local media/history and remove credential leakage paths

**Files:**
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\pages\creation-tool\image-workbench\image-workbench-storage.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\pages\creation-tool\video-workbench\video-workbench-storage.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\services\image-storage.ts`
- Modify: copied `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\react\services\app-sync.ts` only when WebDAV is retained
- Test: copied/adapted image and video storage tests
- Test: `D:\AI\workspace\邱敏项目\web-vue\src\features\creation-tool\bridge\credential-scan.test.ts`

- [ ] **Step 1: Make localforage stores user-specific.**

  Change storage factories to receive the current user namespace and create database/store names from it. A storage instance created for user A must never read user B's records. Preserve cleanup protection for current drafts, reverse images, running tasks and saved results.

- [ ] **Step 2: Sanitize persisted logs and snapshots.**

  Persist model display name, prompt, parameter snapshot, task ID and media references only. Remove `apiKey`, authorization headers, Base URL, channel key, JWT and raw channel objects before writing any log or WebDAV manifest.

- [ ] **Step 3: Decide WebDAV behavior by code audit.**

  Keep WebDAV history/media synchronization only if the adapted manifest contains no credential fields and uses the user namespace. Otherwise omit the WebDAV tab from the embedded config page and keep local history/media management, because secret safety has priority over optional synchronization.

- [ ] **Step 4: Test account isolation and cleanup.**

  Seed two user namespaces with same-named records and assert each user sees only its own records. Assert cleanup does not delete active draft or pending task media. Run the credential scan against all copied embedded files and fail on `apiKey`, `Authorization`, `x-ai-proxy-target-base-url`, independent provider URLs or default secret literals in persisted paths.

### Task 8: Layered verification and controlled live validation

**Files:**
- Modify: `D:\AI\workspace\邱敏项目\web-vue\README.md` with embedded page startup/verification notes
- Create: `D:\AI\workspace\邱敏项目\web-vue\scripts\verify-creation-tool.mjs`
- Backend tests/build files only when required by compiler output

- [ ] **Step 1: Run static tests before any paid request.**

  In `D:\AI\workspace\邱敏项目\web-vue`, run:

  ```powershell
  npm run build
  npm run dev -- --host 127.0.0.1
  ```

  Use the browser to assert `GET http://127.0.0.1:3000/app/creation-tool` returns the authenticated SPA, the route redirects when logged out, and the sidebar entry exists for ordinary and administrator accounts.

- [ ] **Step 2: Validate read-only API sources.**

  With a signed-in browser session, inspect `GET /api/user/current`, `GET /api/user/models`, `POST /api/token/list`, and `GET /api/user/creation-models`. Verify displayed models, token names and quota match the responses. Verify no `/v1/chat/completions`, `/v1/images/generations` or video creation request occurs during page load.

- [ ] **Step 3: Build and test the backend.**

  In `D:\AI\workspace\邱敏项目\new-api-yzjs`, run the focused controller test and the project's documented JDK 17 Maven test/build command. Verify the backend starts on its configured port and existing health/API docs still return 2xx. No SQL migration is run.

- [ ] **Step 4: Validate a real text request only after read-only checks pass.**

  Use a real active token and a model returned by the capability endpoint. Send one minimal chat request only after confirming the user accepts quota consumption. Verify the response belongs to the selected model, the `logs` record has the current user/token, and the dashboard/usage log reflects the request. Refresh the quota from the backend rather than subtracting locally.

- [ ] **Step 5: Validate image/video only when real capability data exists.**

  With the current database, the expected result is disabled image/video states because no reliable image/video capability source is present. Do not create a paid request just to probe. If a later data/configuration change supplies explicit capability and pricing, run one minimal approved request per endpoint and verify media URL, task settlement, quota and log records.

- [ ] **Step 6: Run final source and diff checks.**

  Run:

  ```powershell
  git diff --check
  rg -n --glob '!node_modules/**' --glob '!dist/**' "apiKey|Authorization|x-ai-proxy-target-base-url|/api/ai-proxy|api.openai.com|gpt-image-2|grok-imagine-video|gpt-5.5" src
  ```

  The scan may match runtime header construction in the non-persisted relay adapter, but it must not match persisted state, URL import handling, independent proxy calls, or default credential literals. Record any intentional runtime-only match in the verification report.

## Self-review against the design document

- Route, sidebar, dynamic menu, authentication and locale coverage: Tasks 1-2.
- Current account model/token/quota source and no local key persistence: Task 3.
- Real pricing/capability source and no name-based inference: Task 4.
- React workbench and preferences/history migration: Tasks 5 and 7.
- Chat/image/MUX video/standard video request handling: Task 6.
- Quota, logs, database non-change, build, browser and live request acceptance: Task 8.
- Empty states for missing tokens, models, pricing, image/video capability and failed tasks: Tasks 3-6.
- No independent proxy, no default secrets, no fake data and no database schema change: all tasks and the final scan.

## Handoff

Plan complete and saved to `docs/superpowers/plans/2026-07-22-ai-creation-tool-integration.md`. Implementation must use `superpowers:subagent-driven-development` or `superpowers:executing-plans`, and the first implementation checkpoint must occur after Tasks 1-4 compile and the read-only model/token APIs are verified.
