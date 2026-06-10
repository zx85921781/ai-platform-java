import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: 'AI Platform - 首页' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/Chat.vue'),
    meta: { title: '智能问答 - AI Platform' }
  },
  {
    path: '/image',
    name: 'ImageGen',
    component: () => import('@/views/ImageGen.vue'),
    meta: { title: 'AI 图片生成 - AI Platform' }
  },
  {
    path: '/video',
    name: 'VideoGen',
    component: () => import('@/views/VideoGen.vue'),
    meta: { title: 'AI 视频创作 - AI Platform' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title || 'AI Platform'
})

export default router