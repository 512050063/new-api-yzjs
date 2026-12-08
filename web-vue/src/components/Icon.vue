<template>
  <el-icon v-bind="$attrs">
    <component :is="iconName" />
  </el-icon>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { iconMap, type IconName } from './icon-map'

interface Props {
  name: IconName
}

const props = defineProps<Props>()

const iconName = computed(() => {
  return iconMap[props.name] || 'Document'
})
</script>
