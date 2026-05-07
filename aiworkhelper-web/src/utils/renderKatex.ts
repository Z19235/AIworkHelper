import katex from 'katex'

/**
 * 将消息中的 $...$ / $$...$$ 渲染为 KaTeX HTML，其余做 HTML 转义并换行转 <br>。
 * 无 $ 时直接转义，不引入 KaTeX 开销。
 */
export function renderMessageWithKatex(text: string): string {
  if (!text) {
    return ''
  }
  if (!text.includes('$')) {
    return escapeHtml(text).replace(/\n/g, '<br/>')
  }

  const blocks = text.split('$$')
  const out: string[] = []
  for (let i = 0; i < blocks.length; i++) {
    if (i % 2 === 0) {
      out.push(renderInlineDollars(blocks[i]))
    } else {
      const raw = blocks[i].trim()
      if (!raw) {
        continue
      }
      try {
        out.push(
          '<div class="katex-wrap katex-display">' +
            katex.renderToString(raw, { displayMode: true, throwOnError: false }) +
            '</div>'
        )
      } catch {
        out.push(escapeHtml('$$' + blocks[i] + '$$'))
      }
    }
  }
  return out.join('')
}

function renderInlineDollars(s: string): string {
  if (!s.includes('$')) {
    return escapeHtml(s).replace(/\n/g, '<br/>')
  }
  const parts = s.split('$')
  const out: string[] = []
  for (let i = 0; i < parts.length; i++) {
    if (i % 2 === 0) {
      out.push(escapeHtml(parts[i]).replace(/\n/g, '<br/>'))
    } else {
      const raw = parts[i].trim()
      if (!raw) {
        out.push('$')
        continue
      }
      try {
        out.push(
          katex.renderToString(raw, { displayMode: false, throwOnError: false })
        )
      } catch {
        out.push('$' + escapeHtml(parts[i]) + '$')
      }
    }
  }
  return out.join('')
}

function escapeHtml(s: string): string {
  return s
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

export function shouldUseKatexRender(content: string): boolean {
  return typeof content === 'string' && content.includes('$')
}
