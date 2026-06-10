<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { Promotion, Delete } from '@element-plus/icons-vue'
import { chatStream } from '@/api'

const messages = ref([
  {
    role: 'assistant',
    content: '👋 你好！我是 AI 智能助手，基于 GPT-4o 模型。\n\n我可以帮你：\n- 💬 回答各种问题\n- 📝 撰写文章、代码\n- 🧠 头脑风暴和创意\n- 📖 翻译和总结\n\n请随时向我提问！'
  }
])

const inputText = ref('')
const loading = ref(false)
const chatContainer = ref(null)

const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

const sendMessage = async () => {
  const content = inputText.value.trim()
  if (!content || loading.value) return

  messages.value.push({ role: 'user', content })
  inputText.value = ''
  loading.value = true

  // 添加空的助手消息作为占位
  messages.value.push({ role: 'assistant', content: '' })
  scrollToBottom()

  try {
    const response = await chatStream(
      messages.value.slice(0, -1).map(m => ({ role: m.role, content: m.content }))
    )

    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed || !trimmed.startsWith('data: ')) continue

        const data = trimmed.slice(6)
        if (data === '[DONE]') continue

        try {
          const parsed = JSON.parse(data)
          const delta = parsed.choices?.[0]?.delta?.content || ''
          if (delta) {
            const lastMsg = messages.value[messages.value.length - 1]
            if (lastMsg.role === 'assistant') {
              lastMsg.content += delta
            }
          }
        } catch {
          // 忽略解析错误
        }
      }
      scrollToBottom()
    }
  } catch (err) {
    const lastMsg = messages.value[messages.value.length - 1]
    lastMsg.content = '抱歉，请求出错了。请检查后端服务和 API Key 配置是否正确。'
  } finally {
    loading.value = false
  }
}

const clearChat = () => {
  messages.value = [{
    role: 'assistant',
    content: '对话已清空。有什么我可以帮你的吗？'
  }]
}

const handleKeydown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

onMounted(scrollToBottom)
</script>

<template>
  <div class="chat-wrapper">
    <!-- Header -->
    <div class="chat-header">
      <div class="chat-header-left">
        <el-avatar :size="36" :icon="Promotion" style="background: linear-gradient(135deg, #409EFF, #6a11cb)" />
        <div>
          <div class="chat-title">AI 智能助手</div>
          <div class="chat-subtitle">GPT-4o · 实时流式响应</div>
        </div>
      </div>
      <el-button text type="danger" @click="clearChat" :icon="Delete">
        清空对话
      </el-button>
    </div>

    <!-- Messages -->
    <div class="chat-messages" ref="chatContainer">
      <div
        v-for="(msg, i) in messages"
        :key="i"
        :class="['message-row', msg.role === 'user' ? 'user-row' : 'assistant-row']"
      >
        <el-avatar
          v-if="msg.role === 'assistant'"
          :size="32"
          :icon="Promotion"
          class="msg-avatar"
          style="background: linear-gradient(135deg, #409EFF, #6a11cb)"
        />
        <div :class="['message-bubble', msg.role]">
          <div v-if="msg.role === 'assistant'" class="markdown-body" v-html="msg.content.replace(/\n/g, '<br>')" />
          <div v-else>{{ msg.content }}</div>
        </div>
        <el-avatar
          v-if="msg.role === 'user'"
          :size="32"
          class="msg-avatar user-avatar"
        >
          U
        </el-avatar>
      </div>

      <!-- Loading dots -->
      <div v-if="loading && messages[messages.length - 1]?.content === ''" class="loading-dots">
        <span class="dot"></span><span class="dot"></span><span class="dot"></span>
      </div>
    </div>

    <!-- Input -->
    <div class="chat-input-area">
      <el-input
        v-model="inputText"
        placeholder="输入你的问题... (Enter 发送)"
        :disabled="loading"
        @keydown="handleKeydown"
        size="large"
        clearable
      >
        <template #append>
          <el-button
            type="primary"
            @click="sendMessage"
            :loading="loading"
            :disabled="!inputText.trim()"
          >
            发送
          </el-button>
        </template>
      </el-input>
    </div>
  </div>
</template>

<style scoped>
.chat-wrapper {
  max-width: 900px;
  margin: 0 auto;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin-top: 20px;
  margin-bottom: 20px;
}
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}
.chat-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}
.chat-title {
  font-weight: 600;
  font-size: 15px;
}
.chat-subtitle {
  font-size: 12px;
  color: #909399;
}
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}
.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.user-row {
  justify-content: flex-end;
}
.msg-avatar {
  flex-shrink: 0;
}
.user-avatar {
  background: #c0c4cc;
  font-size: 14px;
  font-weight: 600;
}
.message-bubble {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
}
.message-bubble.assistant {
  background: #f4f4f5;
  border-bottom-left-radius: 4px;
}
.message-bubble.user {
  background: #409EFF;
  color: #fff;
  border-bottom-right-radius: 4px;
}
.markdown-body {
  word-break: break-word;
}
.loading-dots {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}
.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #c0c4cc;
  animation: bounce 1.4s infinite ease-in-out both;
}
.dot:nth-child(1) { animation-delay: -0.32s }
.dot:nth-child(2) { animation-delay: -0.16s }
@keyframes bounce {
  0%, 80%, 100% { transform: scale(0) }
  40% { transform: scale(1) }
}
.chat-input-area {
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}
</style>