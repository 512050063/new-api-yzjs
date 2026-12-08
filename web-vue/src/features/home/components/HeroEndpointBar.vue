<template>
  <div class="endpoint-bar" :aria-label="'统一接入地址'">
    <span class="endpoint-base">{{ homeGatewayBaseUrl }}</span>
    <span class="endpoint-wheel" aria-live="polite">
      <span
        class="endpoint-wheel-track"
        :style="{ transform: `translateY(-${activeIndex * itemHeight}px)` }"
      >
        <span
          v-for="endpoint in wheelEndpoints"
          :key="endpoint"
          class="endpoint-wheel-item"
        >
          {{ endpoint }}
        </span>
      </span>
    </span>
    <button class="endpoint-copy" type="button" :aria-label="'复制接入地址'" @click="copyEndpoint">
      <el-icon>
        <component :is="copied ? Check : CopyDocument" />
      </el-icon>
    </button>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { Check, CopyDocument } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  endpointScrollDurationMs,
  endpointSwitchIntervalMs,
  homeEndpointOptions,
  homeGatewayBaseUrl,
} from '../home-design'

const activeIndex = ref(0)
const copied = ref(false)
const itemHeight = 30
const wheelEndpoints = computed(() => homeEndpointOptions)

let endpointTimer: number | undefined
let reducedMotionQuery: MediaQueryList | undefined

function shouldPauseMotion() {
  return document.visibilityState !== 'visible' || reducedMotionQuery?.matches === true
}

function startEndpointWheel() {
  stopEndpointWheel()
  if (shouldPauseMotion()) return

  endpointTimer = window.setInterval(() => {
    activeIndex.value = (activeIndex.value + 1) % wheelEndpoints.value.length
  }, endpointSwitchIntervalMs)
}

function stopEndpointWheel() {
  if (endpointTimer != null) {
    window.clearInterval(endpointTimer)
    endpointTimer = undefined
  }
}

function handleVisibilityChange() {
  if (shouldPauseMotion()) {
    stopEndpointWheel()
  } else {
    startEndpointWheel()
  }
}

async function copyEndpoint() {
  const endpoint = `${homeGatewayBaseUrl}${wheelEndpoints.value[activeIndex.value]}`
  try {
    await navigator.clipboard.writeText(endpoint)
    copied.value = true
    ElMessage.success('接入地址已复制')
    window.setTimeout(() => {
      copied.value = false
    }, 1400)
  } catch {
    ElMessage.warning(endpoint)
  }
}

onMounted(() => {
  reducedMotionQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
  reducedMotionQuery.addEventListener('change', handleVisibilityChange)
  document.addEventListener('visibilitychange', handleVisibilityChange)
  startEndpointWheel()
})

onUnmounted(() => {
  stopEndpointWheel()
  reducedMotionQuery?.removeEventListener('change', handleVisibilityChange)
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<style scoped>
.endpoint-bar {
  width: min(448px, calc(100vw - 32px));
  height: 40px;
  display: inline-grid;
  grid-template-columns: minmax(0, 1fr) 166px 32px;
  align-items: center;
  gap: 8px;
  padding: 4px 4px 4px 20px;
  border: 1px solid color-mix(in srgb, var(--panel-border) 70%, transparent);
  border-radius: var(--radius-pill);
  color: var(--home-text);
  background: var(--panel-muted);
}

.endpoint-base {
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 14px;
  line-height: 20px;
}

.endpoint-wheel {
  position: relative;
  height: 30px;
  overflow: hidden;
  border-radius: 6px;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
  line-height: 30px;
  color: var(--brand-orange);
  mask-image: linear-gradient(to bottom, transparent, #000 25%, #000 75%, transparent);
}

.endpoint-wheel-track {
  display: flex;
  flex-direction: column;
  transition: transform v-bind('`${endpointScrollDurationMs}ms`') ease;
}

.endpoint-wheel-item {
  height: 30px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.endpoint-copy {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: var(--radius-pill);
  color: var(--brand-orange);
  background: color-mix(in srgb, var(--brand-orange) 12%, transparent);
  cursor: pointer;
  transition: background-color 160ms ease, transform 160ms ease;
}

.endpoint-copy:hover {
  background: color-mix(in srgb, var(--brand-orange) 18%, transparent);
  transform: translateY(-1px);
}

@media (prefers-reduced-motion: reduce) {
  .endpoint-wheel-track {
    transition: none;
  }
}

@media (max-width: 560px) {
  .endpoint-bar {
    grid-template-columns: minmax(0, 1fr) 32px;
    padding-left: 16px;
  }

  .endpoint-wheel {
    display: none;
  }
}
</style>
