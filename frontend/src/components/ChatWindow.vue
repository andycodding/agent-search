<script setup>
import { ref, nextTick, watch, onMounted } from 'vue'
import MessageBubble from './MessageBubble.vue'
import { Send, Sparkles } from 'lucide-vue-next'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'

const props = defineProps({
  conversationId: { type: String, required: true },
  conversation: { type: Object, default: null }
})

const emit = defineEmits(['updateTitle'])

const messages = ref([])
const inputText = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

const md = new MarkdownIt({
  highlight: (str, lang) => {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(str, { language: lang }).value
    }
    return hljs.highlightAuto(str).value
  },
  html: false,
  linkify: true,
  breaks: true
})

const suggestions = [
  '搜索 Spring AI 最新文档',
  '北京今天天气如何？',
  '计算 2^20 的结果',
  '现在几点了？',
  '帮我写一个文件并保存'
]

watch(() => props.conversationId, () => {
  messages.value = []
})

function scrollToBottom() {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

async function sendMessage(text) {
  if (!text?.trim() || isLoading.value) return

  const userMessage = text.trim()
  inputText.value = ''
  isLoading.value = true

  // Add user message
  messages.value.push({ role: 'user', content: userMessage })
  scrollToBottom()

  // Update conversation title from first message
  if (messages.value.length === 1) {
    emit('updateTitle', props.conversationId, userMessage.slice(0, 20) + (userMessage.length > 20 ? '...' : ''))
  }

  try {
    // Use SSE streaming
    const response = await fetch('/api/chat/stream', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        message: userMessage,
        conversationId: props.conversationId
      })
    })

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let aiContent = ''
    let lineBuffer = ''  // 行缓冲区，处理跨 chunk 截断

    // Add AI message placeholder
    messages.value.push({ role: 'assistant', content: '' })
    const aiIdx = messages.value.length - 1
    scrollToBottom()

    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        // 流结束，处理缓冲区剩余内容
        if (lineBuffer.startsWith('data:')) {
          const data = lineBuffer.slice(5).trim()
          if (data && data !== '[DONE]') {
            aiContent += data
            messages.value[aiIdx] = { role: 'assistant', content: aiContent }
          }
        }
        break
      }

      const chunk = decoder.decode(value, { stream: true })
      lineBuffer += chunk

      // 按 \n\n 分割完整 SSE 事件，保留最后一个不完整事件到缓冲区
      const events = lineBuffer.split('\n\n')
      // 最后一个元素可能是未完成的事件（不以 \n\n 结尾），保留到下次处理
      lineBuffer = events.pop() || ''

      for (const event of events) {
        const lines = event.split('\n')
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5)
            if (data === '[DONE]') continue
            aiContent += data
            messages.value[aiIdx] = { role: 'assistant', content: aiContent }
            scrollToBottom()
          }
        }
      }
    }

    // If no content was streamed, try sync fallback
    if (!aiContent) {
      try {
        const syncRes = await fetch('/api/chat', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            message: userMessage,
            conversationId: props.conversationId
          })
        })
        if (syncRes.ok) {
          const data = await syncRes.json()
          messages.value[aiIdx] = { role: 'assistant', content: data.content }
        } else {
          messages.value[aiIdx] = { role: 'assistant', content: '抱歉，请求失败。' }
        }
      } catch (e) {
        messages.value[aiIdx] = { role: 'assistant', content: '抱歉，发生了错误。' }
      }
    }
  } catch (error) {
    console.error('Chat error:', error)
    messages.value.push({
      role: 'assistant',
      content: '抱歉，发生了错误，请稍后重试。\n\n错误信息: ' + error.message
    })
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage(inputText.value)
  }
}

function useSuggestion(text) {
  sendMessage(text)
}

onMounted(() => {
  scrollToBottom()
})
</script>

<template>
  <div class="flex-1 flex flex-col min-h-0">
    <!-- Messages Area -->
    <div ref="messagesContainer" class="flex-1 overflow-y-auto px-4 py-6">
      <div class="max-w-3xl mx-auto space-y-4">
        <!-- Empty State -->
        <div v-if="messages.length === 0" class="flex flex-col items-center justify-center pt-20">
          <div class="w-16 h-16 rounded-2xl bg-gradient-to-br from-primary-500 to-primary-600 flex items-center justify-center mb-6 shadow-lg shadow-primary-500/20">
            <Sparkles :size="28" class="text-white" />
          </div>
          <h2 class="text-2xl font-semibold text-slate-100 mb-2">你好，我是 Agent Search</h2>
          <p class="text-slate-500 mb-8 text-center max-w-md">
            基于 Spring AI + Qwen3.7-Max 的智能助手，支持工具调用、上下文记忆和任务规划
          </p>

          <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 w-full max-w-lg">
            <button
              v-for="s in suggestions"
              :key="s"
              class="text-left px-4 py-3 rounded-xl glass-light hover:glow-border transition-all cursor-pointer group"
              @click="useSuggestion(s)"
            >
              <p class="text-sm text-slate-300 group-hover:text-primary-400 transition-colors">{{ s }}</p>
            </button>
          </div>
        </div>

        <!-- Message Bubbles -->
        <MessageBubble
          v-for="(msg, idx) in messages"
          :key="idx"
          :message="msg"
        />

        <!-- Loading Indicator -->
        <div v-if="isLoading && messages[messages.length - 1]?.role !== 'assistant'" class="flex gap-3">
          <div class="w-8 h-8 rounded-lg bg-primary-500/20 flex items-center justify-center flex-shrink-0">
            <Sparkles :size="16" class="text-primary-400" />
          </div>
          <div class="msg-ai rounded-2xl rounded-tl-sm px-4 py-3">
            <div class="flex gap-1.5">
              <span class="w-2 h-2 rounded-full bg-primary-400 typing-dot" />
              <span class="w-2 h-2 rounded-full bg-primary-400 typing-dot" />
              <span class="w-2 h-2 rounded-full bg-primary-400 typing-dot" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Input Area -->
    <div class="px-4 pb-4 pt-2">
      <div class="max-w-3xl mx-auto">
        <div class="glass rounded-2xl glow-border transition-all focus-within:glow-border-focus">
          <div class="flex items-end gap-2 p-3">
            <textarea
              v-model="inputText"
              class="flex-1 bg-transparent text-slate-100 placeholder-slate-500 resize-none outline-none text-sm leading-relaxed max-h-32 min-h-[24px]"
              placeholder="输入消息，按 Enter 发送..."
              rows="1"
              @keydown="handleKeydown"
              @input="$event.target.style.height = 'auto'; $event.target.style.height = $event.target.scrollHeight + 'px'"
            />
            <button
              class="p-2 rounded-xl transition-all flex-shrink-0"
              :class="[
                inputText.trim() && !isLoading
                  ? 'bg-primary-500 hover:bg-primary-600 text-white shadow-lg shadow-primary-500/25'
                  : 'bg-dark-800 text-slate-600 cursor-not-allowed'
              ]"
              :disabled="!inputText.trim() || isLoading"
              @click="sendMessage(inputText)"
            >
              <Send :size="18" />
            </button>
          </div>
        </div>
        <p class="text-center text-xs text-slate-600 mt-2">
          Agent Search · 基于工具调用 + 记忆上下文 + 任务规划
        </p>
      </div>
    </div>
  </div>
</template>
