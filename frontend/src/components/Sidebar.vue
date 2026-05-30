<script setup>
import { Plus, MessageCircle, Trash2, X } from 'lucide-vue-next'

defineProps({
  conversations: { type: Array, required: true },
  activeId: { type: String, required: true }
})

const emit = defineEmits(['select', 'new', 'delete', 'close'])

function formatTime(isoStr) {
  const d = new Date(isoStr)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}
</script>

<template>
  <div class="h-full flex flex-col glass-light">
    <!-- Header -->
    <div class="px-4 py-3 border-b border-primary-500/10 flex items-center justify-between">
      <span class="text-sm font-medium text-slate-300">会话列表</span>
      <div class="flex items-center gap-1">
        <button
          class="p-1.5 rounded-lg hover:bg-primary-500/20 transition-colors"
          @click="emit('new')"
          title="新建会话"
        >
          <Plus :size="16" class="text-primary-400" />
        </button>
        <button
          class="p-1.5 rounded-lg hover:bg-dark-800 transition-colors md:hidden"
          @click="emit('close')"
        >
          <X :size="16" class="text-slate-400" />
        </button>
      </div>
    </div>

    <!-- Conversation List -->
    <div class="flex-1 overflow-y-auto p-2 space-y-1">
      <div
        v-for="conv in conversations"
        :key="conv.id"
        role="button"
        tabindex="0"
        class="w-full flex items-center gap-2.5 px-3 py-2.5 rounded-xl transition-all group cursor-pointer"
        :class="[
          conv.id === activeId
            ? 'bg-primary-500/15 border border-primary-500/20'
            : 'hover:bg-dark-800/60 border border-transparent'
        ]"
        @click="emit('select', conv.id)"
        @keydown.enter="emit('select', conv.id)"
      >
        <MessageCircle
          :size="16"
          :class="conv.id === activeId ? 'text-primary-400' : 'text-slate-500'"
        />
        <div class="flex-1 min-w-0 text-left">
          <p
            class="text-sm truncate"
            :class="conv.id === activeId ? 'text-slate-100' : 'text-slate-400'"
          >
            {{ conv.title }}
          </p>
          <p class="text-xs text-slate-600 mt-0.5">{{ formatTime(conv.createdAt) }}</p>
        </div>
        <button
          class="p-1 rounded opacity-0 group-hover:opacity-100 hover:bg-red-500/20 transition-all"
          @click.stop="emit('delete', conv.id)"
        >
          <Trash2 :size="14" class="text-red-400" />
        </button>
      </div>
    </div>

    <!-- Footer -->
    <div class="px-4 py-3 border-t border-primary-500/10">
      <div class="flex items-center gap-2">
        <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary-500 to-primary-600 flex items-center justify-center">
          <span class="text-white text-xs font-medium">U</span>
        </div>
        <div>
          <p class="text-xs font-medium text-slate-300">用户</p>
          <p class="text-xs text-slate-600">免费版</p>
        </div>
      </div>
    </div>
  </div>
</template>
