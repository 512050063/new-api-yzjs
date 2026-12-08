import { mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const render = vi.fn()
const unmount = vi.fn()
const createRoot = vi.fn(() => ({ render, unmount }))

vi.mock('react-dom/client', () => ({ createRoot }))

describe('CreationTool lifecycle bridge', () => {
  beforeEach(() => {
    render.mockClear()
    unmount.mockClear()
    createRoot.mockClear()
  })

  it('creates a React root on mount and unmounts it before Vue unmount', async () => {
    const { default: CreationTool } = await import('../CreationTool.vue')
    const wrapper = mount(CreationTool)

    const host = wrapper.get('.creation-tool-host')
    const reactRoot = host.get('.creation-tool-react-root')

    expect(createRoot).toHaveBeenCalledWith(reactRoot.element)
    expect(render).toHaveBeenCalledTimes(1)

    wrapper.unmount()

    expect(unmount).toHaveBeenCalledTimes(1)
  })
})
