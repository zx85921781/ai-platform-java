<script setup>
import { ChatDotRound, Picture, VideoCamera, ArrowRight } from '@element-plus/icons-vue'

const features = [
  {
    path: '/chat',
    icon: ChatDotRound,
    title: '智能问答',
    desc: '基于 GPT-4o 的智能对话助手，支持流式响应和多轮对话',
    color: '#409EFF',
    bg: '#ecf5ff'
  },
  {
    path: '/image',
    icon: Picture,
    title: 'AI 图片生成',
    desc: '使用 DALL-E 3 将创意转化为精美图片，支持 8 种艺术风格',
    color: '#E6A23C',
    bg: '#fdf6ec'
  },
  {
    path: '/video',
    icon: VideoCamera,
    title: 'AI 视频创作',
    desc: '探索 AI 视频生成技术，支持文本到视频等多种生成方式',
    color: '#67C23A',
    bg: '#f0f9eb'
  }
]

const techStack = ['Vue 3', 'Spring Boot 3', 'Element Plus', 'OpenAI GPT-4o', 'DALL-E 3', 'MyBatis']
</script>

<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <el-tag type="primary" size="default" round>一站式 AI 创作平台</el-tag>
      <h1 class="hero-title">
        用 AI 释放你的
        <span class="gradient-text">创造力</span>
      </h1>
      <p class="hero-desc">
        智能问答、图片生成、视频创作 — 三大 AI 能力集于一身
      </p>
      <div class="hero-actions">
        <router-link to="/chat">
          <el-button type="primary" size="large" round>
            开始体验 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </router-link>
        <el-button size="large" round @click="() => window.open('https://github.com/zx85921781/ai-platform-java', '_blank')">
          查看源码
        </el-button>
      </div>
    </section>

    <!-- Features -->
    <section class="features">
      <el-row :gutter="20">
        <el-col v-for="f in features" :key="f.path" :md="8" :sm="24" style="margin-bottom: 20px">
          <router-link :to="f.path" class="feature-card-link">
            <el-card shadow="hover" class="feature-card">
              <div class="feature-icon" :style="{ background: f.bg }">
                <el-icon :size="28" :color="f.color"><component :is="f.icon" /></el-icon>
              </div>
              <h3>{{ f.title }}</h3>
              <p>{{ f.desc }}</p>
            </el-card>
          </router-link>
        </el-col>
      </el-row>
    </section>

    <!-- Tech Stack -->
    <section class="tech-stack">
      <p class="tech-label">技术栈</p>
      <div class="tech-tags">
        <el-tag v-for="tech in techStack" :key="tech" class="tech-tag" effect="plain">{{ tech }}</el-tag>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.hero {
  text-align: center;
  padding: 80px 0 60px;
}
.hero-title {
  font-size: 48px;
  font-weight: 800;
  margin: 20px 0 16px;
  letter-spacing: -1px;
}
.gradient-text {
  background: linear-gradient(135deg, #409EFF, #67C23A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.hero-desc {
  font-size: 18px;
  color: #909399;
  margin-bottom: 32px;
}
.hero-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.features {
  padding: 40px 0 60px;
}
.feature-card-link {
  text-decoration: none;
}
.feature-card {
  cursor: pointer;
  border-radius: 12px;
  transition: transform 0.2s;
}
.feature-card:hover {
  transform: translateY(-4px);
}
.feature-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}
.feature-card h3 {
  font-size: 18px;
  margin-bottom: 8px;
}
.feature-card p {
  font-size: 14px;
  color: #909399;
  line-height: 1.6;
}
.tech-stack {
  text-align: center;
  padding-bottom: 60px;
}
.tech-label {
  font-size: 13px;
  color: #c0c4cc;
  margin-bottom: 12px;
}
.tech-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}
.tech-tag {
  font-size: 12px;
}
@media (max-width: 768px) {
  .hero-title { font-size: 32px; }
  .hero-desc { font-size: 15px; }
}
</style>