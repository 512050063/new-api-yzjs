import { describe, expect, it } from 'vitest'
import { mergeCreationToolMenu } from './menu'

describe('mergeCreationToolMenu', () => {
  it('adds the creation tool to a synthetic chat group when the server menu is empty', () => {
    const result = mergeCreationToolMenu([])

    expect(result).toHaveLength(1)
    expect(result[0]).toMatchObject({ id: -1000, pid: 0, name: '聊天' })
    expect(result[0].children).toEqual([
      expect.objectContaining({ id: -1001, pid: -1000, url: '/app/creation-tool' }),
    ])
  })

  it('preserves the existing chat group order and appends one child', () => {
    const chat = {
      id: 10,
      pid: 0,
      name: '聊天',
      children: [{ id: 11, pid: 10, name: '操练场', url: '/app/playground' }],
    }
    const consoleMenu = { id: 20, pid: 0, name: '控制台' }

    const result = mergeCreationToolMenu([chat, consoleMenu])

    expect(result.map((item) => item.id)).toEqual([10, 20])
    expect(result[0].children?.map((item) => item.url)).toEqual([
      '/app/playground',
      '/app/creation-tool',
    ])
  })

  it('does not duplicate an existing creation tool route', () => {
    const result = mergeCreationToolMenu([
      {
        id: 10,
        pid: 0,
        name: '聊天',
        children: [
          { id: 11, pid: 10, name: '操练场', url: '/app/playground' },
          { id: 12, pid: 10, name: 'AI 创作工具', url: '/app/creation-tool' },
        ],
      },
    ])

    expect(result[0].children?.filter((item) => item.url === '/app/creation-tool')).toHaveLength(1)
  })
})
