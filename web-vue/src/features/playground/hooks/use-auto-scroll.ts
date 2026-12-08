import { ref, onMounted, onUnmounted, nextTick, watch, type Ref } from 'vue'

export function useAutoScroll(
  containerRef: Ref<HTMLElement | null>,
  dependencies: Ref<any>[]
) {
  const isAutoScrollEnabled = ref(true)
  const scrollThreshold = 100 // 距离底部多少像素内认为开启了自动滚动

  function scrollToBottom() {
    if (!containerRef.value || !isAutoScrollEnabled.value) return
    
    nextTick(() => {
      if (containerRef.value) {
        containerRef.value.scrollTop = containerRef.value.scrollHeight
      }
    })
  }

  function handleScroll() {
    if (!containerRef.value) return

    const { scrollTop, scrollHeight, clientHeight } = containerRef.value
    const distanceFromBottom = scrollHeight - scrollTop - clientHeight

    // 如果用户手动滚动到距离底部超过阈值，禁用自动滚动
    isAutoScrollEnabled.value = distanceFromBottom < scrollThreshold
  }

  // 监听依赖变化，自动滚动到底部
  dependencies.forEach((dep) => {
    watch(dep, () => {
      scrollToBottom()
    }, { deep: true })
  })

  onMounted(() => {
    if (containerRef.value) {
      containerRef.value.addEventListener('scroll', handleScroll)
    }
  })

  onUnmounted(() => {
    if (containerRef.value) {
      containerRef.value.removeEventListener('scroll', handleScroll)
    }
  })

  return {
    scrollToBottom,
    isAutoScrollEnabled,
  }
}
