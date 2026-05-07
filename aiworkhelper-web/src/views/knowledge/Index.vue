<template>
  <div class="knowledge-page">
    <section class="hero-band">
      <div class="hero-copy">
        <div class="hero-kicker">油气集输工程智能办公助手</div>
        <h1>生产文档多模态解析工作台</h1>
        <p>
          面向 PDF、DOCX、DOC、TXT 的统一入库与问答，支持表格、公式、正文结构化抽取，
          并与 RAG 检索、会话文档摘录和生产场景问答联动。
        </p>
        <div class="hero-tags">
          <el-tag type="success">RAG 入库</el-tag>
          <el-tag type="warning">表格 / 公式解析</el-tag>
          <el-tag type="info">会话级文档问答</el-tag>
          <el-tag type="danger">油气生产场景</el-tag>
        </div>
      </div>
      <div class="hero-stats">
        <div class="stat-item">
          <span class="stat-label">支持格式</span>
          <strong>PDF / DOCX / DOC / TXT</strong>
        </div>
        <div class="stat-item">
          <span class="stat-label">结构化能力</span>
          <strong>段落 / 表格 / 公式</strong>
        </div>
        <div class="stat-item">
          <span class="stat-label">检索方式</span>
          <strong>Redis 向量检索</strong>
        </div>
        <div class="stat-item">
          <span class="stat-label">对话入口</span>
          <strong>AI 智能问答</strong>
        </div>
      </div>
    </section>

    <section class="workspace">
      <aside class="panel left-panel">
        <div class="panel-header">
          <div>
            <div class="panel-title">文档入库</div>
            <div class="panel-subtitle">上传后可直接写入知识库或转为会话摘录</div>
          </div>
          <el-tag size="small" type="success">已接通后端</el-tag>
        </div>

        <el-upload
          class="upload-zone"
          drag
          multiple
          :before-upload="handleUploadFile"
          :show-file-list="false"
          accept=".pdf,.doc,.docx,.txt"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="upload-title">拖拽文档到这里</div>
          <div class="upload-desc">支持 PDF、DOCX、DOC、TXT</div>
          <div class="upload-desc muted">表格会转为 Markdown，公式会保留结构标记</div>
        </el-upload>

        <div class="action-row">
          <el-button type="primary" :icon="MagicStick" @click="triggerBatchUpload">
            批量上传
          </el-button>
          <el-button :icon="Refresh" @click="reloadSamples">刷新示例</el-button>
        </div>

        <input
          ref="batchInputRef"
          type="file"
          multiple
          accept=".pdf,.doc,.docx,.txt"
          style="display: none"
          @change="handleBatchFiles"
        />

        <div class="panel-block">
          <div class="block-header">
            <span>最近上传</span>
            <el-tag size="small">{{ uploadedFiles.length }}</el-tag>
          </div>
          <div class="file-list">
            <div v-if="uploadedFiles.length === 0" class="empty-state">
              暂无上传记录
            </div>
            <div v-for="file in uploadedFiles" :key="file.id" class="file-item">
              <el-icon><Document /></el-icon>
              <div class="file-meta">
                <div class="file-name">{{ file.filename }}</div>
                <div class="file-time">{{ formatTime(file.uploadTime) }}</div>
              </div>
              <el-tag v-if="file.status === 0" type="warning" size="small">处理中</el-tag>
              <el-tag v-else type="success" size="small">已入库</el-tag>
            </div>
          </div>
        </div>
      </aside>

      <main class="panel center-panel">
        <div class="panel-header">
          <div>
            <div class="panel-title">知识对话</div>
            <div class="panel-subtitle">查询制度、HSE 规范、设备规程和上传文档内容</div>
          </div>
          <el-tag type="success" size="small">AI 对话</el-tag>
        </div>

        <div class="quick-actions">
          <el-button
            v-for="item in quickPrompts"
            :key="item"
            text
            class="quick-chip"
            @click="fillPrompt(item)"
          >
            {{ item }}
          </el-button>
        </div>

        <div ref="messageListRef" class="message-list">
          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message-item', msg.isSelf ? 'self' : 'other']"
          >
            <el-avatar :size="36">
              {{ msg.isSelf ? userStore.userInfo?.name?.[0] || '我' : 'AI' }}
            </el-avatar>
            <div class="message-content">
              <div class="message-meta">
                <span>{{ msg.isSelf ? '我' : '油气管家' }}</span>
                <span>{{ formatMessageTime(msg.time) }}</span>
              </div>
              <div class="message-bubble">
                <div
                  v-if="!msg.isSelf && shouldUseKatexRender(msg.content)"
                  class="text-message rich-message"
                  v-html="renderMessageWithKatex(msg.content)"
                />
                <div v-else class="text-message">{{ msg.content }}</div>
              </div>
            </div>
          </div>

          <div v-if="aiLoading" class="message-item other">
            <el-avatar :size="36">AI</el-avatar>
            <div class="message-content">
              <div class="message-bubble loading-bubble">
                <el-icon class="is-loading"><Loading /></el-icon>
                正在解析文档并组织答案...
              </div>
            </div>
          </div>
        </div>

        <div class="message-input-area">
          <el-input
            ref="inputRef"
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="例如：根据我上传的制度文件，说明审批流程；或者解释表格中的参数含义"
            @keydown.enter.ctrl="handleSend"
          />
          <div class="input-actions">
            <el-switch
              v-model="autoUpdateKnowledge"
              active-text="自动更新知识库"
              inactive-text="仅会话问答"
            />
            <el-button type="primary" :loading="sending" :icon="Promotion" @click="handleSend">
              发送
            </el-button>
          </div>
        </div>
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  UploadFilled,
  Document,
  Loading,
  Promotion,
  MagicStick,
  Refresh
} from '@element-plus/icons-vue'
import { uploadKnowledgeFile, uploadKnowledgeFiles } from '@/api/knowledge'
import { chat } from '@/api/chat'
import { renderMessageWithKatex, shouldUseKatexRender } from '@/utils/renderKatex'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'
import type { KnowledgeFile } from '@/types'

const userStore = useUserStore()

interface Message {
  content: string
  time: number
  isSelf: boolean
}

const messageListRef = ref<HTMLElement>()
const inputRef = ref()
const batchInputRef = ref<HTMLInputElement | null>(null)
const inputMessage = ref('')
const sending = ref(false)
const aiLoading = ref(false)
const autoUpdateKnowledge = ref(true)
const uploadedFiles = ref<KnowledgeFile[]>([])
const quickPrompts = [
  '根据我上传的文件更新知识库',
  '表格中的参数分别代表什么',
  '这份制度文件的审批流程是什么',
  '给我总结一下文档核心要点'
]

const messages = ref<Message[]>([
  {
    content: '你可以上传生产文档，随后直接问我流程、公式、表格和 HSE 条款。',
    time: Date.now() / 1000,
    isSelf: false
  }
])

const triggerBatchUpload = () => {
  batchInputRef.value?.click()
}

const reloadSamples = () => {
  ElMessage.info('页面示例已刷新')
}

const fillPrompt = (text: string) => {
  inputMessage.value = text
  nextTick(() => inputRef.value?.focus?.())
}

const handleBatchFiles = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const files = input.files
  if (!files?.length) return

  try {
    ElMessage.info('正在批量上传...')
    const res = await uploadKnowledgeFiles(Array.from(files))
    if (res.code === 200 && res.data?.length) {
      Array.from(files).forEach((f, index) => {
        uploadedFiles.value.unshift({
          id: `${Date.now()}-${index}`,
          filename: f.name,
          filepath: '',
          uploadTime: Date.now(),
          status: 0
        })
      })
      messages.value.push({
        content: `已批量上传 ${res.data.length} 个文件，可继续提问或发送"根据我上传的文件更新知识库"。`,
        time: Date.now() / 1000,
        isSelf: false
      })
      ElMessage.success('批量上传成功')
      scrollToBottom()
    }
  } catch {
    ElMessage.error('批量上传失败')
  } finally {
    input.value = ''
  }
}

const handleUploadFile = async (file: File) => {
  try {
    ElMessage.info('正在上传文件...')
    const res = await uploadKnowledgeFile(file)
    if (res.code === 200) {
      uploadedFiles.value.unshift({
        id: Date.now().toString(),
        filename: res.data.filename,
        filepath: res.data.file,
        uploadTime: Date.now(),
        status: 0
      })
      messages.value.push({
        content: `文件「${file.name}」已上传。你可以直接询问文档内容，或让系统更新知识库。`,
        time: Date.now() / 1000,
        isSelf: false
      })
      ElMessage.success('文件上传成功')
      scrollToBottom()
    }
  } catch {
    ElMessage.error('文件上传失败')
  }
  return false
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) return

  const content = inputMessage.value.trim()
  messages.value.push({
    content,
    time: Date.now() / 1000,
    isSelf: true
  })
  inputMessage.value = ''
  scrollToBottom()

  aiLoading.value = true
  sending.value = true

  try {
    const res = await chat({
      prompts: content,
      chatType: 5
    })
    const replyText = (res.data?.data as string) || '没有收到有效回复'
    messages.value.push({
      content: replyText,
      time: Date.now() / 1000,
      isSelf: false
    })

    if (autoUpdateKnowledge.value && /更新知识库|入库|构建知识库/.test(content)) {
      uploadedFiles.value.forEach(file => {
        file.status = 1
      })
    }
    scrollToBottom()
  } catch (error: any) {
    messages.value.push({
      content: error?.message || '请求失败',
      time: Date.now() / 1000,
      isSelf: false
    })
    scrollToBottom()
  } finally {
    aiLoading.value = false
    sending.value = false
  }
}

const formatTime = (timestamp: number) => dayjs(timestamp).format('YYYY-MM-DD HH:mm:ss')
const formatMessageTime = (timestamp: number) => dayjs.unix(timestamp).format('HH:mm:ss')

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}
</script>

<style scoped>
/* ===== 页面: 全高, flex 纵向, 不让整页滚动 ===== */
.knowledge-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 140px);
  overflow: hidden;
}

/* ===== hero: 恢复显示, 但固定高度不膨胀 ===== */
.hero-band {
  display: grid;
  grid-template-columns: 1.8fr 1fr;
  gap: 12px;
  flex-shrink: 0;
  /* 关键: 给死高度, 不让 hero 吃掉 workspace 的空间 */
  max-height: 160px;
  overflow: hidden;
}

.hero-copy,
.hero-stats,
.panel {
  background: #fff;
  border: 1px solid #e9eef5;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
}

.hero-copy {
  padding: 12px 16px;
  overflow: hidden;
}

.hero-kicker {
  font-size: 11px;
  color: #6b7280;
  margin-bottom: 2px;
  letter-spacing: 0;
}

.hero-copy h1 {
  font-size: 18px;
  line-height: 1.2;
  color: #111827;
  margin-bottom: 4px;
}

.hero-copy p {
  color: #4b5563;
  line-height: 1.5;
  font-size: 12px;
  max-width: 860px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}

.hero-stats {
  padding: 10px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
}

.stat-item {
  padding: 8px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.stat-label {
  display: block;
  font-size: 10px;
  color: #6b7280;
  margin-bottom: 2px;
}

.stat-item strong {
  font-size: 12px;
  color: #111827;
}

/* ===== workspace: 两栏, 占满剩余高度 ===== */
.workspace {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 12px;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

/* ===== 通用面板 ===== */
.panel {
  padding: 14px;
  display: flex;
  flex-direction: column;
  min-height: 0;
  height: 100%;
  overflow: hidden;
}

.left-panel {
  overflow-y: auto;
  overflow-x: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 10px;
  flex-shrink: 0;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}

.panel-subtitle {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
  line-height: 1.5;
}

/* ===== 左侧: 上传区 ===== */
.upload-zone {
  width: 100%;
  flex-shrink: 0;
}

.upload-zone :deep(.el-upload-dragger) {
  padding: 18px 14px;
  border-radius: 8px;
  background: #f8fafc;
}

.upload-icon {
  font-size: 36px;
  color: #2563eb;
  margin-bottom: 4px;
}

.upload-title {
  font-size: 13px;
  font-weight: 600;
  color: #111827;
}

.upload-desc {
  margin-top: 2px;
  font-size: 12px;
  color: #4b5563;
  line-height: 1.5;
}

.upload-desc.muted {
  color: #6b7280;
}

.action-row {
  display: flex;
  gap: 10px;
  margin: 10px 0;
  flex-shrink: 0;
}

.panel-block {
  display: flex;
  flex-direction: column;
  min-height: 0;
  gap: 8px;
  flex: 1;
  overflow: hidden;
}

.block-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  font-weight: 600;
  color: #111827;
  flex-shrink: 0;
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border: 1px solid #eef2f7;
  background: #f8fafc;
  border-radius: 8px;
  flex-shrink: 0;
}

.file-meta {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 13px;
  color: #111827;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-time {
  font-size: 12px;
  color: #6b7280;
  margin-top: 2px;
}

.empty-state {
  padding: 12px 0;
  text-align: center;
  color: #94a3b8;
  font-size: 13px;
}

/* ===== 中间面板: 对话区 ===== */
.center-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  height: 100%;
  overflow: hidden;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
  flex-shrink: 0;
}

.quick-chip {
  padding-inline: 0;
  color: #1d4ed8;
}

/* 消息列表: 弹性撑满, 可滚动 */
.message-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px;
  background: #f0f5ff;
  border: 1px solid #d9e8ff;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.message-item.self {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 82%;
  display: flex;
  flex-direction: column;
}

.message-item.self .message-content {
  align-items: flex-end;
}

.message-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 12px;
  color: #94a3b8;
}

.message-item.self .message-meta {
  flex-direction: row-reverse;
}

.message-bubble {
  background: #fff;
  border: 1px solid #e5e7eb;
  padding: 12px 14px;
  border-radius: 12px;
  word-break: break-word;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.message-item.self .message-bubble {
  background: linear-gradient(135deg, #1d4ed8, #3b82f6);
  border-color: #1d4ed8;
  color: #fff;
}

.loading-bubble {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
}

.text-message {
  line-height: 1.7;
  white-space: pre-wrap;
}

.rich-message {
  white-space: normal;
}

.rich-message :deep(.katex-wrap) {
  margin: 0.5em 0;
  overflow-x: auto;
  max-width: 100%;
}

/* 输入区域: 不缩, 始终可见 */
.message-input-area {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eef2f7;
  flex-shrink: 0;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
}

@media (max-width: 1280px) {
  .workspace {
    grid-template-columns: 280px minmax(0, 1fr);
  }
}

@media (max-width: 960px) {
  .hero-band,
  .workspace {
    grid-template-columns: 1fr;
  }

  .knowledge-page {
    height: auto;
    min-height: calc(100vh - 140px);
    overflow: auto;
  }

  .left-panel {
    max-height: 360px;
  }

  .center-panel {
    min-height: 600px;
  }

  .message-content {
    max-width: 100%;
  }
}
</style>
