import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 120000
})

// ========== 聊天 API ==========
export function chatStream(messages) {
  return fetch('http://localhost:8080/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ messages })
  })
}

// ========== 图片生成 API ==========
export function generateImage(prompt, size) {
  return api.post('/image', { prompt, size })
}

// ========== 视频生成 API ==========
export function generateVideo(prompt, provider, model) {
  return api.post('/video', { prompt, provider, model })
}

export default api