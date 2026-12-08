<template>
  <section class="hero-section">
    <div class="hero-ambient hero-ambient-indigo" />
    <div class="hero-ambient hero-ambient-teal" />

    <div class="hero-content">
      <h1 class="hero-title">
        <span>{{ '统一的' }}</span>
        <span class="shine-text">{{ 'AI API 中转网关' }}</span>
      </h1>
      <p class="hero-subtitle">{{ '多模型统一接入，只需将基址替换为：' }}</p>

      <HeroEndpointBar class="hero-endpoint" />

      <div class="hero-actions">
        <el-button class="hero-button hero-button-primary" size="large" @click="handleGetStarted">
          <el-icon><Key /></el-icon>
          {{ '获取密钥' }}
        </el-button>
        <el-button class="hero-button hero-button-secondary" size="large" @click="handleLearnMore">
          <el-icon><Document /></el-icon>
          {{ '查看文档' }}
        </el-button>
      </div>

      <div class="provider-logo-wall" :aria-label="'支持众多的大模型供应商'">
        <p class="provider-title">{{ '支持众多的大模型供应商' }}</p>
        <div class="provider-logo-grid">
          <span
            v-for="provider in homeProviderLogos"
            :key="provider.name"
            class="provider-logo-item"
            :title="provider.name"
            :aria-label="provider.name"
            :style="{
              '--provider-color-light': provider.colorLight,
              '--provider-color-dark': provider.colorDark,
            }"
          >
            <ProviderLogoIcon class="provider-logo-icon" :icon-key="provider.iconKey" :title="provider.name" />
          </span>
        </div>
      </div>
    </div>
  </section>

  <section class="home-detail-section">
    <div class="home-section-header">
      <span class="section-kicker">{{ 'Gateway Console' }}</span>
      <h2>{{ '从接入、路由到审计都保持一个工作台' }}</h2>
    </div>
    <div class="home-card-grid">
      <article v-for="feature in homeFeatureCards" :key="feature.title" class="home-feature-card">
        <h3>{{ feature.title }}</h3>
        <p>{{ feature.description }}</p>
      </article>
    </div>
    <div class="home-steps">
      <article v-for="(step, index) in homeSteps" :key="step.title" class="home-step-card">
        <span class="home-step-index">{{ index + 1 }}</span>
        <h3>{{ step.title }}</h3>
        <p>{{ step.description }}</p>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Key } from '@element-plus/icons-vue'
import HeroEndpointBar from './HeroEndpointBar.vue'
import ProviderLogoIcon from './ProviderLogoIcon.vue'
import { homeGatewayBaseUrl, homeProviderLogos } from '../home-design'

const props = defineProps<{
  isAuthenticated: boolean
}>()

const router = useRouter()
const homeFeatureCards = [
  {
    title: '统一模型路由',
    description: '把 OpenAI、Claude、Gemini、DeepSeek 等模型接入同一套 API 网关，前端和业务侧只认一个入口。',
  },
  {
    title: '密钥与额度控制',
    description: '按用户、分组和令牌管理额度、速率与有效期，让 API Key 可控、可追踪、可回收。',
  },
  {
    title: '调用日志与成本看板',
    description: '集中查看模型、渠道、消耗、延迟和错误信息，方便定位异常调用和优化成本。',
  },
]

const homeSteps = [
  {
    title: '创建 API Key',
    description: '在控制台生成业务密钥，并按用户或项目配置额度。',
  },
  {
    title: '替换 Base URL',
    description: `把 SDK 或请求中的接口基址替换为 ${homeGatewayBaseUrl}。`,
  },
  {
    title: '查看调用状态',
    description: '在控制台按模型、渠道和用户追踪消耗、延迟与失败原因。',
  },
]

const handleGetStarted = () => {
  if (props.isAuthenticated) {
    router.push('/app/keys')
  } else {
    router.push('/sign-in')
  }
}

const handleLearnMore = () => {
  router.push('/api-docs')
}
</script>

<style scoped>
.hero-section {
  position: relative;
  min-height: 760px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 112px 24px 72px;
  border-bottom: 1px solid var(--panel-border);
  background: var(--home-bg);
  color: var(--home-text);
}

.hero-ambient {
  position: absolute;
  width: 360px;
  height: 360px;
  border-radius: 50%;
  filter: blur(88px);
  opacity: 0.5;
  pointer-events: none;
}

.hero-ambient-indigo {
  top: 72px;
  left: calc(50% - 170px);
  background: #6366f1;
}

.hero-ambient-teal {
  top: 228px;
  left: calc(50% - 340px);
  background: #14b8a6;
}

.hero-content {
  position: relative;
  width: min(896px, 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  z-index: 1;
}

.hero-title {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0;
  color: var(--home-text);
  font-size: clamp(44px, 7vw, 72px);
  font-weight: 800;
  line-height: 1;
  letter-spacing: 0;
}

.shine-text {
  position: relative;
  display: inline-block;
  margin-top: 10px;
  color: transparent;
  background-image:
    linear-gradient(
      110deg,
      var(--home-text) 0%,
      var(--home-text) 36%,
      var(--home-shine-highlight) 48%,
      var(--home-text) 60%,
      var(--home-text) 100%
    );
  background-size: 260% 100%;
  background-clip: text;
  -webkit-background-clip: text;
  animation: sweep-shine 4s linear infinite;
}

@keyframes sweep-shine {
  from {
    background-position: 180% 0;
  }

  to {
    background-position: -80% 0;
  }
}

.hero-subtitle {
  margin: 26px 0 18px;
  color: var(--home-muted);
  font-size: clamp(16px, 2vw, 20px);
  line-height: 1.5;
}

.hero-endpoint {
  margin-bottom: 28px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 14px;
}

.hero-button {
  height: 40px;
  border-radius: 24px;
  padding: 0 24px;
  border: 0;
  font-weight: 700;
}

.hero-button-primary {
  color: var(--button-primary-text);
  background: var(--brand-orange);
}

.hero-button-primary:hover,
.hero-button-primary:focus {
  color: var(--button-primary-text);
  background: var(--brand-orange-hover);
}

.hero-button-secondary {
  color: var(--brand-orange);
  background: var(--panel-muted);
}

.hero-button-secondary:hover,
.hero-button-secondary:focus {
  color: var(--brand-orange);
  background: var(--panel-muted-hover);
}

.provider-logo-wall {
  width: 100%;
  margin-top: 76px;
}

.provider-title {
  margin: 0 0 24px;
  color: var(--home-subtle);
  font-size: clamp(18px, 2vw, 24px);
  font-weight: 300;
  line-height: 1.4;
}

.provider-logo-grid {
  display: grid;
  grid-template-columns: repeat(7, 64px);
  justify-content: center;
  gap: 26px 42px;
}

.provider-logo-item {
  width: 64px;
  height: 64px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  color: var(--provider-color-light);
  background: transparent;
  transition:
    color 0.2s ease,
    background 0.2s ease,
    box-shadow 0.2s ease,
    transform 0.2s ease;
}

.dark .provider-logo-item {
  color: var(--provider-color-dark);
}

.provider-logo-item:hover {
  color: var(--brand-orange);
  background: color-mix(in srgb, var(--panel-surface) 62%, transparent);
  box-shadow: 0 16px 42px rgba(15, 23, 42, 0.14);
  transform: translateY(-2px);
}

.provider-logo-icon {
  width: 42px;
  height: 42px;
  display: block;
}

.home-detail-section {
  padding: 72px 24px 96px;
  background: var(--home-bg);
  color: var(--home-text);
}

.home-section-header {
  width: min(1080px, 100%);
  margin: 0 auto 28px;
}

.section-kicker {
  display: inline-flex;
  margin-bottom: 12px;
  color: var(--brand-orange);
  font-size: 13px;
  font-weight: 700;
}

.home-section-header h2 {
  max-width: 680px;
  margin: 0;
  font-size: clamp(28px, 4vw, 42px);
  line-height: 1.15;
}

.home-card-grid,
.home-steps {
  width: min(1080px, 100%);
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.home-steps {
  margin-top: 16px;
}

.home-feature-card,
.home-step-card {
  min-height: 166px;
  padding: 22px;
  border: 1px solid var(--panel-border);
  border-radius: var(--radius-panel);
  background: var(--panel-surface);
}

.home-feature-card h3,
.home-step-card h3 {
  margin: 0 0 12px;
  color: var(--home-text);
  font-size: 18px;
}

.home-feature-card p,
.home-step-card p {
  margin: 0;
  color: var(--home-muted);
  font-size: 14px;
  line-height: 1.7;
}

.home-step-index {
  display: inline-flex;
  width: 26px;
  height: 26px;
  align-items: center;
  justify-content: center;
  margin-bottom: 18px;
  border-radius: 50%;
  color: var(--button-primary-text);
  background: var(--brand-orange);
  font-size: 13px;
  font-weight: 700;
}

@media (prefers-reduced-motion: reduce) {
  .shine-text {
    animation: none;
  }
}

@media (max-width: 1040px) {
  .provider-logo-grid {
    grid-template-columns: repeat(4, 64px);
  }
}

@media (max-width: 768px) {
  .hero-section {
    min-height: auto;
    padding: 104px 16px 56px;
  }

  .provider-logo-grid,
  .home-card-grid,
  .home-steps {
    grid-template-columns: 1fr;
  }

  .provider-logo-grid {
    grid-template-columns: repeat(3, 56px);
    gap: 22px 28px;
  }

  .provider-logo-item {
    width: 56px;
    height: 56px;
  }

  .provider-logo-icon {
    width: 36px;
    height: 36px;
  }
}
</style>
