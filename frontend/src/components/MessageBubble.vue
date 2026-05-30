<script setup>
import { computed } from 'vue'
import { User, Sparkles } from 'lucide-vue-next'
import ToolCallDisplay from './ToolCallDisplay.vue'
import PlanView from './PlanView.vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'

const props = defineProps({
  message: { type: Object, required: true }
  // message: { role, content, toolCalls?: [], planSteps?: [] }
})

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

const isUser = computed(() => props.message.role === 'user')

const renderedContent = computed(() => {
  if (!props.message.content) return ''
  return md.render(props.message.content)
})

const hasToolCalls = computed(() =>
  props.message.toolCalls && props.message.toolCalls.length > 0
)

const hasPlanSteps = computed(() =>
  props.message.planSteps && props.message.planSteps.length > 0
)
</script>

<template>
  <div class="flex gap-3" :class="isUser ? 'flex-row-reverse' : ''">
    <!-- Avatar -->
    <div
      class="w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0"
      :class="isUser ? 'bg-primary-500/20' : 'bg-primary-500/20'"
    >
      <User v-if="isUser" :size="16" class="text-primary-400" />
      <Sparkles v-else :size="16" class="text-primary-400" />
    </div>

    <!-- Message Content -->
    <div
      class="max-w-[80%] rounded-2xl px-4 py-3 transition-all"
      :class="isUser ? 'msg-user rounded-tr-sm' : 'msg-ai rounded-tl-sm'"
    >
      <!-- User message -->
      <div
        v-if="isUser"
        class="text-sm text-white whitespace-pre-wrap"
      >{{ message.content }}</div>

      <!-- AI message -->
      <template v-else>
        <!-- Plan Steps -->
        <PlanView
          v-if="hasPlanSteps"
          :steps="message.planSteps"
          class="mb-3"
        />

        <!-- Tool Calls -->
        <template v-if="hasToolCalls">
          <ToolCallDisplay
            v-for="(tc, idx) in message.toolCalls"
            :key="idx"
            :tool-call="tc"
            class="mb-2"
          />
        </template>

        <!-- Text Content -->
        <div
          v-if="message.content"
          class="markdown-body text-sm text-slate-200"
          v-html="renderedContent"
        />
      </template>
    </div>
  </div>
</template>
