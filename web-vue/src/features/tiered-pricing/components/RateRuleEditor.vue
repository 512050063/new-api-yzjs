<template>
  <div class="rate-rule-editor">
    <el-table :data="localRules" border style="width: 100%" empty-text="暂无费率规则">
      <el-table-column label="#" width="50" align="center">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="规则类型" min-width="150">
        <template #default="{ row, $index }">
          <el-select
            v-model="row.ruleType"
            :disabled="disabled"
            placeholder="请选择"
            style="width: 100%"
            @change="handleChange($index)"
          >
            <el-option label="时间段费率" :value="RateRuleType.TIME_SLOT" />
            <el-option label="特殊日期费率" :value="RateRuleType.DATE_PRIORITY" />
            <el-option label="常规日期范围费率" :value="RateRuleType.DATE_REGULAR" />
          </el-select>
          <div v-if="getError($index, 'ruleType')" class="cell-error">
            {{ getError($index, 'ruleType') }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="规则名称" min-width="130">
        <template #default="{ row, $index }">
          <el-input
            v-model="row.ruleName"
            :disabled="disabled"
            placeholder="可选"
            clearable
            @change="handleChange($index)"
          />
        </template>
      </el-table-column>
      <el-table-column label="费率区间" min-width="260">
        <template #default="{ row, $index }">
          <template v-if="row.ruleType === RateRuleType.TIME_SLOT">
            <div class="range-row">
              <el-time-picker
                v-model="row.startTime"
                :disabled="disabled"
                format="HH:mm"
                value-format="HH:mm"
                placeholder="开始"
                style="flex: 1"
                @change="handleChange($index)"
              />
              <span class="range-sep">~</span>
              <el-time-picker
                v-model="row.endTime"
                :disabled="disabled"
                format="HH:mm"
                value-format="HH:mm"
                placeholder="结束"
                style="flex: 1"
                @change="handleChange($index)"
              />
            </div>
            <div v-if="getError($index, 'startTime')" class="cell-error">
              {{ getError($index, 'startTime') }}
            </div>
            <div v-if="getError($index, 'endTime')" class="cell-error">
              {{ getError($index, 'endTime') }}
            </div>
            <div class="cell-tip">每天循环，支持跨天（结束可早于开始）</div>
          </template>
          <template v-else-if="isDateRule(row.ruleType)">
            <div class="range-row">
              <el-input
                v-model="row.startDate"
                :disabled="disabled"
                placeholder="MM-DD"
                maxlength="5"
                style="flex: 1"
                @blur="handleChange($index)"
                @change="handleChange($index)"
              />
              <span class="range-sep">~</span>
              <el-input
                v-model="row.endDate"
                :disabled="disabled"
                placeholder="MM-DD"
                maxlength="5"
                style="flex: 1"
                @blur="handleChange($index)"
                @change="handleChange($index)"
              />
            </div>
            <div v-if="getError($index, 'startDate')" class="cell-error">
              {{ getError($index, 'startDate') }}
            </div>
            <div v-if="getError($index, 'endDate')" class="cell-error">
              {{ getError($index, 'endDate') }}
            </div>
            <div class="cell-tip">每年循环，支持跨年（结束可早于开始）</div>
          </template>
          <div v-else class="cell-tip">请先选择规则类型</div>
        </template>
      </el-table-column>
      <el-table-column label="费率系数" min-width="150">
        <template #default="{ row, $index }">
          <el-input-number
            v-model="row.rateMultiplier"
            :min="0"
            :precision="4"
            :step="0.1"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange($index)"
          />
          <div v-if="getError($index, 'rateMultiplier')" class="cell-error">
            {{ getError($index, 'rateMultiplier') }}
          </div>
          <div class="cell-tip">倍，&lt;1 打折 &gt;1 加价</div>
        </template>
      </el-table-column>
      <el-table-column label="优先级" min-width="120">
        <template #default="{ row, $index }">
          <el-input-number
            v-model="row.priority"
            :min="0"
            :step="1"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange($index)"
          />
          <div class="cell-tip">越大越优先，同类型取最高</div>
        </template>
      </el-table-column>
      <el-table-column label="启用" width="90" align="center">
        <template #default="{ row, $index }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            :disabled="disabled"
            @change="handleChange($index)"
          />
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="150">
        <template #default="{ row, $index }">
          <el-input
            v-model="row.remark"
            :disabled="disabled"
            placeholder="可选"
            clearable
            @change="handleChange($index)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" align="center">
        <template #default="{ $index }">
          <el-button type="danger" link :disabled="disabled" @click="removeRule($index)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top: 12px;">
      <el-button type="primary" plain :disabled="disabled" @click="addRule">
        + 添加规则
      </el-button>
      <el-button type="info" plain :disabled="disabled" style="margin-left: 12px" @click="showFillDialog = true">
        智能填充
      </el-button>
    </div>

    <el-dialog v-model="showFillDialog" title="智能填充费率规则" width="560px" :close-on-click-modal="false">
      <div style="margin-bottom: 12px; color: var(--el-text-color-secondary); font-size: 13px;">
        勾选需要添加的费率规则，确认后追加到当前规则列表
      </div>

      <div class="fill-section">
        <div class="fill-section-header">
          <span class="fill-section-title">节假日费率</span>
          <el-button link type="primary" size="small" @click="toggleAllHolidays">
            {{ isAllHolidaysSelected ? '取消全选' : '全选' }}
          </el-button>
        </div>
        <el-checkbox-group v-model="selectedHolidayKeys" class="fill-options">
          <el-checkbox v-for="h in holidayOptions" :key="h.key" :label="h.key">
            <span class="fill-option-main">{{ h.label }}</span>
            <span class="fill-option-sub">{{ h.startDate }} ~ {{ h.endDate }}</span>
            <span class="fill-option-rate">系数 {{ h.rateMultiplier }}</span>
          </el-checkbox>
        </el-checkbox-group>
      </div>

      <div class="fill-section">
        <div class="fill-section-header">
          <span class="fill-section-title">高峰时段费率</span>
        </div>
        <el-checkbox-group v-model="selectedTimeSlotKeys" class="fill-options">
          <el-checkbox v-for="t in timeSlotOptions" :key="t.key" :label="t.key">
            <span class="fill-option-main">{{ t.label }}</span>
            <span class="fill-option-sub">{{ t.startTime }} ~ {{ t.endTime }}</span>
            <span class="fill-option-rate">系数 {{ t.rateMultiplier }}</span>
          </el-checkbox>
        </el-checkbox-group>
      </div>

      <template #footer>
        <el-button @click="showFillDialog = false">取消</el-button>
        <el-button type="primary" @click="handleFill">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import type { TieredPricingRateRuleDto } from '../types';
import { RateRuleType } from '../types';

// 日期规则统一使用 MM-DD 格式（每年循环），允许跨年（结束可早于开始）
const DATE_PATTERN = /^(0[1-9]|1[0-2])-([0-2]\d|3[01])$/;
// 时间段规则使用 HH:mm 格式（每天循环）
const TIME_PATTERN = /^([01]\d|2[0-3]):[0-5]\d$/;

const props = defineProps<{
  modelValue: TieredPricingRateRuleDto[];
  disabled?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: TieredPricingRateRuleDto[]];
}>();

// ============================================================================
// 智能填充选项
// ============================================================================
const holidayOptions = [
  { key: 'new_year', label: '元旦', startDate: '01-01', endDate: '01-01', rateMultiplier: 0.5 },
  { key: 'spring_festival', label: '春节', startDate: '01-28', endDate: '02-04', rateMultiplier: 0.5 },
  { key: 'qingming', label: '清明节', startDate: '04-04', endDate: '04-06', rateMultiplier: 0.5 },
  { key: 'labor_day', label: '五一劳动节', startDate: '05-01', endDate: '05-03', rateMultiplier: 0.5 },
  { key: 'dragon_boat', label: '端午节', startDate: '05-31', endDate: '06-02', rateMultiplier: 0.5 },
  { key: 'mid_autumn', label: '中秋节', startDate: '09-15', endDate: '09-17', rateMultiplier: 0.5 },
  { key: 'national_day', label: '国庆节', startDate: '10-01', endDate: '10-07', rateMultiplier: 0.5 },
];

const timeSlotOptions = [
  { key: 'morning_peak', label: '早高峰', startTime: '09:00', endTime: '12:00', rateMultiplier: 2 },
  { key: 'afternoon_peak', label: '午高峰', startTime: '14:00', endTime: '18:00', rateMultiplier: 2 },
];

const showFillDialog = ref(false);
const selectedHolidayKeys = ref<string[]>([]);
const selectedTimeSlotKeys = ref<string[]>([]);

const toggleAllHolidays = () => {
  if (isAllHolidaysSelected.value) {
    selectedHolidayKeys.value = [];
  } else {
    selectedHolidayKeys.value = holidayOptions.map((h) => h.key);
  }
};

const isAllHolidaysSelected = computed(() =>
  holidayOptions.every((h) => selectedHolidayKeys.value.includes(h.key))
);

const handleFill = () => {
  const baseSort = localRules.value.length;
  let added = 0;
  for (const key of selectedHolidayKeys.value) {
    const h = holidayOptions.find((o) => o.key === key);
    if (!h) continue;
    localRules.value.push({
      ruleType: RateRuleType.DATE_PRIORITY,
      ruleName: h.label,
      startDate: h.startDate,
      endDate: h.endDate,
      rateMultiplier: h.rateMultiplier,
      priority: 20,
      status: 1,
      sortOrder: baseSort + added++,
    });
  }
  for (const key of selectedTimeSlotKeys.value) {
    const t = timeSlotOptions.find((o) => o.key === key);
    if (!t) continue;
    localRules.value.push({
      ruleType: RateRuleType.TIME_SLOT,
      ruleName: t.label,
      startTime: t.startTime,
      endTime: t.endTime,
      rateMultiplier: t.rateMultiplier,
      priority: 10,
      status: 1,
      sortOrder: baseSort + added++,
    });
  }
  if (added > 0) emitUpdate();
  showFillDialog.value = false;
  selectedHolidayKeys.value = [];
  selectedTimeSlotKeys.value = [];
};

const localRules = ref<TieredPricingRateRuleDto[]>([]);
const rowErrors = ref<Record<number, Record<string, string>>>({});

watch(
  () => props.modelValue,
  (val) => {
    // 浅拷贝每行，避免直接修改父级数组对象
    localRules.value = val ? val.map((r) => ({ ...r })) : [];
    rowErrors.value = {};
  },
  { immediate: true, deep: true }
);

const getError = (index: number, field: string): string => {
  return rowErrors.value[index]?.[field] || '';
};

const isDateRule = (ruleType?: string): boolean => {
  return ruleType === RateRuleType.DATE_PRIORITY || ruleType === RateRuleType.DATE_REGULAR;
};

const updateSortOrder = () => {
  localRules.value.forEach((item, index) => {
    item.sortOrder = index;
  });
};

const emitUpdate = () => {
  updateSortOrder();
  emit('update:modelValue', [...localRules.value]);
};

const handleChange = (index: number) => {
  validateRow(index);
  emitUpdate();
};

const addRule = () => {
  localRules.value.push({
    ruleType: RateRuleType.TIME_SLOT,
    rateMultiplier: 1,
    priority: 0,
    status: 1,
    sortOrder: localRules.value.length,
  });
  emitUpdate();
};

const removeRule = (index: number) => {
  localRules.value.splice(index, 1);
  // 重排行错误索引
  const nextErrors: Record<number, Record<string, string>> = {};
  Object.keys(rowErrors.value).forEach((key) => {
    const i = Number(key);
    if (i === index) return;
    nextErrors[i > index ? i - 1 : i] = rowErrors.value[key];
  });
  rowErrors.value = nextErrors;
  emitUpdate();
};

const validateRow = (index: number): boolean => {
  const row = localRules.value[index];
  if (!row) return true;
  const errors: Record<string, string> = {};
  if (!row.ruleType) {
    errors.ruleType = '请选择规则类型';
  } else if (row.ruleType === RateRuleType.TIME_SLOT) {
    if (!row.startTime) {
      errors.startTime = '请选择开始时间';
    } else if (!TIME_PATTERN.test(row.startTime)) {
      errors.startTime = '时间格式应为 HH:mm';
    }
    if (!row.endTime) {
      errors.endTime = '请选择结束时间';
    } else if (!TIME_PATTERN.test(row.endTime)) {
      errors.endTime = '时间格式应为 HH:mm';
    }
  } else if (isDateRule(row.ruleType)) {
    if (!row.startDate) {
      errors.startDate = '请填写开始日期';
    } else if (!DATE_PATTERN.test(row.startDate)) {
      errors.startDate = '日期格式应为 MM-DD';
    }
    if (!row.endDate) {
      errors.endDate = '请填写结束日期';
    } else if (!DATE_PATTERN.test(row.endDate)) {
      errors.endDate = '日期格式应为 MM-DD';
    }
  }
  const multiplier = row.rateMultiplier;
  if (multiplier === undefined || multiplier === null) {
    errors.rateMultiplier = '费率系数必填';
  } else if (multiplier <= 0) {
    errors.rateMultiplier = '费率系数需大于 0';
  }
  rowErrors.value[index] = errors;
  return Object.keys(errors).length === 0;
};

/**
 * 校验全部行，供父表单提交前调用
 */
const validate = (): boolean => {
  if (localRules.value.length === 0) return true;
  let ok = true;
  localRules.value.forEach((_, index) => {
    if (!validateRow(index)) ok = false;
  });
  return ok;
};

defineExpose({ validate });
</script>

<style scoped>
.rate-rule-editor {
  width: 100%;
}

.range-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.range-sep {
  color: #909399;
  flex-shrink: 0;
}

.cell-error {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.2;
  color: var(--el-color-danger);
}

.cell-tip {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.2;
  color: #909399;
}

.fill-section {
  margin-bottom: 16px;
}

.fill-section:last-child {
  margin-bottom: 0;
}

.fill-section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.fill-section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.fill-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.fill-options .el-checkbox {
  width: auto;
  margin-right: 0;
}

.fill-option-main {
  font-weight: 500;
}

.fill-option-sub {
  margin-left: 6px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.fill-option-rate {
  margin-left: 6px;
  color: var(--el-color-primary);
  font-size: 12px;
  font-weight: 500;
}
</style>