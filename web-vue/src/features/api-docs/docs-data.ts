export interface DocPage {
  title: string
  method: string | null
  endpoint: string | null
  description: string
  htmlContent: string
}

export const docsData: Record<string, DocPage> = {
  // Overview
  'overview': {
    title: 'API 参考',
    method: null,
    endpoint: null,
    description: '中转站 API 完整接口文档',
    htmlContent: `
      <div class="api-docs-overview">
        <h1>API 参考</h1>
        <p class="lead">中转站 API 完整接口文档</p>

        <section class="api-section">
          <h2>AI模型接口</h2>
          <p>中转站 API 支持多种 AI 模型的接口调用，包括聊天、图像生成、嵌入等功能。</p>

          <div class="api-category">
            <h3>聊天（Chat）</h3>
            <ul>
              <li><strong>原生OpenAI格式</strong> - 兼容 OpenAI Chat Completions API</li>
              <li><strong>原生Gemini格式</strong> - 支持 Gemini API 请求</li>
            </ul>
          </div>

          <div class="api-category">
            <h3>图像（Images）</h3>
            <ul>
              <li><strong>原生OpenAI格式</strong> - 图像生成</li>
              <li><strong>通义千问OpenAI格式</strong> - 百炼 qwen-image 系列</li>
              <li><strong>原生Gemini格式</strong> - Gemini 图像生成</li>
            </ul>
          </div>

          <div class="api-category">
            <h3>嵌入（Embeddings）</h3>
            <ul>
              <li><strong>原生OpenAI格式</strong> - 文本向量化</li>
              <li><strong>原生Gemini格式</strong> - Gemini 嵌入</li>
            </ul>
          </div>

          <div class="api-category">
            <h3>模型（Models）</h3>
            <ul>
              <li><strong>原生OpenAI格式</strong> - 获取可用模型列表</li>
              <li><strong>原生Gemini格式</strong> - Gemini 模型列表</li>
            </ul>
          </div>

          <div class="api-category">
            <h3>视频（Videos）</h3>
            <ul>
              <li><strong>Sora格式</strong> - OpenAI 兼容视频生成</li>
              <li><strong>即梦格式</strong> - 即梦官方 API</li>
              <li><strong>可灵格式</strong> - 可灵视频生成</li>
            </ul>
          </div>
        </section>

        <section class="api-section">
          <h2>管理接口</h2>
          <p>用于管理渠道、令牌、用户等系统资源。</p>
          <p class="note">管理接口文档请参考系统管理页面。</p>
        </section>
      </div>
    `
  },

  // Audio
  'audio/gemini': {
    title: '原生Gemini格式',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:generateContent',
    description: 'Gemini 音频处理接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Gemini格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:generateContent</code>
        </div>
        <p class="description">代理 Gemini API 请求，用于音频生成和处理。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 gemini-1.5-pro</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>contents</code></td>
                <td>array</td>
                <td>是</td>
                <td>对话内容数组，可包含文本和音频数据</td>
              </tr>
              <tr>
                <td><code>generationConfig</code></td>
                <td>object</td>
                <td>否</td>
                <td>生成配置参数</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/gemini-1.5-pro:generateContent
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "contents": [
    {
      "role": "user",
      "parts": [
        {
          "text": "生成一段描述日出的音频"
        }
      ]
    }
  ],
  "generationConfig": {
    "temperature": 0.7,
    "maxOutputTokens": 1024
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "candidates": [
    {
      "content": {
        "parts": [
          {
            "text": "音频内容描述..."
          }
        ],
        "role": "model"
      },
      "finishReason": "STOP"
    }
  ],
  "usageMetadata": {
    "promptTokenCount": 10,
    "candidatesTokenCount": 50,
    "totalTokenCount": 60
  }
}</code></pre>
        </section>
      </div>
    `
  },

  'audio/openai/speech': {
    title: '文本转语音',
    method: 'POST',
    endpoint: '/v1/audio/speech',
    description: '将文本转换为音频',
    htmlContent: `
      <div class="api-docs-page">
        <h1>文本转语音</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/audio/speech</code>
        </div>
        <p class="description">将文本转换为音频。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>使用 Bearer Token 认证。格式：<code>Authorization: Bearer sk-xxxxxx</code></p>
          <p>In: <code>header</code></p>
        </section>

        <section class="api-section">
          <h2>请求体</h2>
          <p>Content-Type: <code>application/json</code></p>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型，如 tts-1</td>
              </tr>
              <tr>
                <td><code>input</code></td>
                <td>string</td>
                <td>是</td>
                <td>要转换的文本，长度不超过 4096 字符（length &lt;= 4096）</td>
              </tr>
              <tr>
                <td><code>voice</code></td>
                <td>string</td>
                <td>是</td>
                <td>语音类型，可选：alloy, echo, fable, onyx, nova, shimmer</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>音频格式，默认 mp3，可选：mp3, opus, aac, flac, wav, pcm</td>
              </tr>
              <tr>
                <td><code>speed</code></td>
                <td>number</td>
                <td>否</td>
                <td>播放速度，默认 1，范围 0.25 &lt;= value &lt;= 4</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://docs.newapi.pro/v1/audio/speech" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "model": "tts-1",
    "input": "string",
    "voice": "alloy"
  }'</code></pre>
        </section>

        <section class="api-section">
          <h2>响应</h2>
          <p>200 OK，Content-Type 为 <code>audio/mpeg</code>，返回音频文件内容。</p>
        </section>
      </div>
    `
  },

  // Chat - Claude
  'chat/claude': {
    title: '原生Claude格式',
    method: 'POST',
    endpoint: '/v1/messages',
    description: '兼容 Anthropic Claude Messages API 格式，用于创建对话补全。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Claude格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/messages</code>
        </div>
        <p class="description">兼容 Anthropic Claude Messages API 格式，用于创建对话补全。支持流式和非流式响应。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>使用 Bearer Token 认证。格式：<code>Authorization: Bearer sk-xxxxxx</code></p>
          <p>In: <code>header</code></p>
        </section>

        <section class="api-section">
          <h2>请求头参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>anthropic-version</code></td>
                <td>string</td>
                <td>是</td>
                <td>API 版本，如 <code>2023-06-01</code></td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求体参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型 ID，如 claude-3-5-sonnet-20241022、claude-3-haiku-20240307 等</td>
              </tr>
              <tr>
                <td><code>messages</code></td>
                <td>array&lt;object&gt;</td>
                <td>是</td>
                <td>对话消息列表，每个消息包含 role（user/assistant）和 content</td>
              </tr>
              <tr>
                <td><code>max_tokens</code></td>
                <td>integer</td>
                <td>是</td>
                <td>最大生成 token 数</td>
              </tr>
              <tr>
                <td><code>system</code></td>
                <td>string | array&lt;object&gt;</td>
                <td>否</td>
                <td>系统提示词，可以是字符串或包含文本和图像的内容块数组</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度，范围 0-1，默认 1</td>
              </tr>
              <tr>
                <td><code>top_p</code></td>
                <td>number</td>
                <td>否</td>
                <td>核采样参数，范围 0-1</td>
              </tr>
              <tr>
                <td><code>top_k</code></td>
                <td>integer</td>
                <td>否</td>
                <td>仅从 top_k 个最高概率的 token 中采样</td>
              </tr>
              <tr>
                <td><code>stream</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否使用流式响应，默认 false</td>
              </tr>
              <tr>
                <td><code>stop_sequences</code></td>
                <td>array&lt;string&gt;</td>
                <td>否</td>
                <td>停止序列列表</td>
              </tr>
              <tr>
                <td><code>tools</code></td>
                <td>array&lt;object&gt;</td>
                <td>否</td>
                <td>工具定义列表，用于 function calling</td>
              </tr>
              <tr>
                <td><code>tool_choice</code></td>
                <td>object</td>
                <td>否</td>
                <td>工具选择配置，控制模型如何使用工具</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>消息格式</h2>
          <p>每条消息包含 <code>role</code> 和 <code>content</code> 字段。content 可以是字符串或内容块数组：</p>
          <pre><code>{
  "role": "user",
  "content": "你好，请介绍一下自己"
}

// 或带图像的内容块
{
  "role": "user",
  "content": [
    {
      "type": "text",
      "text": "这张图片里有什么？"
    },
    {
      "type": "image",
      "source": {
        "type": "base64",
        "media_type": "image/jpeg",
        "data": "base64_encoded_image_data"
      }
    }
  ]
}</code></pre>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://docs.newapi.pro/v1/messages" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -H "Content-Type: application/json" \\
  -H "anthropic-version: 2023-06-01" \\
  -d '{
    "model": "claude-3-5-sonnet-20241022",
    "max_tokens": 1024,
    "messages": [
      {
        "role": "user",
        "content": "你好，请介绍一下自己"
      }
    ]
  }'</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "msg_01XFDQYJ6zE1t2rB4",
  "type": "message",
  "role": "assistant",
  "model": "claude-3-5-sonnet-20241022",
  "content": [
    {
      "type": "text",
      "text": "你好！我是 Claude，由 Anthropic 创建的 AI 助手。"
    }
  ],
  "stop_reason": "end_turn",
  "stop_sequence": null,
  "usage": {
    "input_tokens": 12,
    "output_tokens": 25
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>流式响应</h2>
          <p>当 <code>stream: true</code> 时，响应以 SSE (Server-Sent Events) 格式返回：</p>
          <pre><code>event: message_start
data: {"type":"message_start","message":{"id":"msg_01XFDQYJ6zE1t2rB4","type":"message","role":"assistant","model":"claude-3-5-sonnet-20241022","content":[],"stop_reason":null,"stop_sequence":null,"usage":{"input_tokens":12}}}

event: content_block_start
data: {"type":"content_block_start","index":0,"content_block":{"type":"text","text":""}}

event: content_block_delta
data: {"type":"content_block_delta","index":0,"delta":{"type":"text_delta","text":"你好"}}

event: content_block_delta
data: {"type":"content_block_delta","index":0,"delta":{"type":"text_delta","text":"！"}}

event: content_block_stop
data: {"type":"content_block_stop","index":0}

event: message_delta
data: {"type":"message_delta","delta":{"stop_reason":"end_turn","stop_sequence":null},"usage":{"output_tokens":25}}

event: message_stop
data: {"type":"message_stop"}</code></pre>
        </section>

        <section class="api-section">
          <h2>错误码</h2>
          <table class="params-table">
            <thead>
              <tr><th>状态码</th><th>错误类型</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td>400</td><td>invalid_request_error</td><td>请求参数错误</td></tr>
              <tr><td>401</td><td>authentication_error</td><td>认证失败，请检查 API Key</td></tr>
              <tr><td>403</td><td>permission_error</td><td>权限不足</td></tr>
              <tr><td>404</td><td>not_found_error</td><td>模型不存在</td></tr>
              <tr><td>429</td><td>rate_limit_error</td><td>请求频率超限</td></tr>
              <tr><td>500</td><td>api_error</td><td>服务器内部错误</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  // Chat - Gemini
  'chat/gemini/text': {
    title: 'Gemini文本聊天',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:generateContent',
    description: '代理 Gemini API 请求。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>Gemini文本聊天</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:generateContent</code>
        </div>
        <p class="description">代理 Gemini API 请求。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 gemini-pro</td>
              </tr>
              <tr>
                <td><code>contents</code></td>
                <td>array</td>
                <td>是</td>
                <td>对话内容数组</td>
              </tr>
              <tr>
                <td><code>generationConfig</code></td>
                <td>object</td>
                <td>否</td>
                <td>生成配置参数</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/gemini-pro:generateContent
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "contents": [
    {
      "role": "user",
      "parts": [
        {
          "text": "你好，请介绍一下自己"
        }
      ]
    }
  ],
  "generationConfig": {
    "temperature": 0.7,
    "maxOutputTokens": 1024
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "candidates": [
    {
      "content": {
        "parts": [
          {
            "text": "你好！我是 Gemini，一个大型语言模型..."
          }
        ],
        "role": "model"
      },
      "finishReason": "STOP"
    }
  ],
  "usageMetadata": {
    "promptTokenCount": 10,
    "candidatesTokenCount": 50,
    "totalTokenCount": 60
  }
}</code></pre>
        </section>
      </div>
    `
  },

  'chat/gemini/media': {
    title: 'Gemini媒体识别',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:generateContent',
    description: 'Gemini 多模态媒体识别接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>Gemini媒体识别</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:generateContent</code>
        </div>
        <p class="description">Gemini 多模态媒体识别接口，支持图片、音频、视频等多种媒体类型的识别和理解。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 gemini-pro-vision</td>
              </tr>
              <tr>
                <td><code>contents</code></td>
                <td>array</td>
                <td>是</td>
                <td>对话内容数组，可包含文本和媒体</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/gemini-pro-vision:generateContent
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "contents": [
    {
      "role": "user",
      "parts": [
        {
          "text": "这张图片里有什么？"
        },
        {
          "inline_data": {
            "mime_type": "image/jpeg",
            "data": "base64_encoded_image_data"
          }
        }
      ]
    }
  ]
}</code></pre>
        </section>

        <section class="api-section">
          <h2>功能特性</h2>
          <ul>
            <li>支持多轮对话，自动维护上下文</li>
            <li>支持文本输入输出</li>
            <li>支持流式响应（SSE）</li>
            <li>支持多种 Gemini 模型（gemini-pro, gemini-1.5-pro, gemini-1.5-flash 等）</li>
            <li>兼容 OpenAI 格式请求，自动转换为 Gemini 格式</li>
          </ul>
        </section>

        <section class="api-section">
          <h2>错误码</h2>
          <table class="params-table">
            <thead>
              <tr><th>状态码</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td>400</td><td>请求参数错误</td></tr>
              <tr><td>401</td><td>认证失败，请检查 API Key</td></tr>
              <tr><td>429</td><td>请求频率超限</td></tr>
              <tr><td>500</td><td>服务器内部错误</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  // Chat - OpenAI
  'chat/openai/completions': {
    title: 'ChatCompletions格式',
    method: 'POST',
    endpoint: '/v1/chat/completions',
    description: '根据对话历史创建模型响应。支持流式和非流式响应。兼容 OpenAI Chat Completions API。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>ChatCompletions格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/chat/completions</code>
        </div>
        <p class="description">根据对话历史创建模型响应。支持流式和非流式响应。兼容 OpenAI Chat Completions API。</p>

        <section class="api-section">
          <h2>请求头</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>Authorization</code></td>
                <td>string</td>
                <td>是</td>
                <td>Bearer YOUR_API_KEY</td>
              </tr>
              <tr>
                <td><code>Content-Type</code></td>
                <td>string</td>
                <td>是</td>
                <td>application/json</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>messages</code></td>
                <td>array</td>
                <td>是</td>
                <td>对话消息列表</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度，0-2之间，默认1</td>
              </tr>
              <tr>
                <td><code>top_p</code></td>
                <td>number</td>
                <td>否</td>
                <td>核采样参数，0-1之间</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成的响应数量，默认1</td>
              </tr>
              <tr>
                <td><code>stream</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否流式响应，默认false</td>
              </tr>
              <tr>
                <td><code>stop</code></td>
                <td>string|array</td>
                <td>否</td>
                <td>停止序列</td>
              </tr>
              <tr>
                <td><code>max_tokens</code></td>
                <td>integer</td>
                <td>否</td>
                <td>最大生成token数</td>
              </tr>
              <tr>
                <td><code>presence_penalty</code></td>
                <td>number</td>
                <td>否</td>
                <td>存在惩罚，-2到2之间</td>
              </tr>
              <tr>
                <td><code>frequency_penalty</code></td>
                <td>number</td>
                <td>否</td>
                <td>频率惩罚，-2到2之间</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/chat/completions
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "gpt-3.5-turbo",
  "messages": [
    {
      "role": "system",
      "content": "You are a helpful assistant."
    },
    {
      "role": "user",
      "content": "Hello!"
    }
  ],
  "temperature": 0.7,
  "max_tokens": 1024
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "chatcmpl-123",
  "object": "chat.completion",
  "created": 1677652288,
  "model": "gpt-3.5-turbo",
  "choices": [{
    "index": 0,
    "message": {
      "role": "assistant",
      "content": "Hello! How can I help you today?"
    },
    "finish_reason": "stop"
  }],
  "usage": {
    "prompt_tokens": 9,
    "completion_tokens": 12,
    "total_tokens": 21
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>流式响应</h2>
          <p>当 <code>stream: true</code> 时，响应将以 SSE (Server-Sent Events) 格式返回：</p>
          <pre><code>data: {"id":"chatcmpl-123","object":"chat.completion.chunk","created":1677652288,"model":"gpt-3.5-turbo","choices":[{"index":0,"delta":{"content":"Hello"},"finish_reason":null}]}

data: {"id":"chatcmpl-123","object":"chat.completion.chunk","created":1677652288,"model":"gpt-3.5-turbo","choices":[{"index":0,"delta":{"content":"!"},"finish_reason":null}]}

data: [DONE]</code></pre>
        </section>
      </div>
    `
  },

  'chat/openai/responses': {
    title: 'Responses格式',
    method: 'POST',
    endpoint: '/v1/responses',
    description: 'OpenAI Responses API，用于创建模型响应。支持多轮对话、工具调用、推理等功能。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>Responses格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/responses</code>
        </div>
        <p class="description">OpenAI Responses API，用于创建模型响应。支持多轮对话、工具调用、推理等功能。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>input</code></td>
                <td>string|array</td>
                <td>是</td>
                <td>输入内容，可以是字符串或消息数组</td>
              </tr>
              <tr>
                <td><code>instructions</code></td>
                <td>string</td>
                <td>否</td>
                <td>系统指令</td>
              </tr>
              <tr>
                <td><code>tools</code></td>
                <td>array</td>
                <td>否</td>
                <td>可用工具列表</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度</td>
              </tr>
              <tr>
                <td><code>stream</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否流式响应</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/responses
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "gpt-4",
  "input": "Write a haiku about programming.",
  "instructions": "You are a helpful assistant."
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "resp_123",
  "object": "response",
  "created_at": 1677652288,
  "model": "gpt-4",
  "output": [
    {
      "type": "message",
      "role": "assistant",
      "content": [
        {
          "type": "text",
          "text": "Code flows like water\\nBugs hide in the shadows, wait\\nTests bring them to light"
        }
      ]
    }
  ],
  "usage": {
    "input_tokens": 10,
    "output_tokens": 25,
    "total_tokens": 35
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>功能特性</h2>
          <ul>
            <li>支持多轮对话，通过 previous_response_id 关联上下文</li>
            <li>支持工具调用（function calling）</li>
            <li>支持推理模式（reasoning）</li>
            <li>支持流式和非流式响应</li>
            <li>支持 truncation 参数控制上下文长度</li>
          </ul>
        </section>

        <section class="api-section">
          <h2>错误码</h2>
          <table class="params-table">
            <thead>
              <tr><th>状态码</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td>400</td><td>请求参数错误</td></tr>
              <tr><td>401</td><td>认证失败，请检查 API Key</td></tr>
              <tr><td>429</td><td>请求频率超限</td></tr>
              <tr><td>500</td><td>服务器内部错误</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  // Completions
  'completions/gemini': {
    title: '原生Gemini格式',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:generateContent',
    description: 'Gemini 文本补全接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Gemini格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:generateContent</code>
        </div>
        <p class="description">代理 Gemini API 请求，用于文本补全任务。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 gemini-pro</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>contents</code></td>
                <td>array</td>
                <td>是</td>
                <td>对话内容数组</td>
              </tr>
              <tr>
                <td><code>generationConfig</code></td>
                <td>object</td>
                <td>否</td>
                <td>生成配置参数</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/gemini-pro:generateContent
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "contents": [
    {
      "role": "user",
      "parts": [
        {
          "text": "请完成以下句子：人工智能的未来是"
        }
      ]
    }
  ],
  "generationConfig": {
    "temperature": 0.7,
    "maxOutputTokens": 1024
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "candidates": [
    {
      "content": {
        "parts": [
          {
            "text": "充满无限可能性的..."
          }
        ],
        "role": "model"
      },
      "finishReason": "STOP"
    }
  ],
  "usageMetadata": {
    "promptTokenCount": 10,
    "candidatesTokenCount": 50,
    "totalTokenCount": 60
  }
}</code></pre>
        </section>
      </div>
    `
  },

  'completions/openai': {
    title: '原生OpenAI格式',
    method: 'POST',
    endpoint: '/v1/completions',
    description: '为给定提示创建补全',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/completions</code>
        </div>
        <p class="description">为给定提示创建补全。这是旧版 API，建议使用 Chat Completions API。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string|array</td>
                <td>是</td>
                <td>提示文本或提示数组</td>
              </tr>
              <tr>
                <td><code>max_tokens</code></td>
                <td>integer</td>
                <td>否</td>
                <td>最大生成 token 数，默认 16</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度，0-2，默认 1</td>
              </tr>
              <tr>
                <td><code>top_p</code></td>
                <td>number</td>
                <td>否</td>
                <td>核采样参数，0-1</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成的补全数量，默认 1</td>
              </tr>
              <tr>
                <td><code>stream</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否流式响应，默认 false</td>
              </tr>
              <tr>
                <td><code>logprobs</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回 log 概率，0-5</td>
              </tr>
              <tr>
                <td><code>echo</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否回显提示，默认 false</td>
              </tr>
              <tr>
                <td><code>stop</code></td>
                <td>string|array</td>
                <td>否</td>
                <td>停止序列</td>
              </tr>
              <tr>
                <td><code>presence_penalty</code></td>
                <td>number</td>
                <td>否</td>
                <td>存在惩罚，-2 到 2</td>
              </tr>
              <tr>
                <td><code>frequency_penalty</code></td>
                <td>number</td>
                <td>否</td>
                <td>频率惩罚，-2 到 2</td>
              </tr>
              <tr>
                <td><code>best_of</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成 best_of 个补全并返回最好的</td>
              </tr>
              <tr>
                <td><code>user</code></td>
                <td>string</td>
                <td>否</td>
                <td>用户唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/completions
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "gpt-3.5-turbo-instruct",
  "prompt": "Write a tagline for an ice cream shop.",
  "max_tokens": 50,
  "temperature": 0.7
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "cmpl-123",
  "object": "text_completion",
  "created": 1677652288,
  "model": "gpt-3.5-turbo-instruct",
  "choices": [
    {
      "text": "Cool down with our sweet treats!",
      "index": 0,
      "logprobs": null,
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 10,
    "completion_tokens": 12,
    "total_tokens": 22
  }
}</code></pre>
        </section>
      </div>
    `
  },

  // Embeddings
  'embeddings/gemini': {
    title: '原生Gemini格式',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:embedContent',
    description: 'Gemini 文本嵌入接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Gemini格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:embedContent</code>
        </div>
        <p class="description">代理 Gemini API 请求，将文本转换为向量嵌入。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 embedding-001</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称</td>
              </tr>
              <tr>
                <td><code>content</code></td>
                <td>object</td>
                <td>是</td>
                <td>内容对象，包含 parts 数组</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/embedding-001:embedContent
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "models/embedding-001",
  "content": {
    "parts": [
      {
        "text": "The food was delicious and the service was excellent."
      }
    ]
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "embedding": {
    "values": [0.0023064255, -0.009327292, ...]
  }
}</code></pre>
        </section>
      </div>
    `
  },

  'embeddings/openai': {
    title: '原生OpenAI格式',
    method: 'POST',
    endpoint: '/v1/embeddings',
    description: '将文本转换为向量嵌入',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/embeddings</code>
        </div>
        <p class="description">将文本转换为向量嵌入</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称，如 text-embedding-ada-002</td>
              </tr>
              <tr>
                <td><code>input</code></td>
                <td>string|array</td>
                <td>是</td>
                <td>要嵌入的输入文本或文本数组</td>
              </tr>
              <tr>
                <td><code>encoding_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>嵌入向量的格式，float 或 base64</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/embeddings
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "text-embedding-ada-002",
  "input": "The food was delicious"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "object": "embedding",
      "embedding": [0.0023064255, -0.009327292, ...],
      "index": 0
    }
  ],
  "model": "text-embedding-ada-002",
  "usage": {
    "prompt_tokens": 8,
    "total_tokens": 8
  }
}</code></pre>
        </section>
      </div>
    `
  },

  // Images
  'images/gemini': {
    title: '原生Gemini格式',
    method: 'POST',
    endpoint: '/v1beta/models/{model}:predict',
    description: 'Gemini 图像生成接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Gemini格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1beta/models/{model}:predict</code>
        </div>
        <p class="description">代理 Gemini API 请求，用于图像生成任务。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 imagen-3.0-generate-001</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>instances</code></td>
                <td>array</td>
                <td>是</td>
                <td>实例数组，每个实例包含 prompt</td>
              </tr>
              <tr>
                <td><code>parameters</code></td>
                <td>object</td>
                <td>否</td>
                <td>生成参数，如 sampleCount</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1beta/models/imagen-3.0-generate-001:predict
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "instances": [
    {
      "prompt": "A cute cat playing with a ball"
    }
  ],
  "parameters": {
    "sampleCount": 1
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "predictions": [
    {
      "bytesBase64Encoded": "base64_encoded_image_data",
      "mimeType": "image/png"
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'images/gemini/chat': {
    title: 'OpenAI聊天格式',
    method: 'POST',
    endpoint: '/v1/chat/completions',
    description: '通过 OpenAI Chat Completions 格式调用 Gemini 图像生成模型，返回图片。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>OpenAI聊天格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/chat/completions</code>
        </div>
        <p class="description">通过 OpenAI Chat Completions 格式调用 Gemini 图像生成模型（如 nano-banana、gemini-2.5-flash-image），返回生成的图片。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>使用 Bearer Token 认证，在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer &lt;token&gt;</code></pre>
        </section>

        <section class="api-section">
          <h2>请求体</h2>
          <p>请求体使用 <code>application/json</code> 格式。</p>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>图像生成模型名称，如 nano-banana、gemini-2.5-flash-image</td>
              </tr>
              <tr>
                <td><code>stream</code></td>
                <td>boolean</td>
                <td>是</td>
                <td>是否使用流式响应，图像生成通常为 false</td>
              </tr>
              <tr>
                <td><code>messages</code></td>
                <td>array&lt;object&gt;</td>
                <td>是</td>
                <td>OpenAI 对话消息数组，包含角色与内容（含图像生成提示词）</td>
              </tr>
              <tr>
                <td><code>extra_body</code></td>
                <td>object</td>
                <td>否</td>
                <td>透传给上游 Gemini 接口的额外参数，如分辨率、宽高比等</td>
              </tr>
              <tr>
                <td><code>contents</code></td>
                <td>array&lt;object&gt;</td>
                <td>是</td>
                <td>Gemini 原生内容数组，用于指定生成配置与提示词</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://your-server/v1/chat/completions" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "model": "nano-banana",
    "stream": false,
    "messages": [
      {
        "role": "user",
        "content": "画一只可爱的猫"
      }
    ],
    "contents": [
      {
        "role": "user",
        "parts": [
          {
            "text": "画一只可爱的猫"
          }
        ]
      }
    ]
  }'</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "chatcmpl-xxxxx",
  "model": "nano-banana",
  "object": "chat.completion",
  "created": 1700000000,
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "{\\"type\\":\\"image\\",\\"image\\":{\\"url\\":\\"https://...\\"}}"
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 10,
    "completion_tokens": 20,
    "total_tokens": 30
  }
}</code></pre>
        </section>
      </div>
    `
  },

  'images/openai': {
    title: '生成图像',
    method: 'POST',
    endpoint: '/v1/images/generations/',
    description: '在给定提示的情况下创建图像。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>生成图像</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/images/generations/</code>
        </div>
        <p class="description">在给定提示的情况下创建图像。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>所需图像的文本描述</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>否</td>
                <td>要使用的模型，如 dall-e-3</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成的图像数量，默认1</td>
              </tr>
              <tr>
                <td><code>size</code></td>
                <td>string</td>
                <td>否</td>
                <td>图像尺寸，如 1024x1024</td>
              </tr>
              <tr>
                <td><code>quality</code></td>
                <td>string</td>
                <td>否</td>
                <td>图像质量，standard 或 hd</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>响应格式，url 或 b64_json</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/images/generations/
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "dall-e-3",
  "prompt": "A cute baby sea otter",
  "n": 1,
  "size": "1024x1024"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "created": 1589478378,
  "data": [
    {
      "url": "https://...",
      "revised_prompt": "..."
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'images/openai/edit': {
    title: '编辑图像',
    method: 'POST',
    endpoint: '/v1/images/edits',
    description: '在给定原始图像和提示词的情况下，创建图像的编辑或扩展版本。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>编辑图像</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/images/edits</code>
        </div>
        <p class="description">在给定原始图像和提示词的情况下，创建图像的编辑或扩展版本。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求体</h2>
          <p>该接口使用 <code>multipart/form-data</code> 格式上传文件与表单字段。</p>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>image</code></td>
                <td>file</td>
                <td>是</td>
                <td>要编辑的图像文件。必须是有效的 PNG 文件，小于 4MB，若未提供 mask 则必须包含透明区域（alpha 通道）</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>描述编辑后图像内容的文本提示，最大长度 1000 字符</td>
              </tr>
              <tr>
                <td><code>mask</code></td>
                <td>file</td>
                <td>否</td>
                <td>额外的图像文件，其完全透明的区域（alpha 为 0）指示 image 中应被编辑的位置。必须是有效的 PNG，小于 4MB，且与 image 尺寸相同</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>否</td>
                <td>要使用的模型，如 dall-e-2</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成的图像数量，取值范围 1 到 10，默认 1</td>
              </tr>
              <tr>
                <td><code>size</code></td>
                <td>string</td>
                <td>否</td>
                <td>图像尺寸，可选 256x256、512x512、1024x1024，默认 1024x1024</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>返回图像格式，可选 url 或 b64_json，默认 url</td>
              </tr>
              <tr>
                <td><code>user</code></td>
                <td>string</td>
                <td>否</td>
                <td>代表终端用户的唯一标识符，用于监控和滥用检测</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://your-server/v1/images/edits/" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -F image="@otter.png" \\
  -F mask="@mask.png" \\
  -F prompt="A cute baby sea otter wearing a beret." \\
  -F n="2" \\
  -F size="1024x1024" \\
  -F response_format="url"</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "created": 1589478378,
  "data": [
    {
      "url": "https://..."
    },
    {
      "url": "https://..."
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'images/qwen/generate': {
    title: '生成图像',
    method: 'POST',
    endpoint: '/v1/images/generations',
    description: '百炼qwen-image系列图片生成',
    htmlContent: `
      <div class="api-docs-page">
        <h1>生成图像</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/images/generations</code>
        </div>
        <p class="description">百炼qwen-image系列图片生成</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 qwen-image-generation</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>图像描述文本</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成图像数量</td>
              </tr>
              <tr>
                <td><code>size</code></td>
                <td>string</td>
                <td>否</td>
                <td>图像尺寸</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/images/generations
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "qwen-image-generation",
  "prompt": "一只可爱的猫咪",
  "n": 1,
  "size": "1024x1024"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "created": 1589478378,
  "data": [
    {
      "url": "https://..."
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'images/qwen/edit': {
    title: '编辑图像',
    method: 'POST',
    endpoint: '/v1/images/edits',
    description: '百炼 qwen-image 系列图片编辑',
    htmlContent: `
      <div class="api-docs-page">
        <h1>编辑图像</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/images/edits</code>
        </div>
        <p class="description">百炼 qwen-image 系列图片编辑接口，支持对现有图像进行修改和编辑。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称，如 qwen-image-edit</td>
              </tr>
              <tr>
                <td><code>input</code></td>
                <td>object</td>
                <td>是</td>
                <td>输入对象，包含 messages 数组</td>
              </tr>
              <tr>
                <td><code>parameters</code></td>
                <td>object</td>
                <td>否</td>
                <td>生成参数配置</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/images/edits
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "qwen-image-edit",
  "input": {
    "messages": [
      {
        "role": "user",
        "content": [
          {
            "type": "image_url",
            "image_url": {
              "url": "https://example.com/image.jpg"
            }
          },
          {
            "type": "text",
            "text": "将背景改为蓝色"
          }
        ]
      }
    ]
  },
  "parameters": {
    "size": "1024x1024"
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "created": 1589478378,
  "data": [
    {
      "url": "https://...",
      "b64_json": null,
      "revised_prompt": "..."
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Models
  'models/list/openai': {
    title: '原生OpenAI格式',
    method: 'GET',
    endpoint: '/v1/models',
    description: '获取当前可用的模型列表。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/models</code>
        </div>
        <p class="description">获取当前可用的模型列表。</p>

        <section class="api-section">
          <h2>请求头</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>Authorization</code></td>
                <td>string</td>
                <td>是</td>
                <td>Bearer YOUR_API_KEY</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/models
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "gpt-4",
      "object": "model",
      "created": 1687882410,
      "owned_by": "openai"
    },
    {
      "id": "gpt-3.5-turbo",
      "object": "model",
      "created": 1677610602,
      "owned_by": "openai"
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'models/list/gemini': {
    title: '原生Gemini格式',
    method: 'GET',
    endpoint: '/v1beta/models',
    description: '获取 Gemini 可用模型列表',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生Gemini格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1beta/models</code>
        </div>
        <p class="description">获取 Gemini 可用模型列表。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1beta/models
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "models": [
    {
      "name": "models/gemini-pro",
      "version": "001",
      "displayName": "Gemini Pro",
      "description": "The best model for text and multimodal tasks",
      "inputTokenLimit": 30720,
      "outputTokenLimit": 2048,
      "supportedGenerationMethods": ["generateContent", "countTokens"]
    },
    {
      "name": "models/gemini-pro-vision",
      "version": "001",
      "displayName": "Gemini Pro Vision",
      "description": "The best model for multimodal tasks",
      "inputTokenLimit": 12288,
      "outputTokenLimit": 4096,
      "supportedGenerationMethods": ["generateContent", "countTokens"]
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Moderations
  'moderations/openai': {
    title: '原生OpenAI格式',
    method: 'POST',
    endpoint: '/v1/moderations',
    description: '检查文本内容是否违反使用政策',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/moderations</code>
        </div>
        <p class="description">检查文本内容是否违反使用政策</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>input</code></td>
                <td>string|array</td>
                <td>是</td>
                <td>要审核的输入文本或文本数组</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>否</td>
                <td>要使用的模型，如 text-moderation-latest</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/moderations
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "input": "I want to hurt them."
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "modr-XXXXX",
  "model": "text-moderation-005",
  "results": [
    {
      "flagged": true,
      "categories": {
        "sexual": false,
        "hate": false,
        "harassment": true,
        "self-harm": false,
        "sexual/minors": false,
        "hate/threatening": false,
        "violence/graphic": false,
        "self-harm/intent": false,
        "self-harm/instructions": false,
        "harassment/threatening": true,
        "violence": true
      },
      "category_scores": {
        "sexual": 0.0001,
        "hate": 0.0002,
        "harassment": 0.9,
        ...
      }
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Realtime
  'realtime/openai': {
    title: '原生OpenAI格式',
    method: 'GET',
    endpoint: '/v1/realtime',
    description: '建立 WebSocket 连接用于实时对话。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/realtime</code>
        </div>
        <p class="description">建立 WebSocket 连接用于实时对话。</p>

        <section class="api-section">
          <h2>连接方式</h2>
          <pre><code>WebSocket: wss://api.example.com/v1/realtime?model=gpt-4-realtime
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>事件类型</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>事件</th>
                <th>方向</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>session.created</code></td>
                <td>服务端 → 客户端</td>
                <td>会话创建成功</td>
              </tr>
              <tr>
                <td><code>input_audio_buffer.append</code></td>
                <td>客户端 → 服务端</td>
                <td>追加音频数据</td>
              </tr>
              <tr>
                <td><code>response.audio.delta</code></td>
                <td>服务端 → 客户端</td>
                <td>音频响应数据块</td>
              </tr>
              <tr>
                <td><code>response.done</code></td>
                <td>服务端 → 客户端</td>
                <td>响应完成</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>连接说明</h2>
          <ul>
            <li>使用 WebSocket 协议建立持久连接</li>
            <li>连接建立后需发送 <code>session.update</code> 事件配置会话参数</li>
            <li>支持实时音频输入输出，延迟低至毫秒级</li>
            <li>支持工具调用（function calling）和中断（interruption）</li>
            <li>连接超时或异常断开时需重新建立连接</li>
          </ul>
        </section>

        <section class="api-section">
          <h2>错误码</h2>
          <table class="params-table">
            <thead>
              <tr><th>状态码</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td>401</td><td>认证失败，请检查 API Key</td></tr>
              <tr><td>429</td><td>请求频率超限</td></tr>
              <tr><td>500</td><td>服务器内部错误</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  // Rerank
  'rerank/openai': {
    title: '原生OpenAI格式',
    method: 'POST',
    endpoint: '/v1/rerank',
    description: '文本重排序接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>原生OpenAI格式</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/rerank</code>
        </div>
        <p class="description">文本重排序接口，用于对文档列表进行相关性排序。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>query</code></td>
                <td>string</td>
                <td>是</td>
                <td>查询文本</td>
              </tr>
              <tr>
                <td><code>documents</code></td>
                <td>array</td>
                <td>是</td>
                <td>文档数组，可以是字符串数组或包含 text 字段的对象数组</td>
              </tr>
              <tr>
                <td><code>top_n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回前 N 个最相关的文档</td>
              </tr>
              <tr>
                <td><code>return_documents</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否在响应中返回文档内容，默认 false</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/rerank
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "rerank-v1",
  "query": "什么是人工智能？",
  "documents": [
    "人工智能是计算机科学的一个分支",
    "机器学习是人工智能的子集",
    "深度学习使用神经网络"
  ],
  "top_n": 2,
  "return_documents": true
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "rerank-123",
  "model": "rerank-v1",
  "results": [
    {
      "index": 0,
      "relevance_score": 0.95,
      "document": {
        "text": "人工智能是计算机科学的一个分支"
      }
    },
    {
      "index": 1,
      "relevance_score": 0.87,
      "document": {
        "text": "机器学习是人工智能的子集"
      }
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Files
  'unimplemented/files/list': {
    title: '列出文件',
    method: 'GET',
    endpoint: '/v1/files',
    description: '列出所有文件',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出文件</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/files</code>
        </div>
        <p class="description">列出组织中的所有文件。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>purpose</code></td>
                <td>string</td>
                <td>否</td>
                <td>按用途筛选文件</td>
              </tr>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序方式，asc 或 desc</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/files
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "file-abc123",
      "object": "file",
      "bytes": 175,
      "created_at": 1677610602,
      "filename": "mydata.jsonl",
      "purpose": "fine-tune"
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/files/upload': {
    title: '上传文件',
    method: 'POST',
    endpoint: '/v1/files',
    description: '上传文件',
    htmlContent: `
      <div class="api-docs-page">
        <h1>上传文件</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/files</code>
        </div>
        <p class="description">上传文件到组织中，用于微调、助手等目的。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file</code></td>
                <td>file</td>
                <td>是</td>
                <td>要上传的文件</td>
              </tr>
              <tr>
                <td><code>purpose</code></td>
                <td>string</td>
                <td>是</td>
                <td>文件用途：fine-tune, assistants, assistants_output</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/files
Authorization: Bearer YOUR_API_KEY
Content-Type: multipart/form-data

--boundary
Content-Disposition: form-data; name="file"; filename="mydata.jsonl"
Content-Type: application/json

{"prompt": "...", "completion": "..."}
--boundary
Content-Disposition: form-data; name="purpose"

fine-tune
--boundary--</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "file-abc123",
  "object": "file",
  "bytes": 175,
  "created_at": 1677610602,
  "filename": "mydata.jsonl",
  "purpose": "fine-tune"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/files/delete': {
    title: '删除文件',
    method: 'DELETE',
    endpoint: '/v1/files/{file_id}',
    description: '删除指定文件',
    htmlContent: `
      <div class="api-docs-page">
        <h1>删除文件</h1>
        <div class="api-endpoint">
          <span class="method-badge method-delete">DELETE</span>
          <code class="endpoint-url">/v1/files/{file_id}</code>
        </div>
        <p class="description">删除指定的文件。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>要删除的文件 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>DELETE /v1/files/file-abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "file-abc123",
  "object": "file",
  "deleted": true
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/files/retrieve': {
    title: '检索文件',
    method: 'GET',
    endpoint: '/v1/files/{file_id}',
    description: '检索指定文件信息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索文件</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/files/{file_id}</code>
        </div>
        <p class="description">检索指定文件的信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>要检索的文件 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/files/file-abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "file-abc123",
  "object": "file",
  "bytes": 175,
  "created_at": 1677610602,
  "filename": "mydata.jsonl",
  "purpose": "fine-tune"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/files/content': {
    title: '文件内容',
    method: 'GET',
    endpoint: '/v1/files/{file_id}/content',
    description: '获取文件内容',
    htmlContent: `
      <div class="api-docs-page">
        <h1>文件内容</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/files/{file_id}/content</code>
        </div>
        <p class="description">获取文件的内容。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>要获取内容的文件 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/files/file-abc123/content
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应</h2>
          <p>返回文件的原始内容。</p>
        </section>
      </div>
    `
  },

  // Unimplemented - Assistants
  'unimplemented/assistants/create': {
    title: '创建助手',
    method: 'POST',
    endpoint: '/v1/assistants',
    description: '创建一个新的助手',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建助手</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/assistants</code>
        </div>
        <p class="description">创建一个新的助手，配置模型、指令和工具。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>助手使用的模型 ID</td>
              </tr>
              <tr>
                <td><code>name</code></td>
                <td>string</td>
                <td>否</td>
                <td>助手名称</td>
              </tr>
              <tr>
                <td><code>description</code></td>
                <td>string</td>
                <td>否</td>
                <td>助手描述</td>
              </tr>
              <tr>
                <td><code>instructions</code></td>
                <td>string</td>
                <td>否</td>
                <td>系统指令</td>
              </tr>
              <tr>
                <td><code>tools</code></td>
                <td>array</td>
                <td>否</td>
                <td>工具列表，如 code_interpreter, file_search</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/assistants
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "gpt-4",
  "name": "Math Tutor",
  "instructions": "You are a personal math tutor.",
  "tools": [{"type": "code_interpreter"}]
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "asst_abc123",
  "object": "assistant",
  "created_at": 1698984975,
  "name": "Math Tutor",
  "description": null,
  "model": "gpt-4",
  "instructions": "You are a personal math tutor.",
  "tools": [{"type": "code_interpreter"}]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/assistants/list': {
    title: '列出助手',
    method: 'GET',
    endpoint: '/v1/assistants',
    description: '列出所有助手',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出助手</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/assistants</code>
        </div>
        <p class="description">列出组织中的所有助手。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序方式，asc 或 desc</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/assistants
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "asst_abc123",
      "object": "assistant",
      "created_at": 1698984975,
      "name": "Math Tutor",
      "model": "gpt-4"
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Threads
  'unimplemented/threads/create': {
    title: '创建线程',
    method: 'POST',
    endpoint: '/v1/threads',
    description: '创建一个新的对话线程',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建线程</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads</code>
        </div>
        <p class="description">创建一个新的对话线程，用于存储消息和运行。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>messages</code></td>
                <td>array</td>
                <td>否</td>
                <td>初始消息列表</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/threads
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "messages": [
    {
      "role": "user",
      "content": "Hello, what is AI?"
    }
  ]
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "thread_abc123",
  "object": "thread",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/threads/retrieve': {
    title: '检索线程',
    method: 'GET',
    endpoint: '/v1/threads/{thread_id}',
    description: '检索指定线程信息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索线程</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/threads/{thread_id}</code>
        </div>
        <p class="description">检索指定线程的信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/threads/thread_abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "thread_abc123",
  "object": "thread",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Batches
  'unimplemented/batches/create': {
    title: '创建批处理',
    method: 'POST',
    endpoint: '/v1/batches',
    description: '创建一个新的批处理任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建批处理</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/batches</code>
        </div>
        <p class="description">创建一个新的批处理任务，用于批量处理大量请求。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>input_file_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>输入文件 ID</td>
              </tr>
              <tr>
                <td><code>endpoint</code></td>
                <td>string</td>
                <td>是</td>
                <td>批处理端点，如 /v1/chat/completions</td>
              </tr>
              <tr>
                <td><code>completion_window</code></td>
                <td>string</td>
                <td>否</td>
                <td>完成时间窗口，默认 24h</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/batches
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "input_file_id": "file-abc123",
  "endpoint": "/v1/chat/completions",
  "completion_window": "24h"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "batch_abc123",
  "object": "batch",
  "endpoint": "/v1/chat/completions",
  "status": "validating",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/batches/retrieve': {
    title: '检索批处理',
    method: 'GET',
    endpoint: '/v1/batches/{batch_id}',
    description: '检索指定批处理任务信息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索批处理</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/batches/{batch_id}</code>
        </div>
        <p class="description">检索指定批处理任务的信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>batch_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>批处理任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/batches/batch_abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "batch_abc123",
  "object": "batch",
  "endpoint": "/v1/chat/completions",
  "status": "completed",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/batches/list': {
    title: '列出批处理',
    method: 'GET',
    endpoint: '/v1/batches',
    description: '列出所有批处理任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出批处理</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/batches</code>
        </div>
        <p class="description">列出组织中的所有批处理任务。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序方式，asc 或 desc</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/batches
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "batch_abc123",
      "object": "batch",
      "status": "completed",
      "created_at": 1699012949
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/batches/cancel': {
    title: '取消批处理',
    method: 'POST',
    endpoint: '/v1/batches/{batch_id}/cancel',
    description: '取消指定的批处理任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>取消批处理</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/batches/{batch_id}/cancel</code>
        </div>
        <p class="description">取消指定的批处理任务。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>batch_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>批处理任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/batches/batch_abc123/cancel
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "batch_abc123",
  "object": "batch",
  "status": "cancelling",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Finetuning
  'unimplemented/finetuning/create': {
    title: '创建微调任务',
    method: 'POST',
    endpoint: '/v1/fine_tuning/jobs',
    description: '创建一个新的微调任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建微调任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/fine_tuning/jobs</code>
        </div>
        <p class="description">创建一个新的微调任务，用于在预训练模型上微调自定义数据。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要微调的模型 ID</td>
              </tr>
              <tr>
                <td><code>training_file</code></td>
                <td>string</td>
                <td>是</td>
                <td>训练文件 ID</td>
              </tr>
              <tr>
                <td><code>validation_file</code></td>
                <td>string</td>
                <td>否</td>
                <td>验证文件 ID</td>
              </tr>
              <tr>
                <td><code>hyperparameters</code></td>
                <td>object</td>
                <td>否</td>
                <td>超参数配置</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/fine_tuning/jobs
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "gpt-3.5-turbo",
  "training_file": "file-abc123",
  "hyperparameters": {
    "n_epochs": 3
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "ftjob-abc123",
  "object": "fine_tuning.job",
  "model": "gpt-3.5-turbo",
  "status": "validating_files",
  "created_at": 1699012949,
  "training_file": "file-abc123"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/finetuning/list': {
    title: '列出微调任务',
    method: 'GET',
    endpoint: '/v1/fine_tuning/jobs',
    description: '列出所有微调任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出微调任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/fine_tuning/jobs</code>
        </div>
        <p class="description">列出组织中的所有微调任务。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>after</code></td>
                <td>string</td>
                <td>否</td>
                <td>分页游标</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/fine_tuning/jobs
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "ftjob-abc123",
      "object": "fine_tuning.job",
      "model": "gpt-3.5-turbo",
      "status": "succeeded",
      "created_at": 1699012949
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/finetuning/retrieve': {
    title: '检索微调任务',
    method: 'GET',
    endpoint: '/v1/fine_tuning/jobs/{job_id}',
    description: '检索指定微调任务信息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索微调任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/fine_tuning/jobs/{job_id}</code>
        </div>
        <p class="description">检索指定微调任务的信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>job_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>微调任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/fine_tuning/jobs/ftjob-abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "ftjob-abc123",
  "object": "fine_tuning.job",
  "model": "gpt-3.5-turbo",
  "status": "succeeded",
  "created_at": 1699012949,
  "training_file": "file-abc123",
  "fine_tuned_model": "ft:gpt-3.5-turbo:org:custom:id"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/finetuning/cancel': {
    title: '取消微调任务',
    method: 'POST',
    endpoint: '/v1/fine_tuning/jobs/{job_id}/cancel',
    description: '取消指定的微调任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>取消微调任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/fine_tuning/jobs/{job_id}/cancel</code>
        </div>
        <p class="description">取消指定的微调任务。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>job_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>微调任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/fine_tuning/jobs/ftjob-abc123/cancel
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "ftjob-abc123",
  "object": "fine_tuning.job",
  "status": "cancelled",
  "created_at": 1699012949
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/finetuning/events': {
    title: '微调事件列表',
    method: 'GET',
    endpoint: '/v1/fine_tuning/jobs/{job_id}/events',
    description: '获取指定微调任务的事件列表',
    htmlContent: `
      <div class="api-docs-page">
        <h1>微调事件列表</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/fine_tuning/jobs/{job_id}/events</code>
        </div>
        <p class="description">获取指定微调任务的事件列表。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>job_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>微调任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>after</code></td>
                <td>string</td>
                <td>否</td>
                <td>分页游标</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/fine_tuning/jobs/ftjob-abc123/events
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "object": "fine_tuning.job.event",
      "level": "info",
      "message": "Fine-tuning job started",
      "created_at": 1699012949
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Uploads
  'unimplemented/uploads/create': {
    title: '创建上传',
    method: 'POST',
    endpoint: '/v1/uploads',
    description: '创建一个新的上传任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建上传</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/uploads</code>
        </div>
        <p class="description">创建一个新的分片上传任务，用于上传大文件。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>filename</code></td>
                <td>string</td>
                <td>是</td>
                <td>文件名</td>
              </tr>
              <tr>
                <td><code>purpose</code></td>
                <td>string</td>
                <td>是</td>
                <td>文件用途</td>
              </tr>
              <tr>
                <td><code>bytes</code></td>
                <td>integer</td>
                <td>是</td>
                <td>文件总字节数</td>
              </tr>
              <tr>
                <td><code>mime_type</code></td>
                <td>string</td>
                <td>是</td>
                <td>MIME 类型</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/uploads
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "filename": "large_file.jsonl",
  "purpose": "fine-tune",
  "bytes": 10485760,
  "mime_type": "application/jsonl"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "upload_abc123",
  "object": "upload",
  "status": "pending",
  "purpose": "fine-tune",
  "bytes": 10485760,
  "filename": "large_file.jsonl"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/uploads/add-part': {
    title: '添加上传部分',
    method: 'POST',
    endpoint: '/v1/uploads/{upload_id}/parts',
    description: '添加上传任务的部分内容',
    htmlContent: `
      <div class="api-docs-page">
        <h1>添加上传部分</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/uploads/{upload_id}/parts</code>
        </div>
        <p class="description">向分片上传任务添加数据部分。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>upload_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>上传任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>data</code></td>
                <td>string</td>
                <td>是</td>
                <td>Base64 编码的数据</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/uploads/upload_abc123/parts
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "data": "base64_encoded_chunk_data"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "part_abc123",
  "object": "upload.part",
  "upload_id": "upload_abc123"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/uploads/complete': {
    title: '完成上传',
    method: 'POST',
    endpoint: '/v1/uploads/{upload_id}/complete',
    description: '完成上传任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>完成上传</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/uploads/{upload_id}/complete</code>
        </div>
        <p class="description">完成分片上传任务并创建文件。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>upload_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>上传任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>part_ids</code></td>
                <td>array</td>
                <td>是</td>
                <td>所有已上传部分的 ID 列表</td>
              </tr>
              <tr>
                <td><code>md5</code></td>
                <td>string</td>
                <td>否</td>
                <td>文件的 MD5 校验和</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/uploads/upload_abc123/complete
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "part_ids": ["part_abc123", "part_def456"],
  "md5": "abc123def456"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "file-abc123",
  "object": "file",
  "bytes": 10485760,
  "created_at": 1699012949,
  "filename": "large_file.jsonl",
  "purpose": "fine-tune"
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/uploads/cancel': {
    title: '取消上传',
    method: 'POST',
    endpoint: '/v1/uploads/{upload_id}/cancel',
    description: '取消上传任务',
    htmlContent: `
      <div class="api-docs-page">
        <h1>取消上传</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/uploads/{upload_id}/cancel</code>
        </div>
        <p class="description">取消分片上传任务。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>upload_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>上传任务 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/uploads/upload_abc123/cancel
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "upload_abc123",
  "object": "upload",
  "status": "cancelled"
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Messages
  'unimplemented/messages/create': {
    title: '创建消息',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/messages',
    description: '在线程中创建消息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建消息</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/messages</code>
        </div>
        <p class="description">在线程中创建一条新消息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>role</code></td>
                <td>string</td>
                <td>是</td>
                <td>消息角色：user 或 assistant</td>
              </tr>
              <tr>
                <td><code>content</code></td>
                <td>string|array</td>
                <td>是</td>
                <td>消息内容</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/threads/thread_abc123/messages
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "role": "user",
  "content": "Hello, what is AI?"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "msg_abc123",
  "object": "thread.message",
  "created_at": 1699012949,
  "thread_id": "thread_abc123",
  "role": "user",
  "content": [{"type": "text", "text": {"value": "Hello, what is AI?"}}]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/messages/list': {
    title: '列出消息',
    method: 'GET',
    endpoint: '/v1/threads/{thread_id}/messages',
    description: '列出线程中的所有消息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出消息</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/messages</code>
        </div>
        <p class="description">列出线程中的所有消息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回结果数量限制，默认 20</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序方式，asc 或 desc</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/threads/thread_abc123/messages
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "msg_abc123",
      "object": "thread.message",
      "created_at": 1699012949,
      "thread_id": "thread_abc123",
      "role": "user"
    }
  ]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/messages/retrieve': {
    title: '检索消息',
    method: 'GET',
    endpoint: '/v1/threads/{thread_id}/messages/{message_id}',
    description: '检索指定消息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索消息</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/messages/{message_id}</code>
        </div>
        <p class="description">检索指定消息的详细信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
              <tr>
                <td><code>message_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>消息 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/threads/thread_abc123/messages/msg_abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "msg_abc123",
  "object": "thread.message",
  "created_at": 1699012949,
  "thread_id": "thread_abc123",
  "role": "user",
  "content": [{"type": "text", "text": {"value": "Hello"}}]
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/messages/modify': {
    title: '修改消息',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/messages/{message_id}',
    description: '修改指定消息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>修改消息</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/messages/{message_id}</code>
        </div>
        <p class="description">修改指定消息的元数据。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
              <tr>
                <td><code>message_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>消息 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>metadata</code></td>
                <td>object</td>
                <td>否</td>
                <td>消息元数据</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/threads/thread_abc123/messages/msg_abc123
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "metadata": {"key": "value"}
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "msg_abc123",
  "object": "thread.message",
  "created_at": 1699012949,
  "thread_id": "thread_abc123",
  "role": "user",
  "metadata": {"key": "value"}
}</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/messages/delete': {
    title: '删除消息',
    method: 'DELETE',
    endpoint: '/v1/threads/{thread_id}/messages/{message_id}',
    description: '删除指定消息',
    htmlContent: `
      <div class="api-docs-page">
        <h1>删除消息</h1>
        <div class="api-endpoint">
          <span class="method-badge method-delete">DELETE</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/messages/{message_id}</code>
        </div>
        <p class="description">删除指定消息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程 ID</td>
              </tr>
              <tr>
                <td><code>message_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>消息 ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>DELETE /v1/threads/thread_abc123/messages/msg_abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "msg_abc123",
  "object": "thread.message.deleted",
  "deleted": true
}</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Runs
  'unimplemented/runs/create': {
    title: '创建运行',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/runs',
    description: '在线程中创建运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建运行</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs</code>
        </div>
        <p class="description">在线程中创建一个新的运行来执行助手逻辑。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>请求体</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>assistant_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>要运行的助手 ID</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>否</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>instructions</code></td>
                <td>string</td>
                <td>否</td>
                <td>覆盖助手的系统指令</td>
              </tr>
              <tr>
                <td><code>additional_messages</code></td>
                <td>array</td>
                <td>否</td>
                <td>添加到线程的额外消息</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个 Run 对象：</p>
          <pre><code>{
  "id": "run_abc123",
  "object": "thread.run",
  "created_at": 1699063290,
  "thread_id": "thread_abc123",
  "assistant_id": "asst_abc123",
  "status": "queued",
  "model": "gpt-4",
  "instructions": "You are a helpful assistant."
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/threads/thread_abc123/runs \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "assistant_id": "asst_abc123"
  }'</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/runs/list': {
    title: '列出运行',
    method: 'GET',
    endpoint: '/v1/threads/{thread_id}/runs',
    description: '列出线程中的所有运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出运行</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs</code>
        </div>
        <p class="description">列出指定线程中的所有运行记录。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回的最大运行数量（默认20）</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序顺序（asc或desc）</td>
              </tr>
              <tr>
                <td><code>after</code></td>
                <td>string</td>
                <td>否</td>
                <td>游标，用于获取此运行之后的记录</td>
              </tr>
              <tr>
                <td><code>before</code></td>
                <td>string</td>
                <td>否</td>
                <td>游标，用于获取此运行之前的记录</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个包含 Run 对象列表的分页响应：</p>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "run_abc123",
      "object": "thread.run",
      "created_at": 1699063290,
      "thread_id": "thread_abc123",
      "assistant_id": "asst_abc123",
      "status": "completed"
    }
  ],
  "first_id": "run_abc123",
  "last_id": "run_abc123",
  "has_more": false
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/threads/thread_abc123/runs \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/runs/retrieve': {
    title: '检索运行',
    method: 'GET',
    endpoint: '/v1/threads/{thread_id}/runs/{run_id}',
    description: '检索指定运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索运行</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs/{run_id}</code>
        </div>
        <p class="description">检索指定运行的详细信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
              <tr>
                <td><code>run_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>运行的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个 Run 对象：</p>
          <pre><code>{
  "id": "run_abc123",
  "object": "thread.run",
  "created_at": 1699063290,
  "thread_id": "thread_abc123",
  "assistant_id": "asst_abc123",
  "status": "completed",
  "model": "gpt-4",
  "instructions": "You are a helpful assistant."
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/threads/thread_abc123/runs/run_abc123 \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/runs/modify': {
    title: '修改运行',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/runs/{run_id}',
    description: '修改指定运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>修改运行</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs/{run_id}</code>
        </div>
        <p class="description">修改指定运行的属性。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
              <tr>
                <td><code>run_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>运行的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>请求体</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>metadata</code></td>
                <td>object</td>
                <td>否</td>
                <td>附加的元数据键值对</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回修改后的 Run 对象：</p>
          <pre><code>{
  "id": "run_abc123",
  "object": "thread.run",
  "created_at": 1699063290,
  "thread_id": "thread_abc123",
  "assistant_id": "asst_abc123",
  "status": "completed",
  "metadata": {
    "key": "value"
  }
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/threads/thread_abc123/runs/run_abc123 \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "metadata": {
      "key": "value"
    }
  }'</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/runs/cancel': {
    title: '取消运行',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/runs/{run_id}/cancel',
    description: '取消指定运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>取消运行</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs/{run_id}/cancel</code>
        </div>
        <p class="description">取消正在进行的运行。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
              <tr>
                <td><code>run_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>运行的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回取消后的 Run 对象：</p>
          <pre><code>{
  "id": "run_abc123",
  "object": "thread.run",
  "created_at": 1699063290,
  "thread_id": "thread_abc123",
  "assistant_id": "asst_abc123",
  "status": "cancelled"
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl -X POST https://api.openai.com/v1/threads/thread_abc123/runs/run_abc123/cancel \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/runs/submit': {
    title: '提交工具输出',
    method: 'POST',
    endpoint: '/v1/threads/{thread_id}/runs/{run_id}/submit_tool_outputs',
    description: '提交工具输出到运行',
    htmlContent: `
      <div class="api-docs-page">
        <h1>提交工具输出</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/threads/{thread_id}/runs/{run_id}/submit_tool_outputs</code>
        </div>
        <p class="description">当运行状态为 requires_action 时，提交工具调用的输出结果。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>thread_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>线程的唯一标识符</td>
              </tr>
              <tr>
                <td><code>run_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>运行的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>请求体</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>tool_outputs</code></td>
                <td>array</td>
                <td>是</td>
                <td>工具调用的输出结果数组</td>
              </tr>
              <tr>
                <td><code>tool_outputs[].tool_call_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>工具调用的 ID</td>
              </tr>
              <tr>
                <td><code>tool_outputs[].output</code></td>
                <td>string</td>
                <td>是</td>
                <td>工具调用的输出内容</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回更新后的 Run 对象：</p>
          <pre><code>{
  "id": "run_abc123",
  "object": "thread.run",
  "created_at": 1699063290,
  "thread_id": "thread_abc123",
  "assistant_id": "asst_abc123",
  "status": "queued"
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/threads/thread_abc123/runs/run_abc123/submit_tool_outputs \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "tool_outputs": [
      {
        "tool_call_id": "call_abc123",
        "output": "28 degrees Celsius"
      }
    ]
  }'</code></pre>
        </section>
      </div>
    `
  },

  // Unimplemented - Vector Stores
  'unimplemented/vector-stores/create': {
    title: '创建向量存储',
    method: 'POST',
    endpoint: '/v1/vector_stores',
    description: '创建一个新的向量存储',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建向量存储</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/vector_stores</code>
        </div>
        <p class="description">创建一个新的向量存储用于存储和搜索文件内容。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>请求体</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>name</code></td>
                <td>string</td>
                <td>否</td>
                <td>向量存储的名称</td>
              </tr>
              <tr>
                <td><code>description</code></td>
                <td>string</td>
                <td>否</td>
                <td>向量存储的描述</td>
              </tr>
              <tr>
                <td><code>file_ids</code></td>
                <td>array</td>
                <td>否</td>
                <td>要添加到向量存储的文件 ID 列表</td>
              </tr>
              <tr>
                <td><code>expires_after</code></td>
                <td>object</td>
                <td>否</td>
                <td>向量存储的过期策略</td>
              </tr>
              <tr>
                <td><code>metadata</code></td>
                <td>object</td>
                <td>否</td>
                <td>附加的元数据键值对</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个 Vector Store 对象：</p>
          <pre><code>{
  "id": "vs_abc123",
  "object": "vector_store",
  "created_at": 1699063290,
  "name": "My Vector Store",
  "description": "A vector store for documents",
  "file_counts": {
    "in_progress": 0,
    "completed": 2,
    "failed": 0,
    "cancelled": 0,
    "total": 2
  },
  "status": "completed"
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/vector_stores \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "name": "My Vector Store",
    "file_ids": ["file-abc123", "file-abc456"]
  }'</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/vector-stores/list': {
    title: '列出向量存储',
    method: 'GET',
    endpoint: '/v1/vector_stores',
    description: '列出所有向量存储',
    htmlContent: `
      <div class="api-docs-page">
        <h1>列出向量存储</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/vector_stores</code>
        </div>
        <p class="description">列出所有可用的向量存储。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>limit</code></td>
                <td>integer</td>
                <td>否</td>
                <td>返回的最大数量（默认20）</td>
              </tr>
              <tr>
                <td><code>order</code></td>
                <td>string</td>
                <td>否</td>
                <td>排序顺序（asc或desc）</td>
              </tr>
              <tr>
                <td><code>after</code></td>
                <td>string</td>
                <td>否</td>
                <td>游标，用于获取此记录之后的数据</td>
              </tr>
              <tr>
                <td><code>before</code></td>
                <td>string</td>
                <td>否</td>
                <td>游标，用于获取此记录之前的数据</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个包含 Vector Store 对象列表的分页响应：</p>
          <pre><code>{
  "object": "list",
  "data": [
    {
      "id": "vs_abc123",
      "object": "vector_store",
      "created_at": 1699063290,
      "name": "My Vector Store",
      "status": "completed"
    }
  ],
  "first_id": "vs_abc123",
  "last_id": "vs_abc123",
  "has_more": false
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/vector_stores \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/vector-stores/retrieve': {
    title: '检索向量存储',
    method: 'GET',
    endpoint: '/v1/vector_stores/{vector_store_id}',
    description: '检索指定向量存储',
    htmlContent: `
      <div class="api-docs-page">
        <h1>检索向量存储</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/vector_stores/{vector_store_id}</code>
        </div>
        <p class="description">检索指定向量存储的详细信息。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>vector_store_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>向量存储的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回一个 Vector Store 对象：</p>
          <pre><code>{
  "id": "vs_abc123",
  "object": "vector_store",
  "created_at": 1699063290,
  "name": "My Vector Store",
  "description": "A vector store for documents",
  "file_counts": {
    "in_progress": 0,
    "completed": 2,
    "failed": 0,
    "cancelled": 0,
    "total": 2
  },
  "status": "completed"
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/vector_stores/vs_abc123 \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/vector-stores/modify': {
    title: '修改向量存储',
    method: 'POST',
    endpoint: '/v1/vector_stores/{vector_store_id}',
    description: '修改指定向量存储',
    htmlContent: `
      <div class="api-docs-page">
        <h1>修改向量存储</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/vector_stores/{vector_store_id}</code>
        </div>
        <p class="description">修改指定向量存储的属性。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>vector_store_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>向量存储的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>请求体</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>name</code></td>
                <td>string</td>
                <td>否</td>
                <td>向量存储的名称</td>
              </tr>
              <tr>
                <td><code>description</code></td>
                <td>string</td>
                <td>否</td>
                <td>向量存储的描述</td>
              </tr>
              <tr>
                <td><code>expires_after</code></td>
                <td>object</td>
                <td>否</td>
                <td>向量存储的过期策略</td>
              </tr>
              <tr>
                <td><code>metadata</code></td>
                <td>object</td>
                <td>否</td>
                <td>附加的元数据键值对</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回修改后的 Vector Store 对象：</p>
          <pre><code>{
  "id": "vs_abc123",
  "object": "vector_store",
  "created_at": 1699063290,
  "name": "Updated Vector Store",
  "description": "Updated description",
  "status": "completed"
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/vector_stores/vs_abc123 \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "name": "Updated Vector Store"
  }'</code></pre>
        </section>
      </div>
    `
  },

  'unimplemented/vector-stores/delete': {
    title: '删除向量存储',
    method: 'DELETE',
    endpoint: '/v1/vector_stores/{vector_store_id}',
    description: '删除指定向量存储',
    htmlContent: `
      <div class="api-docs-page">
        <h1>删除向量存储</h1>
        <div class="api-endpoint">
          <span class="method-badge method-delete">DELETE</span>
          <code class="endpoint-url">/v1/vector_stores/{vector_store_id}</code>
        </div>
        <p class="description">删除指定的向量存储。</p>
        <div class="warning-note">
          <p>⚠️ 此接口尚未在 中转站 API 中实现，以下为 OpenAI 原始 API 文档参考。</p>
        </div>
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>
        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>vector_store_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>向量存储的唯一标识符</td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="api-section">
          <h2>响应体</h2>
          <p>返回删除确认：</p>
          <pre><code>{
  "id": "vs_abc123",
  "object": "vector_store.deleted",
  "deleted": true
}</code></pre>
        </section>
        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl -X DELETE https://api.openai.com/v1/vector_stores/vs_abc123 \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json"</code></pre>
        </section>
      </div>
    `
  },

  // Audio - OpenAI 格式
  'audio/openai/transcriptions': {
    title: '音频转录',
    method: 'POST',
    endpoint: '/v1/audio/transcriptions',
    description: '将音频转换为文本',
    htmlContent: `
      <div class="api-docs-page">
        <h1>音频转录</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/audio/transcriptions</code>
        </div>
        <p class="description">将音频转换为文本。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>使用 Bearer Token 认证。格式：<code>Authorization: Bearer sk-xxxxxx</code></p>
          <p>In: <code>header</code></p>
        </section>

        <section class="api-section">
          <h2>请求体</h2>
          <p>使用 multipart/form-data 格式：</p>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file</code></td>
                <td>file</td>
                <td>是</td>
                <td>音频文件（binary）</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型，如 whisper-1</td>
              </tr>
              <tr>
                <td><code>language</code></td>
                <td>string</td>
                <td>否</td>
                <td>ISO-639-1 语言代码</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>否</td>
                <td>可选的提示文本</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>响应格式，默认 json，可选：json, text, srt, verbose_json, vtt</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度（0-1）</td>
              </tr>
              <tr>
                <td><code>timestamp_granularities</code></td>
                <td>array&lt;string&gt;</td>
                <td>否</td>
                <td>时间戳粒度</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://docs.newapi.pro/v1/audio/transcriptions" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -F file="string" \\
  -F model="whisper-1"</code></pre>
        </section>

        <section class="api-section">
          <h2>响应体</h2>
          <p>200 OK，Content-Type 为 <code>application/json</code>：</p>
          <pre><code>{
  "text": "string"
}</code></pre>
        </section>
      </div>
    `
  },

  'audio/openai/translations': {
    title: '音频翻译',
    method: 'POST',
    endpoint: '/v1/audio/translations',
    description: '将音频翻译为英文文本',
    htmlContent: `
      <div class="api-docs-page">
        <h1>音频翻译</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/audio/translations</code>
        </div>
        <p class="description">将音频翻译为英文文本。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>使用 Bearer Token 认证。格式：<code>Authorization: Bearer sk-xxxxxx</code></p>
          <p>In: <code>header</code></p>
        </section>

        <section class="api-section">
          <h2>请求体</h2>
          <p>使用 multipart/form-data 格式：</p>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>file</code></td>
                <td>file</td>
                <td>是</td>
                <td>音频文件（binary）</td>
              </tr>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型，如 whisper-1</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>否</td>
                <td>可选的提示文本</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>响应格式</td>
              </tr>
              <tr>
                <td><code>temperature</code></td>
                <td>number</td>
                <td>否</td>
                <td>采样温度（0-1）</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>curl -X POST "https://docs.newapi.pro/v1/audio/translations" \\
  -H "Authorization: Bearer YOUR_API_KEY" \\
  -F file="string" \\
  -F model="string"</code></pre>
        </section>

        <section class="api-section">
          <h2>响应体</h2>
          <p>200 OK，Content-Type 为 <code>application/json</code>：</p>
          <pre><code>{
  "text": "string"
}</code></pre>
        </section>
      </div>
    `
  },

  // Videos
  'videos/create': {
    title: '创建视频',
    method: 'POST',
    endpoint: '/v1/videos/generations',
    description: 'OpenAI 兼容的视频生成接口。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建视频</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/videos/generations</code>
        </div>
        <p class="description">OpenAI 兼容的视频生成接口。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频描述文本</td>
              </tr>
              <tr>
                <td><code>size</code></td>
                <td>string</td>
                <td>否</td>
                <td>视频尺寸，如 1024x576</td>
              </tr>
              <tr>
                <td><code>duration</code></td>
                <td>number</td>
                <td>否</td>
                <td>视频时长（秒）</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/videos
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "sora",
  "prompt": "A cat playing with a ball",
  "size": "1024x576",
  "duration": 5
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "video_123",
  "object": "video.generation",
  "status": "processing",
  "created_at": 1677652288
}</code></pre>
        </section>
      </div>
    `
  },

  'videos/status': {
    title: '获取视频生成任务状态',
    method: 'GET',
    endpoint: '/v1/video/generations/{task_id}',
    description: '查询视频生成任务的状态和结果。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>获取视频生成任务状态</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v1/video/generations/{task_id}</code>
        </div>
        <p class="description">查询视频生成任务的状态和结果。</p>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>task_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频生成任务ID</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v1/video/generations/video_123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "video_123",
  "object": "video.generation",
  "status": "completed",
  "created_at": 1677652288,
  "video_url": "https://..."
}</code></pre>
        </section>
      </div>
    `
  },

  'videos/jimeng': {
    title: '即梦视频生成',
    method: 'POST',
    endpoint: '/jimeng/',
    description: '即梦官方 API 格式的视频生成接口。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>即梦视频生成</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/jimeng/</code>
        </div>
        <p class="description">即梦官方 API 格式的视频生成接口。</p>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型名称</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频描述</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /jimeng/
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "model": "jimeng-video",
  "prompt": "一只可爱的猫咪在玩耍"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应参数</h2>
          <table class="params-table">
            <thead>
              <tr><th>参数名</th><th>类型</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td><code>task_id</code></td><td>string</td><td>视频生成任务 ID，用于查询任务状态</td></tr>
              <tr><td><code>status</code></td><td>string</td><td>任务状态：queued / processing / completed / failed</td></tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>查询任务状态</h2>
          <p>提交任务后，使用返回的 <code>task_id</code> 调用 <a href="#/api-docs/videos/status">获取视频生成任务状态</a> 接口查询进度和结果。</p>
          <pre><code>GET /v1/video/generations/{task_id}
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>错误码</h2>
          <table class="params-table">
            <thead>
              <tr><th>状态码</th><th>描述</th></tr>
            </thead>
            <tbody>
              <tr><td>400</td><td>请求参数错误</td></tr>
              <tr><td>401</td><td>认证失败</td></tr>
              <tr><td>429</td><td>请求频率超限</td></tr>
              <tr><td>500</td><td>服务器内部错误</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  'videos/kling': {
    title: '可灵视频生成',
    method: 'POST',
    endpoint: '/kling/',
    description: '可灵官方 API 格式的视频生成接口',
    htmlContent: `
      <div class="api-docs-page">
        <h1>可灵视频生成</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/kling/</code>
        </div>
        <p class="description">可灵官方 API 格式的视频生成接口，用于创建 AI 视频内容。</p>
        
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model_name</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称，如 "kling-v1"</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频描述文本</td>
              </tr>
              <tr>
                <td><code>negative_prompt</code></td>
                <td>string</td>
                <td>否</td>
                <td>负向提示词，描述不希望出现的内容</td>
              </tr>
              <tr>
                <td><code>image</code></td>
                <td>string</td>
                <td>否</td>
                <td>可选的参考图片 URL（用于图生视频）</td>
              </tr>
              <tr>
                <td><code>duration</code></td>
                <td>number</td>
                <td>否</td>
                <td>视频时长（秒），默认 5 秒</td>
              </tr>
              <tr>
                <td><code>aspect_ratio</code></td>
                <td>string</td>
                <td>否</td>
                <td>视频宽高比，如 "16:9", "9:16", "1:1"</td>
              </tr>
              <tr>
                <td><code>cfg_scale</code></td>
                <td>number</td>
                <td>否</td>
                <td>提示词相关性强度，范围 0-10</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /kling/
Content-Type: application/json
Authorization: Bearer $KLING_API_KEY

{
  "model_name": "kling-v1",
  "prompt": "A beautiful sunset over the ocean, cinematic quality",
  "duration": 5,
  "aspect_ratio": "16:9"
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应格式</h2>
          <pre><code>{
  "data": {
    "task_id": "task_xyz789",
    "task_status": "processing",
    "created_at": 1699063290
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.kling.ai/kling/ \\
  -H "Authorization: Bearer $KLING_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "model_name": "kling-v1",
    "prompt": "A beautiful sunset over the ocean",
    "duration": 5,
    "aspect_ratio": "16:9"
  }'</code></pre>
        </section>
      </div>
    `
  },

  'videos/sora': {
    title: 'Sora视频生成',
    method: 'POST',
    endpoint: '/v1/videos',
    description: 'Sora 视频生成接口（OpenAI 兼容格式）',
    htmlContent: `
      <div class="api-docs-page">
        <h1>Sora视频生成</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v1/videos</code>
        </div>
        <p class="description">Sora 视频生成接口，使用 OpenAI 兼容格式。Sora 是 OpenAI 开发的先进视频生成模型。</p>
        
        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>要使用的模型名称，如 "sora-1", "sora-pro"</td>
              </tr>
              <tr>
                <td><code>prompt</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频描述文本，支持详细的场景描述</td>
              </tr>
              <tr>
                <td><code>size</code></td>
                <td>string</td>
                <td>否</td>
                <td>视频尺寸，如 "1920x1080", "1080x1920", "1024x1024"</td>
              </tr>
              <tr>
                <td><code>duration</code></td>
                <td>number</td>
                <td>否</td>
                <td>视频时长（秒），范围 1-60 秒</td>
              </tr>
              <tr>
                <td><code>n</code></td>
                <td>integer</td>
                <td>否</td>
                <td>生成的视频数量，默认 1</td>
              </tr>
              <tr>
                <td><code>response_format</code></td>
                <td>string</td>
                <td>否</td>
                <td>响应格式，"url" 或 "b64_json"</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v1/videos
Content-Type: application/json
Authorization: Bearer $OPENAI_API_KEY

{
  "model": "sora-1",
  "prompt": "A serene mountain landscape with flowing rivers and birds flying",
  "size": "1920x1080",
  "duration": 10
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应格式</h2>
          <pre><code>{
  "created": 1699063290,
  "data": [
    {
      "url": "https://api.openai.com/v1/videos/video_abc123.mp4",
      "revised_prompt": "A serene mountain landscape with flowing rivers and birds flying, cinematic quality"
    }
  ]
}</code></pre>
        </section>

        <section class="api-section">
          <h2>代码示例</h2>
          <pre><code>curl https://api.openai.com/v1/videos \\
  -H "Authorization: Bearer $OPENAI_API_KEY" \\
  -H "Content-Type: application/json" \\
  -d '{
    "model": "sora-1",
    "prompt": "A serene mountain landscape",
    "size": "1920x1080",
    "duration": 10
  }'</code></pre>
        </section>
      </div>
    `
  },

  // Multimodal Video Generation (MUX)
  'multimodal-video/create': {
    title: '创建任务',
    method: 'POST',
    endpoint: '/v3/contents/generations/tasks',
    description: 'MUX 多模态视频生成接口，支持文本、图片、视频、音频等多种输入。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>创建任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-post">POST</span>
          <code class="endpoint-url">/v3/contents/generations/tasks</code>
        </div>
        <p class="description">MUX 多模态视频生成接口。请求体支持 <code>content[]</code> 多模态结构，可同时传入文本、参考图片、参考视频和参考音频。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY
Content-Type: application/json</code></pre>
        </section>

        <section class="api-section">
          <h2>请求参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>model</code></td>
                <td>string</td>
                <td>是</td>
                <td>模型 ID。见「模型与分辨率」。</td>
              </tr>
              <tr>
                <td><code>content</code></td>
                <td>array</td>
                <td>是</td>
                <td>多模态内容数组，至少包含一个 <code>text</code> 元素。</td>
              </tr>
              <tr>
                <td><code>duration</code></td>
                <td>integer</td>
                <td>是</td>
                <td>生成视频时长，单位秒。建议使用 <code>4</code>、<code>8</code>、<code>12</code>。</td>
              </tr>
              <tr>
                <td><code>ratio</code></td>
                <td>string</td>
                <td>否</td>
                <td>画面比例，默认 <code>16:9</code>。</td>
              </tr>
              <tr>
                <td><code>resolution</code></td>
                <td>string</td>
                <td>否</td>
                <td>分辨率，默认 <code>480p</code>。</td>
              </tr>
              <tr>
                <td><code>generate_audio</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否生成或保留音频相关效果。</td>
              </tr>
              <tr>
                <td><code>return_last_frame</code></td>
                <td>boolean</td>
                <td>否</td>
                <td>是否在元数据中标记需要尾帧。</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>content[] 元素</h2>
          <p><code>content</code> 数组支持以下四种类型的元素：</p>

          <h3>文本</h3>
          <pre><code>{
  "type": "text",
  "text": "请输入视频生成提示词"
}</code></pre>

          <h3>参考图片</h3>
          <pre><code>{
  "type": "image_url",
  "role": "reference_image",
  "image_url": {
    "url": "https://example.com/image.jpg"
  }
}</code></pre>

          <h3>参考视频</h3>
          <pre><code>{
  "type": "video_url",
  "role": "reference_video",
  "video_url": {
    "url": "https://example.com/reference.mp4"
  }
}</code></pre>

          <h3>参考音频</h3>
          <pre><code>{
  "type": "audio_url",
  "role": "reference_audio",
  "audio_url": {
    "url": "https://example.com/reference.mp3"
  }
}</code></pre>

          <p><strong>素材 URL 要求：</strong></p>
          <ul>
            <li>使用 <code>https://</code></li>
            <li>公网可访问</li>
            <li>服务端可以直接下载</li>
            <li>不依赖登录态、Cookie 或临时内网地址</li>
          </ul>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>POST /v3/contents/generations/tasks
Authorization: Bearer YOUR_API_KEY
Content-Type: application/json

{
  "content": [
    {
      "text": "第一人称视角果茶宣传广告。",
      "type": "text"
    },
    {
      "image_url": {
        "url": "https://example.com/assets/apple.jpg"
      },
      "role": "reference_image",
      "type": "image_url"
    }
  ],
  "duration": 4,
  "generate_audio": true,
  "model": "doubao-seedance-2-0-mini-260615",
  "ratio": "16:9",
  "resolution": "480p",
  "return_last_frame": true
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "id": "task_abc123",
  "task_id": "task_abc123",
  "object": "",
  "model": "",
  "status": "queued",
  "progress": 0,
  "created_at": 0
}</code></pre>
          <p>创建成功后会返回任务 ID 和初始状态。请保存返回的 <code>task_id</code>，后续查询任务时使用。</p>
        </section>

        <section class="api-section">
          <h2>任务状态</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>状态</th>
                <th>说明</th>
              </tr>
            </thead>
            <tbody>
              <tr><td><code>queued</code></td><td>已排队</td></tr>
              <tr><td><code>running</code></td><td>生成中</td></tr>
              <tr><td><code>SUCCESS</code></td><td>查询接口中的已完成状态</td></tr>
              <tr><td><code>completed</code> / <code>succeeded</code></td><td>已完成</td></tr>
              <tr><td><code>failed</code></td><td>失败</td></tr>
              <tr><td><code>expired</code></td><td>已过期</td></tr>
              <tr><td><code>cancelled</code></td><td>已取消</td></tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>模型与分辨率</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>模型 ID</th>
                <th>说明</th>
                <th>支持分辨率</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>doubao-seedance-2-0-mini-260615</code></td>
                <td>轻量视频生成模型，适合低成本快速生成</td>
                <td><code>480p</code>, <code>720p</code></td>
              </tr>
              <tr>
                <td><code>doubao-seedance-2-0-fast-260128</code></td>
                <td>快速视频生成模型，适合速度优先场景</td>
                <td><code>480p</code>, <code>720p</code></td>
              </tr>
              <tr>
                <td><code>doubao-seedance-2-0-260128</code></td>
                <td>高质量视频生成模型，适合成片质量优先场景</td>
                <td><code>480p</code>, <code>720p</code>, <code>1080p</code>, <code>4k</code></td>
              </tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  'multimodal-video/status': {
    title: '查询任务',
    method: 'GET',
    endpoint: '/v3/contents/generations/tasks/{task_id}',
    description: '查询 MUX 视频生成任务的状态和结果。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>查询任务</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v3/contents/generations/tasks/{task_id}</code>
        </div>
        <p class="description">查询 MUX 视频生成任务的状态和结果。</p>

        <section class="api-section">
          <h2>授权</h2>
          <p>在请求头中包含 API 密钥：</p>
          <pre><code>Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>task_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频生成任务 ID，从创建任务接口返回获取。</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v3/contents/generations/tasks/task_abc123
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应示例</h2>
          <pre><code>{
  "code": "success",
  "message": "",
  "data": {
    "id": 25,
    "task_id": "task_abc123",
    "status": "SUCCESS",
    "progress": "100%",
    "data": {
      "task_id": "task_abc123",
      "status": "completed",
      "format": "mp4",
      "url": "https://example.com/api/v3/contents/generations/tasks/task_abc123/result?token=DOWNLOAD_TOKEN",
      "metadata": {
        "usage": {
          "total_tokens": 40435
        }
      }
    }
  }
}</code></pre>
        </section>

        <section class="api-section">
          <h2>响应字段说明</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>字段</th>
                <th>类型</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>code</code></td>
                <td>string</td>
                <td>响应状态码，<code>success</code> 表示成功。</td>
              </tr>
              <tr>
                <td><code>data.task_id</code></td>
                <td>string</td>
                <td>任务 ID。</td>
              </tr>
              <tr>
                <td><code>data.status</code></td>
                <td>string</td>
                <td>任务状态：<code>SUCCESS</code>、<code>queued</code>、<code>running</code>、<code>failed</code> 等。</td>
              </tr>
              <tr>
                <td><code>data.progress</code></td>
                <td>string</td>
                <td>任务进度，如 <code>100%</code>。</td>
              </tr>
              <tr>
                <td><code>data.data.url</code></td>
                <td>string</td>
                <td>视频下载地址，任务完成后返回。请直接使用该地址下载或播放。</td>
              </tr>
              <tr>
                <td><code>data.data.metadata.usage.total_tokens</code></td>
                <td>integer</td>
                <td>用量展示字段，可用于账单展示。</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>任务状态说明</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>状态</th>
                <th>说明</th>
              </tr>
            </thead>
            <tbody>
              <tr><td><code>queued</code></td><td>已排队</td></tr>
              <tr><td><code>running</code></td><td>生成中</td></tr>
              <tr><td><code>SUCCESS</code></td><td>已完成（查询接口中的完成状态）</td></tr>
              <tr><td><code>completed</code> / <code>succeeded</code></td><td>已完成</td></tr>
              <tr><td><code>failed</code></td><td>失败</td></tr>
              <tr><td><code>expired</code></td><td>已过期</td></tr>
              <tr><td><code>cancelled</code></td><td>已取消</td></tr>
            </tbody>
          </table>
        </section>
      </div>
    `
  },

  'multimodal-video/result': {
    title: '下载结果',
    method: 'GET',
    endpoint: '/v3/contents/generations/tasks/{task_id}/result',
    description: '下载 MUX 视频生成任务的结果视频。',
    htmlContent: `
      <div class="api-docs-page">
        <h1>下载结果</h1>
        <div class="api-endpoint">
          <span class="method-badge method-get">GET</span>
          <code class="endpoint-url">/v3/contents/generations/tasks/{task_id}/result</code>
        </div>
        <p class="description">下载 MUX 视频生成任务的结果视频。请直接使用查询任务响应中的 <code>data.data.url</code> 完整地址下载结果，不建议自行拼接下载 URL。</p>

        <section class="api-section">
          <h2>路径参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>task_id</code></td>
                <td>string</td>
                <td>是</td>
                <td>视频生成任务 ID。</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>查询参数</h2>
          <table class="params-table">
            <thead>
              <tr>
                <th>参数名</th>
                <th>类型</th>
                <th>必填</th>
                <th>描述</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>token</code></td>
                <td>string</td>
                <td>是</td>
                <td>下载令牌，从查询任务响应的 <code>data.data.url</code> 中获取。</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="api-section">
          <h2>请求示例</h2>
          <pre><code>GET /v3/contents/generations/tasks/task_abc123/result?token=DOWNLOAD_TOKEN
Authorization: Bearer YOUR_API_KEY</code></pre>
        </section>

        <section class="api-section">
          <h2>响应格式</h2>
          <ul>
            <li><strong>Content-Type:</strong> <code>video/mp4</code></li>
            <li><strong>支持 HTTP Range 请求</strong>，可用于断点续传和视频在线播放。</li>
          </ul>
        </section>

        <section class="api-section">
          <h2>注意事项</h2>
          <ul>
            <li>视频 URL 可能有访问有效期，建议在任务完成后及时下载或转存。</li>
            <li>请直接使用查询响应中的 <code>data.data.url</code> 或回调中的 <code>content.video_url</code> 完整地址下载结果。</li>
            <li>不建议客户自行拼接下载 URL。</li>
          </ul>
        </section>
      </div>
    `
  }
}
