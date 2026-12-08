import { marked } from 'marked'
import Prism from 'prismjs'
import DOMPurify from 'dompurify'
import 'prismjs/components/prism-javascript'
import 'prismjs/components/prism-typescript'
import 'prismjs/components/prism-python'
import 'prismjs/components/prism-java'
import 'prismjs/components/prism-c'
import 'prismjs/components/prism-cpp'
import 'prismjs/components/prism-go'
import 'prismjs/components/prism-rust'
import 'prismjs/components/prism-bash'
import 'prismjs/components/prism-json'
import 'prismjs/components/prism-sql'
import 'prismjs/components/prism-yaml'
import 'prismjs/components/prism-markdown'
import 'prismjs/components/prism-css'
import 'prismjs/components/prism-jsx'
import 'prismjs/components/prism-tsx'

// 配置 marked
marked.setOptions({
  gfm: true,
  breaks: true,
})

// 自定义渲染器
const renderer = new marked.Renderer()

// 代码块渲染
renderer.code = function(code: string, language: string | undefined) {
  const validLang = language && Prism.languages[language] ? language : 'plaintext'
  const grammar = Prism.languages[validLang]
  const highlighted = grammar ? Prism.highlight(code, grammar, validLang) : code

  return `
    <div class="code-block-wrapper">
      <div class="code-block-header">
        <span class="code-lang">${validLang}</span>
        <button class="copy-code-btn" data-code="${encodeURIComponent(code)}">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
            <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
          </svg>
          <span>复制</span>
        </button>
      </div>
      <pre class="code-block"><code class="language-${validLang}">${highlighted}</code></pre>
    </div>
  `
}

// 表格渲染
renderer.table = function(header: string, body: string) {
  return `
    <div class="table-wrapper">
      <table class="markdown-table">
        <thead>${header}</thead>
        <tbody>${body}</tbody>
      </table>
    </div>
  `
}

// 链接渲染
renderer.link = function(href: string, title: string | undefined, text: string) {
  const titleAttr = title ? ` title="${title}"` : ''
  return `<a href="${href}"${titleAttr} target="_blank" rel="noopener noreferrer">${text}</a>`
}

// 应用自定义渲染器
marked.use({ renderer })

/**
 * 渲染 Markdown 内容为 HTML
 */
export function renderMarkdown(content: string): string {
  if (!content) return ''

  try {
    const html = marked.parse(content) as string
    // 使用 DOMPurify 进行 XSS 防护
    return DOMPurify.sanitize(html, {
      ADD_TAGS: ['button', 'svg', 'rect', 'path'],
      ADD_ATTR: ['data-code', 'viewBox', 'fill', 'stroke', 'stroke-width', 'x', 'y', 'width', 'height', 'rx', 'ry', 'd'],
    })
  } catch (error) {
    console.error('Markdown render error:', error)
    return content
  }
}

/**
 * 初始化代码块复制功能
 * 需要在组件挂载后调用
 */
export function initCodeCopy(container: HTMLElement): () => void {
  const handleClick = (e: MouseEvent) => {
    const target = e.target as HTMLElement
    const btn = target.closest('.copy-code-btn') as HTMLElement
    if (!btn) return

    const code = decodeURIComponent(btn.getAttribute('data-code') || '')
    if (!code) return

    navigator.clipboard.writeText(code).then(() => {
      const span = btn.querySelector('span')
      if (span) {
        const originalText = span.textContent
        span.textContent = '已复制!'
        setTimeout(() => {
          span.textContent = originalText
        }, 2000)
      }
    }).catch((err) => {
      console.error('Copy failed:', err)
    })
  }

  container.addEventListener('click', handleClick)

  return () => {
    container.removeEventListener('click', handleClick)
  }
}
