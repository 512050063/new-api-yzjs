import { defineStore } from 'pinia'
import { ref } from 'vue'

export type Collapsible = 'offcanvas' | 'icon' | 'none'
export type Variant = 'inset' | 'sidebar' | 'floating'

const LAYOUT_COLLAPSIBLE_KEY = 'layout_collapsible'
const LAYOUT_VARIANT_KEY = 'layout_variant'
const DEFAULT_VARIANT: Variant = 'sidebar'
const DEFAULT_COLLAPSIBLE: Collapsible = 'icon'

function getStoredCollapsible(): Collapsible {
  if (typeof window === 'undefined') return DEFAULT_COLLAPSIBLE
  const stored = window.localStorage.getItem(LAYOUT_COLLAPSIBLE_KEY)
  return (stored as Collapsible) || DEFAULT_COLLAPSIBLE
}

function getStoredVariant(): Variant {
  if (typeof window === 'undefined') return DEFAULT_VARIANT
  const stored = window.localStorage.getItem(LAYOUT_VARIANT_KEY)
  return (stored as Variant) || DEFAULT_VARIANT
}

function setStoredCollapsible(collapsible: Collapsible) {
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(LAYOUT_COLLAPSIBLE_KEY, collapsible)
  }
}

function setStoredVariant(variant: Variant) {
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(LAYOUT_VARIANT_KEY, variant)
  }
}

export const useLayoutStore = defineStore('layout', () => {
  const collapsible = ref<Collapsible>(getStoredCollapsible())
  const variant = ref<Variant>(getStoredVariant())
  const sidebarOpen = ref(true)

  const setCollapsible = (newCollapsible: Collapsible) => {
    collapsible.value = newCollapsible
    setStoredCollapsible(newCollapsible)
  }

  const setVariant = (newVariant: Variant) => {
    variant.value = newVariant
    setStoredVariant(newVariant)
  }

  const toggleSidebar = () => {
    sidebarOpen.value = !sidebarOpen.value
  }

  const setSidebarOpen = (open: boolean) => {
    sidebarOpen.value = open
  }

  const resetLayout = () => {
    setCollapsible(DEFAULT_COLLAPSIBLE)
    setVariant(DEFAULT_VARIANT)
  }

  return {
    collapsible,
    variant,
    sidebarOpen,
    setCollapsible,
    setVariant,
    toggleSidebar,
    setSidebarOpen,
    resetLayout,
    defaultCollapsible: DEFAULT_COLLAPSIBLE,
    defaultVariant: DEFAULT_VARIANT,
  }
})
