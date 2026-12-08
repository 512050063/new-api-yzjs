<template>
  <div class="tiered-pricing-container">
    <div class="content-header">
      <h1 class="page-title">{{ '渠道阶梯定价管理' }}</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '新增渠道阶梯定价' }}
        </el-button>
        <el-button type="primary" @click="compareVisible = true">
          💹 {{ '💹 模型价格对比' }}
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-input
        v-model="filters.modelName"
        :placeholder="'请输入模型名称'"
        clearable
        style="width: 250px; margin-right: 12px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-form-item :label="'选择渠道'" style="display: inline-flex; margin-right: 12px; margin-bottom: 0;">
        <el-select
          v-model="filters.channelId"
          :placeholder="'选择渠道'"
          filterable
          clearable
          class="!w-56"
        >
          <el-option
            v-for="ch in channelOptions"
            :key="ch.id"
            :label="ch.name"
            :value="ch.id"
          />
        </el-select>
      </el-form-item>
      <el-select
        v-model="filters.modelCategory"
        :placeholder="'模型品类'"
        clearable
        style="width: 180px; margin-right: 12px;"
      >
        <el-option :label="'全部'" value="" />
        <el-option :label="'文本模型'" value="text" />
        <el-option :label="'语音模型'" value="voice" />
        <el-option :label="'视觉模型'" value="vision" />
        <el-option :label="'向量模型'" value="embedding" />
      </el-select>
      <el-select
        v-model="filters.pricingMode"
        :placeholder="'定价模式'"
        clearable
        style="width: 150px; margin-right: 12px;"
      >
        <el-option :label="'全部'" value="" />
        <el-option :label="'单一价'" value="single" />
        <el-option :label="'阶梯价'" value="tiered" />
        <el-option :label="'按次收费'" value="per_call" />
      </el-select>
      <el-select
        v-model="filters.pricingStatus"
        :placeholder="'定价状态'"
        clearable
        style="width: 150px; margin-right: 12px;"
      >
        <el-option :label="'全部'" :value="undefined" />
        <el-option :label="'启用'" :value="1" />
        <el-option :label="'停用'" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">{{ '搜索' }}</el-button>
      <el-button @click="handleReset">{{ '重置' }}</el-button>
    </div>

    <div class="table-section">
      <el-table
        :data="pricingList"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column prop="id" :label="'ID'" width="80" />
        <el-table-column :label="'渠道名称'" prop="channelName" min-width="160" show-overflow-tooltip />
        <el-table-column prop="modelName" :label="'模型名称'" min-width="180" />
        <el-table-column prop="modelId" :label="'模型ID'" min-width="280" />
        <el-table-column prop="modelVersion" :label="'模型版本'" width="100" />
        <el-table-column prop="supplierName" :label="'供应商名称'" width="100" />
        <el-table-column prop="modelCategory" :label="'模型品类'" width="120">
          <template #default="{ row }">
            {{ formatModelCategory(row.modelCategory) }}
          </template>
        </el-table-column>
        <el-table-column prop="pricingMode" :label="'定价模式'" width="120">
          <template #default="{ row }">
            {{ formatPricingMode(row.pricingMode) }}
          </template>
        </el-table-column>
        <el-table-column prop="billingMode" :label="'计费模式'" width="120">
          <template #default="{ row }">
            {{ row.billingMode ? formatBillingMode(row.billingMode) : '-' }}
          </template>
        </el-table-column>
        <el-table-column v-if="showPerCallPrice" prop="perCallPrice" :label="'按次单价'" width="100">
          <template #default="{ row }">
            <span v-if="row.pricingMode === 'per_call'">
              {{ row.perCallPrice ?? '-' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="pricingStatus" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="Number(row.pricingStatus) === 1 ? 'success' : 'info'">
              {{ Number(row.pricingStatus) === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" :label="'创建时间'" width="180" />
        <el-table-column :label="'操作'" width="340" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              {{ '编辑' }}
            </el-button>
            <el-button type="warning" size="small" link @click="handleCopy(row)">
              {{ '复制' }}
            </el-button>
            <el-button type="info" size="small" link @click="handleDetail(row)">
              {{ '详情' }}
            </el-button>
            <el-button
              :type="Number(row.pricingStatus) === 1 ? 'warning' : 'success'"
              size="small"
              link
              @click="handleToggleStatus(row)"
            >
              {{ Number(row.pricingStatus) === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">
              {{ '删除' }}
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty :description="'暂无数据'">
            <el-button type="primary" @click="handleAdd">
              {{ '新增渠道阶梯定价' }}
            </el-button>
          </el-empty>
        </template>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑渠道阶梯定价' : '新增渠道阶梯定价'"
      width="1000px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <ChannelTieredPricingForm
        ref="formRef"
        v-model="formData"
        :visible="dialogVisible"
        :is-edit="isEdit"
        :disabled="submitLoading"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleCancel" :disabled="submitLoading">{{ '取消' }}</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            {{ '确定' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer
      v-model="drawerVisible"
      :title="'渠道定价详情'"
      direction="rtl"
      size="60%"
      destroy-on-close
    >
      <TieredPricingDetail :pricing-id="currentId" />
    </el-drawer>

    <el-dialog
      v-model="compareVisible"
      width="92%"
      top="3vh"
      :close-on-click-modal="false"
      destroy-on-close
      class="compare-fullscreen-dialog"
    >
      <template #header>
        <div />
      </template>
      <ChannelTieredCompare :visible="compareVisible" @update:visible="compareVisible = $event" @close="compareVisible = false" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import request from '@/utils/axios';
import {
  getChannelTieredPricingList,
  getChannelTieredPricingDetail,
  createChannelTieredPricing,
  updateChannelTieredPricing,
  deleteChannelTieredPricing,
  toggleChannelPricingStatus,
  isApiSuccess,
} from './api';
import type { ChannelTieredPricingVo, ChannelTieredPricingDto } from './types';
import ChannelTieredPricingForm from './ChannelTieredPricingForm.vue';
import TieredPricingDetail from './components/TieredPricingDetail.vue';
import ChannelTieredCompare from './components/ChannelTieredCompare.vue';
const loading = ref(false);
const submitLoading = ref(false);
const pricingList = ref<ChannelTieredPricingVo[]>([]);
const dialogVisible = ref(false);
const drawerVisible = ref(false);
const isEdit = ref(false);
const currentId = ref<number | null>(null);
const formRef = ref<InstanceType<typeof ChannelTieredPricingForm>>();

const channelOptions = ref<Array<{id: number; name: string; status?: number}>>([]);

// -------- 渠道阶梯 vs 全局阶梯 价格对比 --------
const compareVisible = ref(false);

const formData = ref<ChannelTieredPricingDto>({
  channelId: undefined,
  modelName: '',
  modelId: '',
  modelCategory: 'text',
  modelVersion: '',
  businessScenario: '',
  pricingStatus: 1,
  pricingMode: 'tiered',
  effectiveTime: '',
  expireTime: '',
  remark: '',
  tiers: [],
  resolutions: [],
  durations: [],
});

const filters = reactive({
  modelName: '',
  channelId: undefined as number | undefined,
  modelCategory: '',
  pricingMode: '',
  pricingStatus: undefined as number | undefined,
});

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0,
});

const fetchChannelOptions = async () => {
  try {
    const res = await request.post('/api/channel/list', { pageNum: 1, pageSize: 9999 });
    if (res?.data?.records) {
      channelOptions.value = res.data.records;
    }
  } catch (error) {
    console.error('Failed to fetch channel list:', error);
  }
};

const fetchPricingList = async () => {
  loading.value = true;
  try {
    const res = await getChannelTieredPricingList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      channelId: filters.channelId,
      modelName: filters.modelName || undefined,
      modelCategory: filters.modelCategory || undefined,
      pricingMode: filters.pricingMode || undefined,
      pricingStatus: filters.pricingStatus,
    });
    if (isApiSuccess(res) && res.data) {
      pricingList.value = res.data.records;
      pagination.total = res.data.total;
    }
  } catch (error) {
    ElMessage.error('获取列表失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.page = 1;
  fetchPricingList();
};

const handleReset = () => {
  filters.modelName = '';
  filters.channelId = undefined;
  filters.modelCategory = '';
  filters.pricingMode = '';
  filters.pricingStatus = undefined;
  pagination.page = 1;
  fetchPricingList();
};

const handleAdd = () => {
  isEdit.value = false;
  currentId.value = null;
  formData.value = {
    channelId: undefined,
    modelName: '',
    modelId: '',
    modelCategory: 'text',
    modelVersion: '',
    businessScenario: '',
    supplierName: '',
    pricingStatus: 1,
    pricingMode: 'tiered',
    billingMode: '',
    effectiveTime: '',
    expireTime: '',
    remark: '',
    tiers: [],
    resolutions: [],
    durations: [],
  };
  // 先确保渠道下拉已加载，再打开 Dialog（否则新增时表单里可能为空）
  ensureChannelOptionsReady().then(() => {
    dialogVisible.value = true;
  });
};

const handleEdit = async (row: ChannelTieredPricingVo) => {
  isEdit.value = true;
  currentId.value = row.id ?? null;
  // 先确保 options 拉齐（且保证 channelId 类型 Number 与 ch.id 一致），再开 Dialog
  await ensureChannelOptionsReady();
  dialogVisible.value = true;

  if (row.id) {
    try {
      const res = await getChannelTieredPricingDetail(row.id);
      if (isApiSuccess(res) && res.data) {
        formData.value = {
          id: res.data.id,
          // 【关键修复】无论后端返回 channelId 是 string / bigint-string / number，都统一转 Number，
          // 保证与 <el-option :value="ch.id"> 的 Number 类型匹配，否则选中状态显示为空
          channelId:
            res.data.channelId !== undefined && res.data.channelId !== null
              ? Number(res.data.channelId)
              : undefined,
          channelName: res.data.channelName,
          modelName: res.data.modelName,
          modelId: res.data.modelId,
          modelCategory: res.data.modelCategory,
          modelVersion: res.data.modelVersion,
          businessScenario: res.data.businessScenario,
          supplierName: res.data.supplierName,
          pricingStatus: Number(res.data.pricingStatus ?? 1),
          pricingMode: res.data.pricingMode,
          billingMode: res.data.billingMode || '',
          perCallPrice: res.data.perCallPrice !== undefined && res.data.perCallPrice !== null
            ? Number(res.data.perCallPrice)
            : undefined,
          effectiveTime: res.data.effectiveTime,
          expireTime: res.data.expireTime,
          remark: res.data.remark,
          tiers: res.data.tiers || [],
          resolutions: res.data.resolutions || [],
          durations: res.data.durations || [],
          // 【关键修复】编辑回显必须带上 rateRules，否则"费率规则"Tab 显示为空，
          // 且保存时会把已配置的费率规则清空
          rateRules: res.data.rateRules || [],
        };
      }
    } catch (error) {
      ElMessage.error('加载详情失败');
      console.error(error);
    }
  }
};

const handleCopy = async (row: ChannelTieredPricingVo) => {
  isEdit.value = false;
  currentId.value = null;
  await ensureChannelOptionsReady();
  dialogVisible.value = true;

  if (row.id) {
    try {
      const res = await getChannelTieredPricingDetail(row.id);
      if (isApiSuccess(res) && res.data) {
        const data = JSON.parse(JSON.stringify(res.data));
        delete data.id;

        if (data.tiers && Array.isArray(data.tiers)) {
          data.tiers = data.tiers.map((tier: any) => {
            const copiedTier = { ...tier };
            delete copiedTier.id;
            delete copiedTier.pricingId;
            return copiedTier;
          });
        }

        if (data.resolutions && Array.isArray(data.resolutions)) {
          data.resolutions = data.resolutions.map((resolution: any) => {
            const copiedResolution = { ...resolution };
            delete copiedResolution.id;
            delete copiedResolution.pricingId;
            return copiedResolution;
          });
        }

        if (data.durations && Array.isArray(data.durations)) {
          data.durations = data.durations.map((duration: any) => {
            const copiedDuration = { ...duration };
            delete copiedDuration.id;
            delete copiedDuration.pricingId;
            return copiedDuration;
          });
        }

        if (data.rateRules && Array.isArray(data.rateRules)) {
          data.rateRules = data.rateRules.map((rateRule: any) => {
            const copiedRateRule = { ...rateRule };
            delete copiedRateRule.id;
            delete copiedRateRule.pricingId;
            return copiedRateRule;
          });
        }

        formData.value = {
          channelId:
            data.channelId !== undefined && data.channelId !== null
              ? Number(data.channelId)
              : undefined,
          channelName: data.channelName,
          modelName: data.modelName,
          modelId: data.modelId,
          modelCategory: data.modelCategory,
          modelVersion: data.modelVersion,
          businessScenario: data.businessScenario,
          supplierName: data.supplierName,
          pricingStatus: Number(data.pricingStatus ?? 1),
          pricingMode: data.pricingMode,
          billingMode: data.billingMode || '',
          perCallPrice: data.perCallPrice !== undefined && data.perCallPrice !== null
            ? Number(data.perCallPrice)
            : undefined,
          effectiveTime: data.effectiveTime,
          expireTime: data.expireTime,
          remark: data.remark,
          tiers: data.tiers || [],
          resolutions: data.resolutions || [],
          durations: data.durations || [],
          rateRules: data.rateRules || [],
        };
      }
    } catch (error) {
      ElMessage.error('加载详情失败');
      console.error(error);
    }
  }
};

/**
 * 统一的“渠道下拉预加载”入口：
 * 1) 已有缓存直接返回；
 * 2) 正在加载时不重复请求；
 * 3) 请求失败也能 reject 但不会抛白屏，组件内部会再兜底拉一次。
 */
let _channelOptionsPromise: Promise<void> | null = null;
const ensureChannelOptionsReady = (): Promise<void> => {
  if (channelOptions.value.length > 0) return Promise.resolve();
  if (_channelOptionsPromise) return _channelOptionsPromise;
  _channelOptionsPromise = fetchChannelOptions().finally(() => {
    _channelOptionsPromise = null;
  });
  return _channelOptionsPromise;
};

const handleDetail = (row: ChannelTieredPricingVo) => {
  currentId.value = row.id ?? null;
  drawerVisible.value = true;
};

const handleCancel = () => {
  dialogVisible.value = false;
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  const valid = await formRef.value.validateForm();
  if (!valid) {
    ElMessage.warning('请完善表单信息');
    return;
  }

  submitLoading.value = true;
  try {
    const data = formRef.value.formData;

    if (isEdit.value && currentId.value) {
      const res = await updateChannelTieredPricing(currentId.value, data);
      if (isApiSuccess(res)) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        fetchPricingList();
      } else {
        ElMessage.error(res.message ?? '更新失败');
      }
    } else {
      const res = await createChannelTieredPricing(data);
      if (isApiSuccess(res)) {
        ElMessage.success('创建成功');
        dialogVisible.value = false;
        fetchPricingList();
      } else {
        ElMessage.error(res.message ?? '创建失败');
      }
    }
  } catch (error) {
    ElMessage.error('提交失败');
    console.error(error);
  } finally {
    submitLoading.value = false;
  }
};

const handleToggleStatus = async (row: ChannelTieredPricingVo) => {
  const newStatus = Number(row.pricingStatus) === 1 ? 0 : 1;
  const actionText = newStatus === 1 ? '启用' : '停用';
  try {
    await ElMessageBox.confirm(
      `确定要${actionText}该定价吗？`,
      '确定',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (!row.id) return;
    const res = await toggleChannelPricingStatus(row.id, newStatus);
    if (isApiSuccess(res)) {
      ElMessage.success('操作成功');
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '操作失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error);
    }
  }
};

const handleDelete = async (row: ChannelTieredPricingVo) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该定价吗？',
      '确定',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (!row.id) return;
    const res = await deleteChannelTieredPricing(row.id);
    if (isApiSuccess(res)) {
      ElMessage.success('删除成功');
      fetchPricingList();
    } else {
      ElMessage.error(res.message ?? '删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error);
    }
  }
};

const handleSizeChange = (size: number) => {
  pagination.pageSize = size;
  pagination.page = 1;
  fetchPricingList();
};

const handlePageChange = (page: number) => {
  pagination.page = page;
  fetchPricingList();
};

const formatModelCategory = (category?: string) => {
  const map: Record<string, string> = {
    text: '文本模型',
    voice: '语音模型',
    vision: '视觉模型',
    embedding: '向量模型',
  };
  return map[category ?? ''] ?? category ?? '-';
};

const formatPricingMode = (mode?: string) => {
  const map: Record<string, string> = {
    single: '单一价',
    tiered: '阶梯价',
    per_call: '按次收费',
  };
  return map[mode ?? ''] ?? mode ?? '-';
};

const formatBillingMode = (mode?: string) => {
  const map: Record<string, string> = {
    progressive: '分段累进',
    flat: '全额阶梯',
  };
  return map[mode ?? ''] ?? mode ?? '-';
};

const showPerCallPrice = computed(() => {
  return pricingList.value.some((row) => row.pricingMode === 'per_call');
});

onMounted(() => {
  fetchChannelOptions();
  fetchPricingList();
});
</script>

<style scoped>
.tiered-pricing-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.table-section {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.compare-fullscreen-dialog .el-dialog__body) { padding: 0; }
:deep(.compare-fullscreen-dialog .el-dialog__header) { display: none; }
</style>
