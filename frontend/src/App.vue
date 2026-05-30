<script setup>
import { ref, computed } from 'vue'
import Sidebar from './components/Sidebar.vue'
import ChatWindow from './components/ChatWindow.vue'
import { Menu, X } from 'lucide-vue-next'

const conversations = ref([
  { id: 'default', title: '新会话', createdAt: new Date().toISOString() }
])
const activeConversationId = ref('default')
const sidebarOpen = ref(true)

const activeConversation = computed(() =>
  conversations.value.find(c => c.id === activeConversationId.value)
)

function newConversation() {
  const id = 'conv-' + Date.now()
  conversations.value.unshift({
    id,
    title: '新会话',
    createdAt: new Date().toISOString()
  })
  activeConversationId.value = id
}

function selectConversation(id) {
  activeConversationId.value = id
  if (window.innerWidth < 768) {
    sidebarOpen.value = false
  }
}

function deleteConversation(id) {
  conversations.value = conversations.value.filter(c => c.id !== id)
  if (activeConversationId.value === id) {
    activeConversationId.value = conversations.value[0]?.id || 'default'
  }
  fetch(`/api/conversations/${id}`, { method: 'DELETE' }).catch(() => {})
}

function updateTitle(id, title) {
  const conv = conversations.value.find(c => c.id === id)
  if (conv) conv.title = title
}

function toggleSidebar() {
  sidebarOpen.value = !sidebarOpen.value
}
</script>

<template>
  <div class="flex h-screen overflow-hidden bg-dark-900">
    <!-- Mobile Overlay -->
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 bg-black/50 z-20 md:hidden"
      @click="sidebarOpen = false"
    />

    <!-- Sidebar -->
    <transition name="slide">
      <div
        v-show="sidebarOpen"
        class="fixed md:relative z-30 h-full w-[280px] flex-shrink-0"
      >
        <Sidebar
          :conversations="conversations"
          :active-id="activeConversationId"
          @select="selectConversation"
          @new="newConversation"
          @delete="deleteConversation"
          @close="sidebarOpen = false"
        />
      </div>
    </transition>

    <!-- Main Content -->
    <div class="flex-1 flex flex-col min-w-0">
      <!-- Top Navigation -->
      <header class="glass h-14 flex items-center px-4 gap-3 border-b border-primary-500/10 z-10">
        <button
          class="p-1.5 rounded-lg hover:bg-dark-800 transition-colors"
          @click="toggleSidebar"
        >
          <Menu v-if="!sidebarOpen" :size="20" class="text-slate-400" />
          <X v-else :size="20" class="text-slate-400" />
        </button>

        <div class="flex items-center gap-2.5">
          <div class="w-8 h-8 rounded-lg bg-gradient-to-br from-primary-500 to-primary-600 flex items-center justify-center">
            <span class="text-white font-semibold text-sm">A</span>
          </div>
          <div>
            <h1 class="text-sm font-semibold text-slate-100 leading-tight">Agent Search</h1>
            <p class="text-xs text-slate-500 leading-tight">AI 智能助手 · Qwen3.7-Max</p>
          </div>
        </div>

        <div class="flex-1" />

        <div class="hidden sm:flex items-center gap-1.5 px-3 py-1 rounded-full glass-light text-xs text-slate-400">
          <span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" />
          在线
        </div>
      </header>

      <!-- Chat Window -->
      <ChatWindow
        :conversation-id="activeConversationId"
        :conversation="activeConversation"
        @update-title="updateTitle"
      />
    </div>
  </div>
</template>

<style scoped>
.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}
.slide-enter-from,
.slide-leave-to {
  transform: translateX(-100%);
}
</style>
