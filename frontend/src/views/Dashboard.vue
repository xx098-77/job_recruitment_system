<template>
  <div class="dashboard">
    <h1 class="page-title">统计看板</h1>

    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card animate-in" v-for="(card, i) in statCards" :key="card.label" :style="{ animationDelay: i * 0.08 + 's' }">
        <div class="stat-icon" v-html="card.icon"></div>
        <div class="stat-value">{{ card.value }}</div>
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-sub" v-if="card.sub">{{ card.sub }}</div>
      </div>
    </div>

    <!-- 下半部分 -->
    <div class="bottom-grid">
      <!-- 状态分布 -->
      <div class="card-wrapper animate-in" style="animation-delay: 0.35s">
        <h3 class="section-title">各状态岗位分布</h3>
        <div class="status-bars">
          <div class="bar-row" v-for="bar in statusBars" :key="bar.label">
            <div class="bar-header">
              <span class="bar-label">
                <span class="bar-dot" :style="{ background: bar.color }"></span>
                {{ bar.label }}
              </span>
              <span class="bar-count">{{ bar.count }} 个</span>
            </div>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: bar.percent + '%', background: bar.color }"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 生命周期 -->
      <div class="card-wrapper animate-in" style="animation-delay: 0.45s">
        <h3 class="section-title">岗位生命周期</h3>
        <div class="lifecycle-flow">
          <div class="flow-step" v-for="(step, idx) in lifecycleSteps" :key="step.label">
            <div class="flow-node" :class="step.cls">
              <span class="flow-num">{{ idx + 1 }}</span>
            </div>
            <div class="flow-label">{{ step.label }}</div>
            <div class="flow-desc">{{ step.desc }}</div>
            <div v-if="idx < lifecycleSteps.length - 1" class="flow-arrow">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M5 12h14M13 5l7 7-7 7"/>
              </svg>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchDashboard } from '../api/statistics'

const stats = ref({
  totalPositions: 0,
  publishedCount: 0,
  closedCount: 0,
  pendingCount: 0,
  draftCount: 0,
  avgActiveDays: 0
})

const statCards = computed(() => [
  {
    label: '岗位总数',
    value: stats.value.totalPositions,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#7c3aed" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="3"/><line x1="9" y1="9" x2="15" y2="9"/><line x1="9" y1="13" x2="15" y2="13"/><line x1="9" y1="17" x2="12" y2="17"/></svg>',
    sub: '全部岗位'
  },
  {
    label: '已发布',
    value: stats.value.publishedCount,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="1.8"><circle cx="12" cy="12" r="10"/><path d="M8 12l3 3 5-5"/></svg>',
    sub: '招聘进行中'
  },
  {
    label: '待审批',
    value: stats.value.pendingCount,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#f59e0b" stroke-width="1.8"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>',
    sub: '等待HR主管审批'
  },
  {
    label: '已关闭',
    value: stats.value.closedCount,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="1.8"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>',
    sub: '招聘已结束'
  },
  {
    label: '草稿',
    value: stats.value.draftCount,
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#6b7280" stroke-width="1.8"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>',
    sub: '编辑中'
  },
  {
    label: '平均活跃天数',
    value: Number(stats.value.avgActiveDays).toFixed(1),
    icon: '<svg viewBox="0 0 24 24" fill="none" stroke="#3b82f6" stroke-width="1.8"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>',
    sub: '从发布到关闭'
  }
])

const statusBars = computed(() => {
  const total = stats.value.totalPositions || 1
  return [
    { label: '已发布', count: stats.value.publishedCount, percent: Math.round(stats.value.publishedCount / total * 100), color: 'linear-gradient(90deg, #10b981, #34d399)' },
    { label: '待审批', count: stats.value.pendingCount, percent: Math.round(stats.value.pendingCount / total * 100), color: 'linear-gradient(90deg, #f59e0b, #fbbf24)' },
    { label: '草稿', count: stats.value.draftCount, percent: Math.round(stats.value.draftCount / total * 100), color: 'linear-gradient(90deg, #6b7280, #9ca3af)' },
    { label: '已关闭', count: stats.value.closedCount, percent: Math.round(stats.value.closedCount / total * 100), color: 'linear-gradient(90deg, #ef4444, #f87171)' }
  ]
})

const lifecycleSteps = [
  { label: '草稿', desc: '新建/编辑中', cls: 'step-draft' },
  { label: '待审批', desc: '提交 HR 主管', cls: 'step-pending' },
  { label: '已发布', desc: '招聘进行中', cls: 'step-published' },
  { label: '已关闭', desc: '招聘结束', cls: 'step-closed' },
  { label: '已归档', desc: '存档留存', cls: 'step-archived' }
]

onMounted(async () => {
  try {
    const res = await fetchDashboard()
    stats.value = res.data
  } catch (e) { /* 静默 */ }
})
</script>

<style scoped>
.dashboard {
  animation: fadeInUp 0.5s ease;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 28px;
}

.stat-card {
  position: relative;
  background: #fff;
  border-radius: 14px;
  padding: 28px 20px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(108, 63, 170, 0.08);
  border: 1px solid rgba(124, 58, 237, 0.06);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}
.stat-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  background: linear-gradient(90deg, #7c3aed, #4f46e5);
  opacity: 0;
  transition: opacity 0.3s;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 36px rgba(108, 63, 170, 0.15);
}
.stat-card:hover::before { opacity: 1; }
.stat-icon {
  width: 44px;
  height: 44px;
  margin: 0 auto 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f3ff;
  border-radius: 12px;
}
.stat-icon :deep(svg) {
  width: 24px;
  height: 24px;
}
.stat-value {
  font-size: 34px;
  font-weight: 800;
  background: linear-gradient(135deg, #7c3aed, #4f46e5);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.2;
  margin: 4px 0;
}
.stat-label {
  font-size: 13px;
  color: #6b7280;
  font-weight: 600;
  letter-spacing: 0.5px;
}
.stat-sub {
  font-size: 11px;
  color: #b0a8c8;
  margin-top: 2px;
}

/* 下半部分 */
.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}
@media (max-width: 900px) {
  .bottom-grid { grid-template-columns: 1fr; }
  .stat-grid { grid-template-columns: repeat(3, 1fr); }
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e1b4b;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.section-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 18px;
  background: linear-gradient(180deg, #7c3aed, #4f46e5);
  border-radius: 2px;
}

/* 状态条 */
.status-bars {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.bar-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.bar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.bar-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}
.bar-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.bar-count {
  font-size: 13px;
  color: #9ca3af;
  font-weight: 500;
}
.bar-track {
  height: 22px;
  background: #f3f0ff;
  border-radius: 11px;
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  border-radius: 11px;
  transition: width 1s cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 0;
}

/* 生命周期流程 */
.lifecycle-flow {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 8px 0;
  overflow-x: auto;
  gap: 4px;
}
.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  flex: 1;
  min-width: 80px;
  position: relative;
}
.flow-node {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  z-index: 1;
}
.flow-num {
  font-size: 15px;
  font-weight: 700;
  color: #fff;
}
.step-draft { background: linear-gradient(135deg, #6b7280, #9ca3af); }
.step-pending { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
.step-published { background: linear-gradient(135deg, #10b981, #34d399); }
.step-closed { background: linear-gradient(135deg, #ef4444, #f87171); }
.step-archived { background: linear-gradient(135deg, #7c3aed, #a78bfa); }

.flow-label {
  font-size: 13px;
  font-weight: 700;
  color: #1e1b4b;
  margin-top: 8px;
}
.flow-desc {
  font-size: 11px;
  color: #9ca3af;
  margin-top: 2px;
}
.flow-arrow {
  position: absolute;
  top: 12px;
  right: -18px;
  color: #d1c4e9;
}
.flow-arrow svg {
  width: 18px;
  height: 18px;
}
</style>