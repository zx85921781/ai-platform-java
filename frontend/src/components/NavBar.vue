<script setup>
import { useRoute } from 'vue-router'
import { computed } from 'vue'
import { ChatDotRound, Picture, VideoCamera, HomeFilled } from '@element-plus/icons-vue'

const route = useRoute()

const links = [
  { path: '/', label: '首页', icon: HomeFilled },
  { path: '/chat', label: '智能问答', icon: ChatDotRound },
  { path: '/image', label: 'AI 图片', icon: Picture },
  { path: '/video', label: 'AI 视频', icon: VideoCamera }
]

const isActive = (path) => computed(() => route.path === path)
</script>

<template>
  <el-header class="navbar">
    <div class="navbar-inner">
      <router-link to="/" class="logo">
        <el-icon :size="24" color="#409EFF"><HomeFilled /></el-icon>
        <span class="logo-text">AI Platform</span>
      </router-link>

      <nav class="nav-links">
        <router-link
          v-for="link in links"
          :key="link.path"
          :to="link.path"
          :class="['nav-item', { active: route.path === link.path }]"
        >
          <el-icon><component :is="link.icon" /></el-icon>
          <span>{{ link.label }}</span>
        </router-link>
      </nav>
    </div>
  </el-header>
</template>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
}
.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
}
.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #409EFF, #67C23A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.nav-links {
  display: flex;
  gap: 4px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  text-decoration: none;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}
.nav-item:hover {
  background: #ecf5ff;
  color: #409EFF;
}
.nav-item.active {
  background: #ecf5ff;
  color: #409EFF;
}
@media (max-width: 640px) {
  .nav-item span {
    display: none;
  }
}
</style>