<template>
  <div
    class="relative bg-white dark:bg-gray-800 border border-gray-100 dark:border-gray-700 rounded-xl p-4 cursor-pointer
           hover:shadow-lg transition-shadow duration-200 flex flex-col gap-3"
    @click="emit('click', model)"
  >
    <div class="flex items-start gap-3 pr-0">
      <div class="relative shrink-0">
        <img
          v-if="model.modelIcon && !logoError"
          :src="model.modelIcon"
          :alt="model.modelName"
          class="w-11 h-11 rounded-lg object-cover"
          @error="handleLogoError"
        />
        <div
          v-else
          class="w-11 h-11 rounded-lg bg-gradient-to-br from-indigo-400 to-violet-500 text-white flex items-center justify-center font-bold text-lg"
        >{{ fallbackLetter }}</div>
      </div>
      <div class="flex-1 min-w-0">
        <h3
          class="font-semibold text-gray-900 dark:text-white text-[15px] line-clamp-2 leading-5"
          :title="model.modelName"
        >{{ model.modelName }}</h3>
        <div class="mt-1.5 flex items-center gap-1.5">
          <span
            class="font-mono text-xs bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 rounded px-2 py-0.5 max-w-[240px] sm:max-w-[280px] truncate"
            :title="model.modelId"
          >{{ model.modelId }}</span>
          <el-tooltip :content="'复制 modelId'" placement="top">
            <button
              type="button"
              class="inline-flex items-center justify-center text-gray-400 hover:text-sky-500 transition-colors"
              @click.stop="handleCopyId"
            >
              <el-icon :size="12"><DocumentCopy /></el-icon>
            </button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <div class="text-xs text-gray-500 dark:text-gray-400 flex items-center gap-2 flex-wrap">
      <template v-if="supplierNameDisplay">
        <span class="inline-flex items-center gap-1">
          <el-icon :size="12"><OfficeBuilding /></el-icon>
          <span class="truncate max-w-[100px]">{{ supplierNameDisplay }}</span>
        </span>
        <span v-if="hasVersionOrDate" class="text-gray-300 dark:text-gray-600">|</span>
      </template>
      <template v-if="model.modelVersion">
        <span>{{ 'v' + model.modelVersion }}</span>
        <span v-if="dateDisplay !== '-'" class="text-gray-300 dark:text-gray-600">|</span>
      </template>
      <span>{{ dateDisplay }}</span>
    </div>

    <div class="text-xs text-gray-600 dark:text-gray-300 leading-relaxed line-clamp-2 min-h-[32px]">
      {{ descriptionDisplay }}
    </div>

    <div class="flex gap-2 flex-wrap">
      <el-tag type="primary" effect="plain" round size="small" class="truncate">
        {{ pricingModeLabel }}
      </el-tag>
      <el-tag :type="categoryTagType" effect="plain" round size="small" class="truncate">
        {{ categoryLabel }}
      </el-tag>
    </div>

    <div class="flex flex-wrap gap-1 min-h-[22px]">
      <template v-for="(tag, idx) in visibleCapabilityTags" :key="'tag-'+idx">
        <el-tag
          v-if="tag.type === 'context'"
          size="small"
          type="info"
        >{{ tag.text }}</el-tag>
        <el-tag
          v-else
          size="small"
          effect="plain"
          :title="tag.original || undefined"
        >{{ tag.text }}</el-tag>
      </template>
      <el-tooltip v-if="extraCapabilityCount > 0" :content="extraCapabilityTooltip" placement="top">
        <el-tag size="small" effect="plain" type="info">+{{ extraCapabilityCount }}</el-tag>
      </el-tooltip>
    </div>

    <div class="rounded-lg bg-[#FAF7F2] dark:bg-gray-900/60 p-3 flex flex-col gap-1.5">
      <template v-if="model.pricingMode === 'per_call'">
        <div class="font-semibold text-[15px] text-gray-900 dark:text-white">
          {{ perCallPriceDisplay }}
        </div>
      </template>
      <template v-else>
        <div
          v-for="(tier, idx) in displayTiers"
          :key="'tier-'+idx"
          class="text-xs font-medium flex justify-between items-center gap-2 flex-wrap"
          :title="`${tier.tierType}: ¥${fmtNum((tier.unitPrice ?? 0) * 1000, 4)}/百万，区间 ${tier.minTokens} ~ ${tier.maxTokens === -1 ? '不限' : tier.maxTokens}`"
        >
          <span class="inline-flex items-center shrink-0">
            <template v-if="tier.tierType === 'text_input'">
              <span class="text-green-600 dark:text-green-400">{{ '🟢 输入价 (Text Input)' }}</span>
            </template>
            <template v-else-if="tier.tierType === 'text_output'">
              <span class="text-blue-600 dark:text-blue-400">{{ '🔵 输出价 (Text Output)' }}</span>
            </template>
            <template v-else>
              <el-tag size="small" type="info" effect="plain" class="mr-1">{{ tier.tierTypeDisplay }}</el-tag>
            </template>
          </span>
          <span class="text-gray-800 dark:text-gray-100 shrink-0">¥{{ fmtNum((tier.unitPrice ?? 0) , 4) }} {{ '/M' }}</span>
        </div>
        <div
          v-if="model.pricingMode === 'tiered' && (model.tiers?.length ?? 0) > 0"
          class="text-[11.5px] text-gray-600 dark:text-gray-400"
        >共 {{ model.tiers?.length ?? 0 }} 条阶梯</div>
      </template>

      <template v-if="model.official">
        <div class="border-t border-dashed border-gray-200 dark:border-gray-600 pt-1.5 flex flex-col gap-1">
          <div class="flex items-center justify-between">
            <span class="text-[11px] font-semibold text-gray-500 dark:text-gray-400">官方参考定价</span>
            <el-tag size="small" :type="officialTagType" effect="plain">{{ officialTagText }}</el-tag>
          </div>
          <template v-if="model.pricingMode === 'per_call'">
            <div class="text-xs text-gray-600 dark:text-gray-300">{{ officialPerCallPriceDisplay }}</div>
          </template>
          <template v-else>
            <div
              v-for="(ot, idx) in officialDisplayTiers"
              :key="'ot-'+idx"
              class="text-xs flex justify-between items-center gap-2 flex-wrap"
            >
              <span class="text-gray-500 dark:text-gray-400 shrink-0">{{ ot.label }}</span>
              <span class="shrink-0 inline-flex items-center gap-1">
                <span class="text-gray-700 dark:text-gray-200">¥{{ fmtNum(ot.unitPrice ?? 0, 4) }} {{ '/M' }}</span>
                <el-tag v-if="ot.diffText" size="small" :type="ot.diffType" effect="plain">{{ ot.diffText }}</el-tag>
              </span>
            </div>
          </template>
        </div>
      </template>

      <div v-if="(model.resolutions?.length ?? 0) > 0" class="text-[11.5px] text-gray-600 dark:text-gray-400">
        共 {{ model.resolutions?.length ?? 0 }} 个分辨率档位
      </div>
      <div
        v-if="perImagePriceHint"
        class="per-image-hint"
        style="font-size: 12px; color: #606266; margin-top: 4px;"
      >
        {{ perImagePriceHint }}
      </div>
      <div v-if="(model.durations?.length ?? 0) > 0" class="text-[11.5px] text-gray-600 dark:text-gray-400">
        共 {{ model.durations?.length ?? 0 }} 个时长档位
      </div>
      <div
        v-if="model.batchLimit != null && Number(model.batchLimit) > 0"
        class="text-[11.5px] text-gray-600 dark:text-gray-400"
      >单次批量上限：{{ model.batchLimit }}</div>

      <div class="text-right pt-1">
        <a
          class="text-[11px] text-indigo-500 dark:text-indigo-400 hover:underline cursor-pointer"
          @click.stop="handleMoreClick"
        >{{ '更多阶梯 →' }}</a>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { ElMessage, ElIcon, ElTag, ElTooltip } from 'element-plus';
import { DocumentCopy, OfficeBuilding } from '@element-plus/icons-vue';
import type { PlazaCardModel } from '../types';
import {
  fmtNum,
  fmtK,
  fmtM,
  fmtDate,
  splitModalities,
} from '../lib';
function snakeToCamel(s: string): string {
  return s
    .replace(/[-_]+([a-zA-Z0-9])/g, (_, c: string) => c.toUpperCase())
    .replace(/^([A-Z])/, (_, c: string) => c.toLowerCase());
}

const IO_TYPE_MAP: Record<string, string> = {
  textInput: '文本输入', textOutput: '文本输出',
  imageInput: '图片输入', imageOutput: '图片输出',
  videoInput: '视频输入', videoOutput: '视频输出',
  audioInput: '音频输入', audioOutput: '音频输出',
  fileInput: '文件输入', fileOutput: '文件输出',
  promptTokens: '提示词 Tokens', completionTokens: '生成 Tokens',
  cachedTokens: '缓存 Tokens',
};

const MODALITY_MAP: Record<string, string> = {
  text: '文本', image: '图片', audio: '音频',
  video: '视频', file: '文件',
};

const CAPABILITY_MAP: Record<string, string> = {
  functionCalling: '函数调用', tools: '工具调用', vision: '视觉理解',
  audio: '音频理解', embeddings: '嵌入向量', streaming: '流式输出',
  search: '联网搜索', retrieval: '知识库检索', codeInterpreter: '代码解释器',
  reasoning: '深度推理', longContext: '长上下文', webSearch: '网页搜索',
  imageGeneration: '图片生成', voiceSynthesis: '语音合成',
  speechRecognition: '语音识别', textModeration: '文本审核', imageModeration: '图片审核',
};

function translateIoType(raw: string | null | undefined): string {
  if (!raw) return '-';
  const key = snakeToCamel(raw);
  return IO_TYPE_MAP[key] ?? raw.replace(/_/g, ' ');
}

function translateModality(raw: string | null | undefined): string {
  if (!raw) return '-';
  return MODALITY_MAP[raw.toLowerCase()] ?? raw;
}

function translateCapability(raw: string | null | undefined): string {
  if (!raw) return '-';
  const key = snakeToCamel(raw);
  return CAPABILITY_MAP[key] ?? raw.replace(/_/g, ' ');
}

const props = defineProps<{ model: PlazaCardModel }>();
const emit = defineEmits<{
  (e: 'click', m: PlazaCardModel): void;
  (e: 'more-click'): void;
}>();

const logoError = ref(false);

const fallbackLetter = computed(() =>
  (props.model.modelName ?? props.model.modelId ?? 'M').charAt(0).toUpperCase()
);

function handleLogoError() {
  logoError.value = true;
}

const PRICING_MODE_MAP: Record<string, string> = {
  single: '单一价', tiered: '阶梯价', per_call: '按次计费',
};

const pricingModeLabel = computed(() => {
  const key = PRICING_MODE_MAP[props.model.pricingMode ?? ''];
  return key ? key : (props.model.pricingMode ?? '—');
});

const CATEGORY_MAP: Record<string, string> = {
  text: '文本', vision: '视觉', voice: '语音', embedding: '嵌入',
};

const categoryLabel = computed(() => {
  const key = CATEGORY_MAP[props.model.modelCategory ?? ''];
  return key ? key : '-';
});

const categoryTagType = computed(() => {
  const c = props.model.modelCategory;
  switch (c) {
    case 'text': return 'info';
    case 'vision': return 'warning';
    case 'voice': return 'success';
    case 'embedding': return 'danger';
    default: return 'info';
  }
});

const supplierNameDisplay = computed(() => {
  const s = props.model.supplierName?.trim();
  return s ? s : '';
});

const dateDisplay = computed(() =>
  fmtDate(props.model.updatedAt ?? props.model.createdAt)
);

const hasVersionOrDate = computed(() =>
  !!props.model.modelVersion || dateDisplay.value !== '-'
);

const descriptionDisplay = computed(() => {
  const scenario = props.model.businessScenario?.trim();
  if (scenario) return scenario;
  const remark = props.model.remark?.trim();
  if (remark) return remark;
  return '-';
});

interface CapTag {
  type: 'context' | 'modality' | 'capability';
  text: string;
  original?: string;
}

const allCapabilityTags = computed<CapTag[]>(() => {
  const tags: CapTag[] = [];
  const cl = props.model.contextLength;
  if (cl != null && Number(cl) > 0) {
    const v = Number(cl);
    tags.push({
      type: 'context',
      text: v >= 1_000_000 ? fmtM(v) : fmtK(v),
    });
  }
  for (const m of splitModalities(props.model.inputModalities)) {
    tags.push({ type: 'modality', text: translateModality(m), original: m });
  }
  for (const m of splitModalities(props.model.outputModalities)) {
    tags.push({ type: 'modality', text: translateModality(m), original: m });
  }
  for (const c of splitModalities(props.model.capabilities)) {
    tags.push({ type: 'capability', text: translateCapability(c), original: c });
  }
  return tags;
});

const visibleCapabilityTags = computed(() => allCapabilityTags.value.slice(0, 6));
const extraCapabilityCount = computed(() =>
  Math.max(0, allCapabilityTags.value.length - 6)
);
const extraCapabilityTooltip = computed(() =>
  allCapabilityTags.value.slice(6).map(t => `${t.text}${t.original && t.original !== t.text ? ` (${t.original})` : ''}`).join(' / ')
);

const perCallPriceDisplay = computed(() => {
  const p = props.model.perCallPrice;
  if (p == null) return '按次定价（待配置）';
  return `¥${fmtNum(p, 4)} ${'/次'}`;
});

interface DisplayTier {
  tierType: string;
  tierTypeDisplay: string;
  unitPrice: number;
  minTokens: number;
  maxTokens: number;
  sortOrder: number;
}

const displayTiers = computed<DisplayTier[]>(() => {
  const tiers = props.model.tiers ?? [];
  const seen = new Set<string>();
  const result: DisplayTier[] = [];
  for (const t of tiers) {
    const tt = t.tierType ?? '';
    if (!tt || seen.has(tt)) continue;
    seen.add(tt);
    result.push({
      tierType: tt,
      tierTypeDisplay: translateIoType(tt),
      unitPrice: t.unitPrice ?? 0,
      minTokens: t.minTokens ?? 0,
      maxTokens: t.maxTokens ?? -1,
      sortOrder: t.sortOrder ?? 0,
    });
  }
  function priority(tierType: string): number {
    if (tierType === 'text_input') return 0;
    if (tierType === 'text_output') return 1;
    return 999;
  }
  result.sort((a, b) => {
    const pa = priority(a.tierType);
    const pb = priority(b.tierType);
    if (pa !== pb) return pa - pb;
    return (a.sortOrder ?? 0) - (b.sortOrder ?? 0);
  });
  return result;
});

function firstTierUnitPrice(tiers: PlazaCardModel['tiers'], tierType: string): number | null {
  const found = (tiers ?? []).find(t => (t.tierType ?? '') === tierType);
  return found?.unitPrice ?? null;
}

function shortTierLabel(tierType: string): string {
  if (tierType === 'text_input') return '输入价';
  if (tierType === 'text_output') return '输出价';
  return translateIoType(tierType);
}

function calcDiff(platform: number | null, official: number | null): { diffText: string; diffType: 'success' | 'warning' | 'danger' } | null {
  if (platform == null || official == null || official === 0) return null;
  const pct = ((platform - official) / official) * 100;
  if (Math.abs(pct) < 0.01) return { diffText: '一致', diffType: 'success' };
  const sign = pct > 0 ? '+' : '';
  return { diffText: `${sign}${pct.toFixed(1)}%`, diffType: pct > 0 ? 'danger' : 'success' };
}

interface OfficialTierRow {
  tierType: string;
  label: string;
  unitPrice: number;
  diffText: string;
  diffType: 'success' | 'warning' | 'danger';
}

const officialDisplayTiers = computed<OfficialTierRow[]>(() => {
  const tiers = props.model.official?.tiers ?? [];
  const seen = new Set<string>();
  const rows: OfficialTierRow[] = [];
  for (const t of tiers) {
    const tt = t.tierType ?? '';
    if (!tt || seen.has(tt)) continue;
    seen.add(tt);
    const diff = calcDiff(firstTierUnitPrice(props.model.tiers, tt), t.unitPrice ?? 0);
    rows.push({
      tierType: tt,
      label: shortTierLabel(tt),
      unitPrice: t.unitPrice ?? 0,
      diffText: diff?.diffText ?? '',
      diffType: diff?.diffType ?? 'success',
    });
  }
  const priority = (tierType: string) => (tierType === 'text_input' ? 0 : tierType === 'text_output' ? 1 : 999);
  rows.sort((a, b) => priority(a.tierType) - priority(b.tierType));
  return rows;
});

const officialPerCallPriceDisplay = computed(() => {
  const p = props.model.official?.perCallPrice;
  if (p == null) return '按次定价（待配置）';
  return `¥${fmtNum(p, 4)} ${'/次'}`;
});

const officialTagText = computed(() =>
  props.model.linkedExplicitly ? '已关联官方' : '官方参考'
);

const officialTagType = computed(() =>
  props.model.linkedExplicitly ? 'success' : 'info'
);

const perImagePriceHint = computed(() => {
  const items = (props.model.resolutions || [])
    .filter((r) => r.resolutionType === 'image_output' && r.pricePerImage != null)
    .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
  if (items.length === 0) return '';
  const first = items[0];
  const w = first.width ?? '?';
  const h = first.height ?? '?';
  const p = Number(first.pricePerImage).toFixed(4);
  return `${w}×${h}  ¥${p}/${'张起'}`;
});

function handleMoreClick() {
  emit('more-click');
  emit('click', props.model);
}

async function handleCopyId() {
  const id = props.model.modelId ?? '';
  if (!id) {
    ElMessage.warning('modelId 为空');
    return;
  }
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(id);
    } else {
      fallbackCopy(id);
    }
    ElMessage.success('已复制 modelId');
  } catch {
    try {
      fallbackCopy(id);
      ElMessage.success('已复制 modelId');
    } catch {
      ElMessage.error('复制失败');
    }
  }
}

function fallbackCopy(text: string) {
  const ta = document.createElement('textarea');
  ta.value = text;
  ta.style.position = 'fixed';
  ta.style.opacity = '0';
  document.body.appendChild(ta);
  ta.select();
  try {
    const ok = document.execCommand('copy');
    if (!ok) throw new Error('execCommand failed');
  } finally {
    document.body.removeChild(ta);
  }
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
