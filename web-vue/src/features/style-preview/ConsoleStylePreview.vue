<template>
  <div class="preview-shell">
    <aside class="preview-sidebar">
      <router-link to="/" class="preview-brand">
        <span class="preview-brand-mark">
          <el-icon><Platform /></el-icon>
        </span>
        <span>中转站 API</span>
      </router-link>

      <nav class="preview-nav" aria-label="控制台预览导航">
        <section v-for="group in navGroups" :key="group.title" class="preview-nav-group">
          <p>{{ group.title }}</p>
          <button
            v-for="item in group.items"
            :key="item.label"
            class="preview-nav-item"
            :class="{ active: item.active }"
            type="button"
          >
            <el-icon>
              <component :is="item.icon" />
            </el-icon>
            <span>{{ item.label }}</span>
          </button>
        </section>
      </nav>
    </aside>

    <section class="preview-main">
      <header class="preview-header">
        <div class="preview-header-left">
          <span class="preview-kicker">Gateway Console</span>
          <h1>控制台风格预览</h1>
        </div>
        <div class="preview-header-actions">
          <ThemeModeMenu />
          <button class="preview-icon-button" type="button" aria-label="刷新">
            <el-icon><Refresh /></el-icon>
          </button>
          <button class="preview-primary-button" type="button">
            <el-icon><Key /></el-icon>
            新建密钥
          </button>
        </div>
      </header>

      <main class="preview-content">
        <section class="preview-metrics">
          <article v-for="metric in metrics" :key="metric.label" class="preview-card metric-card">
            <span>{{ metric.label }}</span>
            <strong>{{ metric.value }}</strong>
            <small>{{ metric.detail }}</small>
          </article>
        </section>

        <section class="preview-grid">
          <article class="preview-card preview-panel">
            <div class="preview-panel-header">
              <div>
                <span class="preview-kicker">Routes</span>
                <h2>模型路由状态</h2>
              </div>
              <button class="preview-secondary-button" type="button">查看全部</button>
            </div>
            <div class="route-list">
              <div v-for="route in routes" :key="route.name" class="route-row">
                <span class="route-dot" />
                <div>
                  <strong>{{ route.name }}</strong>
                  <small>{{ route.path }}</small>
                </div>
                <span class="route-latency">{{ route.latency }}</span>
              </div>
            </div>
          </article>

          <article class="preview-card preview-panel">
            <div class="preview-panel-header">
              <div>
                <span class="preview-kicker">Keys</span>
                <h2>额度与密钥</h2>
              </div>
            </div>
            <div class="quota-block">
              <div class="quota-ring">72%</div>
              <div>
                <strong>本月额度使用</strong>
                <p>按用户、分组和令牌维度控制额度，保留清晰的回收与追踪入口。</p>
              </div>
            </div>
            <div class="token-list">
              <span>sk-live-product</span>
              <span>sk-batch-worker</span>
              <span>sk-internal-dev</span>
            </div>
          </article>
        </section>
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import {
  DataLine,
  Document,
  Key,
  Platform,
  Refresh,
  Tickets,
  Wallet,
} from '@element-plus/icons-vue'
import ThemeModeMenu from '@/components/layout/ThemeModeMenu.vue'

const navGroups = [
  {
    title: '对话',
    items: [
      { label: '体验中心', icon: Tickets, active: false },
    ],
  },
  {
    title: '控制台',
    items: [
      { label: '概览', icon: DataLine, active: true },
      { label: 'API 密钥', icon: Key, active: false },
      { label: '调用日志', icon: Document, active: false },
    ],
  },
  {
    title: '个人',
    items: [
      { label: '钱包', icon: Wallet, active: false },
    ],
  },
]

const metrics = [
  { label: '今日请求', value: '128.6K', detail: '+12.4% 较昨日' },
  { label: '平均延迟', value: '418ms', detail: 'OpenAI / Claude / Gemini' },
  { label: '可用渠道', value: '32', detail: '2 个渠道需要关注' },
  { label: '本月成本', value: '$284.18', detail: '预算使用 72%' },
]

const routes = [
  { name: 'gpt-4.1-mini', path: '/v1/chat/completions', latency: '392ms' },
  { name: 'claude-3.7-sonnet', path: '/v1/messages', latency: '481ms' },
  { name: 'gemini-2.5-pro', path: '/v1/responses', latency: '526ms' },
  { name: 'text-embedding-3-large', path: '/v1/embeddings', latency: '214ms' },
]
</script>

<style scoped>
.preview-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 180px minmax(0, 1fr);
  color: var(--home-text);
  background: var(--home-bg);
}

.preview-sidebar {
  width: 180px;
  min-height: 100vh;
  border-right: 1px solid var(--panel-border);
  background: var(--panel-surface);
}

.preview-brand {
  height: 65px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  color: var(--home-text);
  text-decoration: none;
  font-size: 15px;
  font-weight: 800;
}

.preview-brand-mark {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  color: var(--button-primary-text);
  background: var(--brand-orange);
}

.preview-nav {
  padding: 12px 0;
}

.preview-nav-group {
  display: grid;
  gap: 4px;
  margin-bottom: 12px;
}

.preview-nav-group p {
  margin: 0;
  padding: 12px 16px 6px;
  color: var(--home-subtle);
  font-size: 12px;
  font-weight: 700;
}

.preview-nav-item {
  height: 38px;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 8px;
  padding: 0 12px;
  border: 0;
  border-radius: 8px;
  color: var(--home-muted);
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.preview-nav-item.active,
.preview-nav-item:hover {
  color: var(--brand-orange);
  background: color-mix(in srgb, var(--brand-orange) 16%, transparent);
}

.preview-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.preview-header {
  height: 65px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 24px;
  border-bottom: 1px solid var(--panel-border);
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
}

.preview-header-left {
  min-width: 0;
}

.preview-kicker {
  display: inline-flex;
  color: var(--brand-orange);
  font-size: 12px;
  font-weight: 800;
}

.preview-header h1,
.preview-panel h2 {
  margin: 2px 0 0;
  color: var(--home-text);
  font-size: 18px;
  line-height: 1.3;
}

.preview-header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.preview-icon-button,
.preview-primary-button,
.preview-secondary-button {
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  border: 0;
  border-radius: var(--radius-pill);
  cursor: pointer;
}

.preview-icon-button {
  width: 32px;
  color: var(--home-muted);
  background: var(--panel-muted);
}

.preview-primary-button {
  padding: 0 14px;
  color: var(--button-primary-text);
  background: var(--brand-orange);
  font-weight: 800;
}

.preview-secondary-button {
  padding: 0 12px;
  color: var(--brand-orange);
  background: var(--panel-muted);
  font-weight: 700;
}

.preview-content {
  min-width: 0;
  flex: 1;
  padding: 24px;
  overflow: auto;
}

.preview-metrics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.preview-card {
  border: 1px solid var(--panel-border);
  border-radius: var(--radius-panel);
  background: var(--panel-surface);
}

.metric-card {
  min-height: 122px;
  display: grid;
  align-content: center;
  gap: 8px;
  padding: 20px;
}

.metric-card span,
.metric-card small,
.route-row small,
.quota-block p {
  color: var(--home-muted);
}

.metric-card strong {
  color: var(--home-text);
  font-size: 28px;
  line-height: 1;
}

.preview-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(320px, 0.65fr);
  gap: 16px;
}

.preview-panel {
  min-height: 360px;
  padding: 22px;
}

.preview-panel-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.route-list {
  display: grid;
  gap: 10px;
}

.route-row {
  display: grid;
  grid-template-columns: 10px minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  background: var(--panel-muted);
}

.route-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--brand-orange);
}

.route-row strong,
.route-row small {
  display: block;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.route-latency {
  color: var(--brand-orange);
  font-size: 13px;
  font-weight: 800;
}

.quota-block {
  display: grid;
  grid-template-columns: 96px minmax(0, 1fr);
  gap: 16px;
  align-items: center;
  margin-bottom: 18px;
}

.quota-ring {
  width: 96px;
  height: 96px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: var(--brand-orange);
  background:
    radial-gradient(circle at center, var(--panel-surface) 58%, transparent 59%),
    conic-gradient(var(--brand-orange) 0 72%, var(--panel-muted) 72% 100%);
  font-weight: 900;
}

.quota-block strong {
  display: block;
  margin-bottom: 8px;
}

.quota-block p {
  margin: 0;
  line-height: 1.7;
}

.token-list {
  display: grid;
  gap: 10px;
}

.token-list span {
  padding: 10px 12px;
  border-radius: 12px;
  color: var(--home-text);
  background: var(--panel-muted);
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
}

@media (max-width: 1024px) {
  .preview-metrics,
  .preview-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .preview-shell {
    grid-template-columns: 1fr;
  }

  .preview-sidebar {
    display: none;
  }

  .preview-header {
    padding: 0 14px;
  }

  .preview-primary-button {
    width: 32px;
    padding: 0;
  }

  .preview-primary-button span {
    display: none;
  }

  .preview-content {
    padding: 12px;
  }

  .preview-metrics,
  .preview-grid {
    grid-template-columns: 1fr;
  }

  .quota-block {
    grid-template-columns: 1fr;
  }
}
</style>
