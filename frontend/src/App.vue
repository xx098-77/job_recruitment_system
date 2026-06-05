<template>
  <div class="app-shell">
    <!-- 顶栏 -->
    <header class="app-header">
      <div class="header-inner">
        <div class="brand">
          <div class="brand-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
          </div>
          <div class="brand-text">
            <span class="brand-title">招聘管理</span>
            <span class="brand-subtitle">Recruitment System</span>
          </div>
        </div>
        <nav class="nav-links">
          <router-link to="/" class="nav-item" exact-active-class="nav-active">
            <span class="nav-icon">&#9776;</span>
            <span>岗位列表</span>
          </router-link>
          <router-link to="/approval" class="nav-item" active-class="nav-active">
            <span class="nav-icon">&#10003;</span>
            <span>审批管理</span>
          </router-link>
          <router-link to="/dashboard" class="nav-item" active-class="nav-active">
            <span class="nav-icon">&#9783;</span>
            <span>统计看板</span>
          </router-link>
        </nav>
      </div>
    </header>

    <!-- 主体 -->
    <main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ===== 顶栏 ===== */
.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid rgba(124, 58, 237, 0.1);
  box-shadow: 0 1px 8px rgba(108, 63, 170, 0.06);
}
.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 28px;
}

/* 品牌区 */
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  user-select: none;
}
.brand-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #7c3aed, #4f46e5);
  border-radius: 10px;
  color: #fff;
  box-shadow: 0 4px 12px rgba(124, 58, 237, 0.3);
}
.brand-icon svg {
  width: 20px;
  height: 20px;
}
.brand-text {
  display: flex;
  flex-direction: column;
}
.brand-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e1b4b;
  line-height: 1.2;
  letter-spacing: 0.5px;
}
.brand-subtitle {
  font-size: 10px;
  font-weight: 500;
  color: #a78bfa;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

/* 导航 */
.nav-links {
  display: flex;
  gap: 4px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 18px;
  border-radius: 10px;
  text-decoration: none;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.25s;
  position: relative;
}
.nav-item:hover {
  color: var(--primary, #7c3aed);
  background: rgba(124, 58, 237, 0.06);
}
.nav-active {
  color: #7c3aed;
  background: rgba(124, 58, 237, 0.08);
  font-weight: 600;
}
.nav-active::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 18px;
  right: 18px;
  height: 2px;
  background: linear-gradient(90deg, #7c3aed, #4f46e5);
  border-radius: 1px;
}
.nav-icon {
  font-size: 15px;
}

/* 主体 */
.app-main {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  padding: 28px;
  box-sizing: border-box;
}

/* 路由切换动画 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>