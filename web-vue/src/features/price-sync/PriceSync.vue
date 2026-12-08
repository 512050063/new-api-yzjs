<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  listSources, createSource, updateSource, deleteSource,
  previewSync, applySync, discardSync,
} from './api';
import type { PriceSource, PriceSyncPreview } from './types';

const activeTab = ref('sources');
const sources = ref<PriceSource[]>([]);
const sourceDialog = ref(false);
const editingSource = ref<PriceSource | null>(null);
const sourceForm = ref<PriceSource>({ name: '', type: 'custom', endpointType: 'pricing', enabled: 1 });

const preview = ref<PriceSyncPreview | null>(null);
const selectedSourceIds = ref<number[]>([]);
const selectedPrices = ref<Record<string, string>>({}); // model -> sourceName
const rate = ref(1);
const syncing = ref(false);
const search = ref('');

const typeOptions = [
  { value: 'preset', label: '官方预设' },
  { value: 'channel', label: '本地渠道' },
  { value: 'custom', label: '自定义' },
];
const endpointOptions = [
  { value: 'pricing', label: 'pricing' },
  { value: 'ratio_config', label: 'ratio_config' },
  { value: 'openrouter', label: 'OpenRouter' },
  { value: 'custom', label: 'custom' },
];

const filteredModels = computed(() => {
  if (!preview.value) return [];
  return Object.keys(preview.value.models).filter((m) =>
    !search.value || m.toLowerCase().includes(search.value.toLowerCase())
  );
});

async function loadSources() {
  try { sources.value = await listSources(); }
  catch (e) { ElMessage.error('加载价格来源失败'); }
}

function openCreate() {
  editingSource.value = null;
  sourceForm.value = { name: '', type: 'custom', endpointType: 'pricing', enabled: 1 };
  sourceDialog.value = true;
}
function openEdit(row: PriceSource) {
  editingSource.value = row;
  sourceForm.value = { ...row };
  sourceDialog.value = true;
}
async function saveSource() {
  try {
    if (editingSource.value?.id) await updateSource(editingSource.value.id, sourceForm.value);
    else await createSource(sourceForm.value);
    ElMessage.success('已保存');
    sourceDialog.value = false;
    await loadSources();
  } catch (e) { ElMessage.error('保存失败'); }
}
async function removeSource(id: number) {
  await ElMessageBox.confirm('确认删除该价格来源？', '提示', { type: 'warning' });
  try { await deleteSource(id); ElMessage.success('已删除'); await loadSources(); }
  catch (e) { ElMessage.error('删除失败'); }
}

async function doPreview() {
  syncing.value = true;
  try {
    preview.value = await previewSync(selectedSourceIds.value.length ? selectedSourceIds.value : undefined);
    selectedPrices.value = {};
    if (preview.value) {
      for (const model of Object.keys(preview.value.models)) {
        const items = preview.value.models[model];
        if (items.length) selectedPrices.value[model] = items[0].sourceName;
      }
    }
    ElMessage.success(`拉取完成，共 ${preview.value?.modelCount ?? 0} 个模型`);
  } catch (e) { ElMessage.error('预览失败，请检查来源配置'); }
  finally { syncing.value = false; }
}

async function doApply() {
  if (!preview.value) return;
  const selections: Record<string, Record<string, number>> = {};
  for (const [model, sourceName] of Object.entries(selectedPrices.value)) {
    const item = preview.value.models[model]?.find((i) => i.sourceName === sourceName);
    if (!item) continue;
    selections[model] = {
      modelRatio: item.modelRatio ?? 0,
      completionRatio: item.completionRatio ?? 0,
      cacheRatio: item.cacheRatio ?? 0,
      modelPrice: item.modelPrice ?? 0,
    };
  }
  if (!Object.keys(selections).length) { ElMessage.warning('请先选择要同步的模型'); return; }
  await ElMessageBox.confirm(`确认应用 ${Object.keys(selections).length} 个模型的价格？`, '提示', { type: 'warning' });
  try {
    const count = await applySync({ taskId: preview.value.taskId, selections, rate: rate.value });
    ElMessage.success(`已同步 ${count} 个模型`);
  } catch (e) { ElMessage.error('应用失败'); }
}

async function doDiscard() {
  if (!preview.value) return;
  try { await discardSync(preview.value.taskId); preview.value = null; ElMessage.success('已丢弃'); }
  catch (e) { ElMessage.error('操作失败'); }
}

onMounted(loadSources);
</script>

<template>
  <div class="price-sync-page">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="价格来源" name="sources">
        <div class="toolbar">
          <el-button type="primary" @click="openCreate">新增来源</el-button>
          <el-button @click="loadSources">刷新</el-button>
        </div>
        <el-table :data="sources" border stripe v-loading="!sources.length">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="来源名称" min-width="140" />
          <el-table-column prop="type" label="类型" width="110">
            <template #default="{ row }">
              {{ typeOptions.find(t => t.value === row.type)?.label || row.type }}
            </template>
          </el-table-column>
          <el-table-column prop="endpointType" label="端点类型" width="120" />
          <el-table-column prop="baseUrl" label="API地址" min-width="200" show-overflow-tooltip />
          <el-table-column prop="enabled" label="状态" width="90">
            <template #default="{ row }">{{ row.enabled === 1 ? '启用' : '禁用' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeSource(row.id!)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="价格同步" name="sync">
        <div class="toolbar">
          <el-select v-model="selectedSourceIds" multiple placeholder="选择来源（不选=全部启用来源）" style="width: 320px">
            <el-option v-for="s in sources.filter(x => x.enabled === 1)" :key="s.id" :label="s.name" :value="s.id!" />
          </el-select>
          <el-button type="primary" :loading="syncing" @click="doPreview">拉取并预览</el-button>
          <template v-if="preview">
            <el-input v-model="search" placeholder="搜索模型" style="width: 180px" clearable />
            <el-input-number v-model="rate" :min="0.01" :max="100" :step="0.1" :precision="2" style="width: 140px" title="汇率倍率" />
            <el-button type="success" @click="doApply">应用同步</el-button>
            <el-button @click="doDiscard">丢弃</el-button>
          </template>
        </div>

        <el-alert v-if="preview?.errors?.length" type="warning" :closable="false" style="margin-bottom: 12px"
          :title="`部分来源拉取失败：${preview.errors.join('; ')}`" />

        <el-table v-if="preview" :data="filteredModels" border stripe max-height="600">
          <el-table-column label="模型" min-width="180">
            <template #default="{ row }">{{ row }}</template>
          </el-table-column>
          <el-table-column label="选择来源" width="200">
            <template #default="{ row }">
              <el-select v-model="selectedPrices[row]" placeholder="来源">
                <el-option v-for="item in preview!.models[row]" :key="item.sourceName" :label="item.sourceName" :value="item.sourceName" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="输入倍率" width="120">
            <template #default="{ row }">{{ preview!.models[row].find(i => i.sourceName === selectedPrices[row])?.modelRatio ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="输出倍率" width="120">
            <template #default="{ row }">{{ preview!.models[row].find(i => i.sourceName === selectedPrices[row])?.completionRatio ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="与本地相同" width="110">
            <template #default="{ row }">
              {{ preview!.models[row].find(i => i.sourceName === selectedPrices[row])?.sameAsLocal ? '是' : '否' }}
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="点击「拉取并预览」开始同步" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="sourceDialog" :title="editingSource?.id ? '编辑来源' : '新增来源'" width="540px">
      <el-form :model="sourceForm" label-width="100px">
        <el-form-item label="来源名称" required>
          <el-input v-model="sourceForm.name" placeholder="如：官方预设 / 某中转渠道" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="sourceForm.type" style="width: 100%">
            <el-option v-for="o in typeOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="端点类型">
          <el-select v-model="sourceForm.endpointType" style="width: 100%">
            <el-option v-for="o in endpointOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="API地址" :required="sourceForm.type !== 'channel'">
          <el-input v-model="sourceForm.baseUrl" placeholder="http(s)://.../api/pricing" />
        </el-form-item>
        <el-form-item label="关联渠道ID" v-if="sourceForm.type === 'channel'">
          <el-input-number v-model="sourceForm.channelId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="sourceForm.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="扩展配置">
          <el-input v-model="sourceForm.extraConfig" type="textarea" :rows="2" placeholder="JSON，可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sourceDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSource">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.price-sync-page { padding: 16px; }
.toolbar { display: flex; gap: 12px; align-items: center; margin-bottom: 16px; flex-wrap: wrap; }
</style>
