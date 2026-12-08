import { ref, computed, type Ref } from 'vue'
import { getAllEnums, getEnumByType, type EnumMap, type EnumItem as ApiEnumItem } from '@/services/enumService'
import { FALLBACK_ENUMS, type EnumItem as FallbackEnumItem } from '@/constants/fallbackEnums'
import { isApiSuccess } from '@/utils/axios'

const enumCache: Ref<Record<string, FallbackEnumItem[]>> = ref({})
const isInitialized = ref(false)

type EnumItem = FallbackEnumItem

/**
 * 初始化枚举数据，优先从后端获取，失败则使用 fallback
 */
export async function initEnums(): Promise<void> {
  if (isInitialized.value) return

  try {
    const res = await getAllEnums()
    if (isApiSuccess(res) && res.data) {
      const data = res.data as EnumMap
      // 将后端返回的枚举转换为缓存格式
      for (const key of Object.keys(data)) {
        enumCache.value[key] = data[key] as FallbackEnumItem[]
      }
    } else {
      useFallback()
    }
  } catch (error) {
    console.warn('Failed to fetch enums from backend, using fallback:', error)
    useFallback()
  } finally {
    isInitialized.value = true
  }
}

function useFallback(): void {
  for (const [key, items] of Object.entries(FALLBACK_ENUMS)) {
    enumCache.value[key] = items
  }
}

/**
 * 获取指定类型的枚举列表
 * @param type 枚举类型名称
 */
export function useEnum(type: string): { items: Ref<EnumItem[]>; isLoading: Ref<boolean> } {
  const items = ref<EnumItem[]>([])
  const isLoading = ref(false)

  async function fetchEnum(): Promise<void> {
    if (enumCache.value[type]) {
      items.value = enumCache.value[type]
      return
    }

    isLoading.value = true
    try {
      const res = await getEnumByType(type)
      if (isApiSuccess(res) && res.data) {
        items.value = res.data as EnumItem[]
      } else {
        items.value = FALLBACK_ENUMS[type] || []
      }
    } catch (error) {
      console.warn(`Failed to fetch enum ${type}, using fallback:`, error)
      items.value = FALLBACK_ENUMS[type] || []
    } finally {
      isLoading.value = false
    }
  }

  // 如果缓存中没有，尝试获取
  if (!enumCache.value[type] && isInitialized.value) {
    fetchEnum()
  } else if (!isInitialized.value) {
    // 还没初始化，先返回 fallback
    items.value = FALLBACK_ENUMS[type] || []
  } else {
    items.value = enumCache.value[type] || []
  }

  return { items: computed(() => items.value), isLoading }
}

/**
 * 获取指定类型的枚举 label map，用于快速查找
 */
export function useEnumMap(type: string): Ref<Record<number, string>> {
  const { items } = useEnum(type)

  return computed(() => {
    const map: Record<number, string> = {}
    for (const item of items.value) {
      map[item.code] = item.label
    }
    return map
  })
}

/**
 * 根据 code 获取枚举 label
 */
export function getEnumLabel(type: string, code: number): string {
  const items = enumCache.value[type] || FALLBACK_ENUMS[type]
  const found = items?.find((item) => item.code === code)
  return found?.label || String(code)
}
