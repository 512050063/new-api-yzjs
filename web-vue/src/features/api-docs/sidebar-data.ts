export interface SidebarItem {
  id: string
  label: string
  slug?: string  // only for leaf nodes
  children?: SidebarItem[]
}

export const sidebarData: SidebarItem[] = [
  {
    id: 'overview',
    label: '概述',
    slug: 'overview'
  },
  {
    id: 'audio',
    label: '音频（Audio）',
    children: [
      { id: 'audio-gemini', label: '原生Gemini格式', slug: 'audio/gemini' },
      {
        id: 'audio-openai',
        label: '原生OpenAI格式',
        children: [
          { id: 'audio-openai-speech', label: '文本转语音', slug: 'audio/openai/speech' },
          { id: 'audio-openai-transcriptions', label: '音频转录', slug: 'audio/openai/transcriptions' },
          { id: 'audio-openai-translations', label: '音频翻译', slug: 'audio/openai/translations' }
        ]
      }
    ]
  },
  {
    id: 'chat',
    label: '聊天（Chat）',
    children: [
      { id: 'chat-claude', label: '原生Claude格式', slug: 'chat/claude' },
      {
        id: 'chat-gemini',
        label: '原生Gemini格式',
        children: [
          { id: 'chat-gemini-text', label: 'Gemini文本聊天', slug: 'chat/gemini/text' },
          { id: 'chat-gemini-media', label: 'Gemini媒体识别', slug: 'chat/gemini/media' }
        ]
      },
      {
        id: 'chat-openai',
        label: '原生OpenAI格式',
        children: [
          { id: 'chat-openai-completions', label: 'ChatCompletions格式', slug: 'chat/openai/completions' },
          { id: 'chat-openai-responses', label: 'Responses格式', slug: 'chat/openai/responses' }
        ]
      }
    ]
  },
  {
    id: 'completions',
    label: '补全（Completions）',
    children: [
      { id: 'completions-gemini', label: '原生Gemini格式', slug: 'completions/gemini' },
      { id: 'completions-openai', label: '原生OpenAI格式', slug: 'completions/openai' }
    ]
  },
  {
    id: 'embeddings',
    label: '嵌入（Embeddings）',
    children: [
      { id: 'embeddings-gemini', label: '原生Gemini格式', slug: 'embeddings/gemini' },
      { id: 'embeddings-openai', label: '原生OpenAI格式', slug: 'embeddings/openai' }
    ]
  },
  {
    id: 'images',
    label: '图像（Images）',
    children: [
      {
        id: 'images-gemini',
        label: '原生Gemini格式',
        children: [
          { id: 'images-gemini-native', label: 'Gemini原生格式', slug: 'images/gemini' },
          { id: 'images-gemini-chat', label: 'OpenAI聊天格式', slug: 'images/gemini/chat' }
        ]
      },
      {
        id: 'images-openai',
        label: '原生OpenAI格式',
        children: [
          { id: 'images-openai-generate', label: '生成图像', slug: 'images/openai' },
          { id: 'images-openai-edit', label: '编辑图像', slug: 'images/openai/edit' }
        ]
      },
      {
        id: 'images-qwen',
        label: '通义千问OpenAI格式',
        children: [
          { id: 'images-qwen-generate', label: '生成图像', slug: 'images/qwen/generate' },
          { id: 'images-qwen-edit', label: '编辑图像', slug: 'images/qwen/edit' }
        ]
      }
    ]
  },
  {
    id: 'models',
    label: '模型（Models）',
    children: [
      {
        id: 'models-list',
        label: '模型列表',
        children: [
          { id: 'models-list-openai', label: '原生OpenAI格式', slug: 'models/list/openai' },
          { id: 'models-list-gemini', label: '原生Gemini格式', slug: 'models/list/gemini' }
        ]
      }
    ]
  },
  {
    id: 'moderations',
    label: '审查（Moderations）',
    children: [
      { id: 'moderations-openai', label: '原生OpenAI格式', slug: 'moderations/openai' }
    ]
  },
  {
    id: 'realtime',
    label: '实时语音（Realtime）',
    children: [
      { id: 'realtime-openai', label: '原生OpenAI格式', slug: 'realtime/openai' }
    ]
  },
  {
    id: 'rerank',
    label: '重排序（Rerank）',
    children: [
      { id: 'rerank-openai', label: '原生OpenAI格式', slug: 'rerank/openai' }
    ]
  },
  {
    id: 'unimplemented',
    label: '未实现（Unimplemented）',
    children: [
      { id: 'unimpl-files-list', label: '列出文件', slug: 'unimplemented/files/list' },
      { id: 'unimpl-files-upload', label: '上传文件', slug: 'unimplemented/files/upload' },
      { id: 'unimpl-files-delete', label: '删除文件', slug: 'unimplemented/files/delete' },
      { id: 'unimpl-files-retrieve', label: '检索文件', slug: 'unimplemented/files/retrieve' },
      { id: 'unimpl-files-content', label: '文件内容', slug: 'unimplemented/files/content' },
      { id: 'unimpl-assistants-create', label: '创建助手', slug: 'unimplemented/assistants/create' },
      { id: 'unimpl-assistants-list', label: '列出助手', slug: 'unimplemented/assistants/list' },
      { id: 'unimpl-threads-create', label: '创建线程', slug: 'unimplemented/threads/create' },
      { id: 'unimpl-threads-retrieve', label: '检索线程', slug: 'unimplemented/threads/retrieve' },
      { id: 'unimpl-batches-create', label: '创建批处理', slug: 'unimplemented/batches/create' },
      { id: 'unimpl-batches-retrieve', label: '检索批处理', slug: 'unimplemented/batches/retrieve' },
      { id: 'unimpl-batches-list', label: '列出批处理', slug: 'unimplemented/batches/list' },
      { id: 'unimpl-batches-cancel', label: '取消批处理', slug: 'unimplemented/batches/cancel' },
      { id: 'unimpl-finetuning-create', label: '创建微调任务', slug: 'unimplemented/finetuning/create' },
      { id: 'unimpl-finetuning-list', label: '列出微调任务', slug: 'unimplemented/finetuning/list' },
      { id: 'unimpl-finetuning-retrieve', label: '检索微调任务', slug: 'unimplemented/finetuning/retrieve' },
      { id: 'unimpl-finetuning-cancel', label: '取消微调任务', slug: 'unimplemented/finetuning/cancel' },
      { id: 'unimpl-finetuning-events', label: '微调事件列表', slug: 'unimplemented/finetuning/events' },
      { id: 'unimpl-uploads-create', label: '创建上传', slug: 'unimplemented/uploads/create' },
      { id: 'unimpl-uploads-add-part', label: '添加上传部分', slug: 'unimplemented/uploads/add-part' },
      { id: 'unimpl-uploads-complete', label: '完成上传', slug: 'unimplemented/uploads/complete' },
      { id: 'unimpl-uploads-cancel', label: '取消上传', slug: 'unimplemented/uploads/cancel' },
      { id: 'unimpl-messages-create', label: '创建消息', slug: 'unimplemented/messages/create' },
      { id: 'unimpl-messages-list', label: '列出消息', slug: 'unimplemented/messages/list' },
      { id: 'unimpl-messages-retrieve', label: '检索消息', slug: 'unimplemented/messages/retrieve' },
      { id: 'unimpl-messages-modify', label: '修改消息', slug: 'unimplemented/messages/modify' },
      { id: 'unimpl-messages-delete', label: '删除消息', slug: 'unimplemented/messages/delete' },
      { id: 'unimpl-runs-create', label: '创建运行', slug: 'unimplemented/runs/create' },
      { id: 'unimpl-runs-list', label: '列出运行', slug: 'unimplemented/runs/list' },
      { id: 'unimpl-runs-retrieve', label: '检索运行', slug: 'unimplemented/runs/retrieve' },
      { id: 'unimpl-runs-modify', label: '修改运行', slug: 'unimplemented/runs/modify' },
      { id: 'unimpl-runs-cancel', label: '取消运行', slug: 'unimplemented/runs/cancel' },
      { id: 'unimpl-runs-submit', label: '提交工具输出', slug: 'unimplemented/runs/submit' },
      { id: 'unimpl-vector-stores-create', label: '创建向量存储', slug: 'unimplemented/vector-stores/create' },
      { id: 'unimpl-vector-stores-list', label: '列出向量存储', slug: 'unimplemented/vector-stores/list' },
      { id: 'unimpl-vector-stores-retrieve', label: '检索向量存储', slug: 'unimplemented/vector-stores/retrieve' },
      { id: 'unimpl-vector-stores-modify', label: '修改向量存储', slug: 'unimplemented/vector-stores/modify' },
      { id: 'unimpl-vector-stores-delete', label: '删除向量存储', slug: 'unimplemented/vector-stores/delete' }
    ]
  },
  {
    id: 'videos',
    label: '视频（Videos）',
    children: [
      { id: 'videos-create', label: '创建视频生成任务', slug: 'videos/create' },
      { id: 'videos-status', label: '获取视频生成任务状态', slug: 'videos/status' },
      { id: 'videos-jimeng', label: '即梦格式', slug: 'videos/jimeng' },
      { id: 'videos-kling', label: '可灵格式', slug: 'videos/kling' },
      { id: 'videos-sora', label: 'Sora格式', slug: 'videos/sora' }
    ]
  },
  {
    id: 'multimodal-video',
    label: '多模态(Video Generation)',
    children: [
      { id: 'multimodal-video-create', label: '创建任务', slug: 'multimodal-video/create' },
      { id: 'multimodal-video-status', label: '查询任务', slug: 'multimodal-video/status' },
      { id: 'multimodal-video-result', label: '下载结果', slug: 'multimodal-video/result' }
    ]
  }
]
