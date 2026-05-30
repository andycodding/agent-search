<script setup>
import { computed } from 'vue'
import { CheckCircle2, Circle, Loader2, XCircle, ArrowDown } from 'lucide-vue-next'

const props = defineProps({
  steps: { type: Array, required: true }
  // [{ description: string, status: 'pending' | 'running' | 'completed' | 'failed' }]
})

const completedCount = computed(() =>
  props.steps.filter(s => s.status === 'completed').length
)

const progressPercent = computed(() =>
  props.steps.length > 0 ? Math.round((completedCount.value / props.steps.length) * 100) : 0
)
</script>

<template>
  <div class="my-3 rounded-xl glass-light overflow-hidden">
    <!-- Header -->
    <div class="flex items-center justify-between px-3 py-2.5 border-b border-primary-500/10">
      <div class="flex items-center gap-2">
        <div class="w-2 h-2 rounded-full bg-primary-500 animate-pulse" />
        <span class="text-xs font-medium text-slate-300">任务规划</span>
      </div>
      <div class="flex items-center gap-2">
        <div class="w-24 h-1.5 rounded-full bg-dark-800 overflow-hidden">
          <div
            class="h-full rounded-full bg-gradient-to-r from-primary-500 to-primary-400 transition-all duration-500"
            :style="{ width: progressPercent + '%' }"
          />
        </div>
        <span class="text-xs text-slate-500">{{ completedCount }}/{{ steps.length }}</span>
      </div>
    </div>

    <!-- Steps -->
    <div class="px-3 py-2 space-y-0">
      <div
        v-for="(step, idx) in steps"
        :key="idx"
        class="flex items-start gap-2.5"
      >
        <!-- Step connector -->
        <div class="flex flex-col items-center">
          <!-- Status Icon -->
          <div class="w-6 h-6 rounded-full flex items-center justify-center flex-shrink-0"
            :class="{
              'bg-emerald-500/15': step.status === 'completed',
              'bg-amber-500/15': step.status === 'running',
              'bg-red-500/15': step.status === 'failed',
              'bg-dark-800': step.status === 'pending',
            }"
          >
            <CheckCircle2 v-if="step.status === 'completed'" :size="14" class="text-emerald-400" />
            <Loader2 v-else-if="step.status === 'running'" :size="14" class="text-amber-400 animate-spin" />
            <XCircle v-else-if="step.status === 'failed'" :size="14" class="text-red-400" />
            <Circle v-else :size="14" class="text-slate-600" />
          </div>

          <!-- Connector line -->
          <div
            v-if="idx < steps.length - 1"
            class="w-0.5 h-6 my-0.5"
            :class="step.status === 'completed' ? 'bg-emerald-500/40' : 'bg-slate-700'"
          />
        </div>

        <!-- Step Content -->
        <div class="pb-3 flex-1 min-w-0">
          <p
            class="text-sm leading-relaxed"
            :class="{
              'text-slate-100': step.status === 'running',
              'text-slate-300': step.status === 'completed',
              'text-slate-500': step.status === 'pending',
              'text-red-300': step.status === 'failed',
            }"
          >
            <span class="text-xs text-slate-600 mr-1.5">#{{ idx + 1 }}</span>
            {{ step.description }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
