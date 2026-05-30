<script setup>
import { ref, computed } from 'vue'
import { ChevronDown, ChevronRight, Wrench, CheckCircle, XCircle, Loader2 } from 'lucide-vue-next'

const props = defineProps({
  toolCall: { type: Object, required: true }
  // { name: string, arguments: object, result?: string, status: 'running' | 'success' | 'error' }
})

const isOpen = ref(true)

const statusIcon = computed(() => {
  switch (props.toolCall.status) {
    case 'running': return Loader2
    case 'success': return CheckCircle
    case 'error': return XCircle
    default: return Wrench
  }
})

const statusColor = computed(() => {
  switch (props.toolCall.status) {
    case 'running': return 'text-amber-400'
    case 'success': return 'text-emerald-400'
    case 'error': return 'text-red-400'
    default: return 'text-primary-400'
  }
})

const statusBg = computed(() => {
  switch (props.toolCall.status) {
    case 'running': return 'bg-amber-500/10'
    case 'success': return 'bg-emerald-500/10'
    case 'error': return 'bg-red-500/10'
    default: return 'bg-primary-500/10'
  }
})

const formattedArgs = computed(() => {
  try {
    return JSON.stringify(props.toolCall.arguments, null, 2)
  } catch {
    return String(props.toolCall.arguments)
  }
})
</script>

<template>
  <div class="my-2 rounded-xl glass-light overflow-hidden">
    <!-- Header -->
    <button
      class="w-full flex items-center gap-2 px-3 py-2.5 hover:bg-dark-800/40 transition-colors"
      @click="isOpen = !isOpen"
    >
      <component
        :is="statusIcon"
        :size="14"
        :class="[statusColor, toolCall.status === 'running' ? 'animate-spin' : '']"
      />
      <Wrench :size="14" class="text-slate-500" />
      <span class="text-xs font-medium text-slate-300 flex-1 text-left">
        工具调用: {{ toolCall.name }}
      </span>
      <div :class="['px-2 py-0.5 rounded-full text-xs', statusBg, statusColor]">
        {{ toolCall.status === 'running' ? '执行中' : toolCall.status === 'success' ? '成功' : '失败' }}
      </div>
      <ChevronDown v-if="isOpen" :size="14" class="text-slate-500" />
      <ChevronRight v-else :size="14" class="text-slate-500" />
    </button>

    <!-- Details -->
    <transition name="expand">
      <div v-if="isOpen" class="border-t border-primary-500/10">
        <!-- Arguments -->
        <div class="px-3 py-2 border-b border-primary-500/5">
          <p class="text-xs text-slate-500 mb-1">输入参数</p>
          <pre class="text-xs text-cyan-300/80 bg-dark-900/60 rounded-lg p-2 overflow-x-auto">{{ formattedArgs }}</pre>
        </div>

        <!-- Result -->
        <div v-if="toolCall.result" class="px-3 py-2">
          <p class="text-xs text-slate-500 mb-1">执行结果</p>
          <pre class="text-xs text-emerald-300/80 bg-dark-900/60 rounded-lg p-2 overflow-x-auto whitespace-pre-wrap">{{ toolCall.result }}</pre>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.expand-enter-active,
.expand-leave-active {
  transition: all 0.2s ease;
  overflow: hidden;
}
.expand-enter-from,
.expand-leave-to {
  opacity: 0;
  max-height: 0;
}
</style>
