<script setup>
import { ref } from 'vue'
import { VideoCamera, MagicStick, VideoPlay, WarningFilled } from '@element-plus/icons-vue'
import { generateVideo } from '@/api'

const prompt = ref('')
const provider = ref('demo')
const model = ref('demo')
const loading = ref(false)
const result = ref(null)
const error = ref('')

const providers = [
  { id: 'openai-sora', name: 'OpenAI Sora', desc: 'OpenAI 官方文本到视频模型（需白名单）', available: false },
  { id: 'replicate', name: 'Replicate', desc: '开源社区视频模型，多种选择', available: true },
  { id: 'demo', name: '演示模式', desc: '查看 AI 视频生成效果演示', available: true }
]

const doGenerate = async () => {
  if (!prompt.value.trim() || loading.value) return
  loading.value = true
  error.value = ''
  result.value = null

  try {
    const res = await generateVideo(prompt.value, provider.value, model.value)
    result.value = res.data
  } catch (err) {
    error.value = err.response?.data?.error || err.message || '视频生成失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="video-page">
    <div class="page-header">
      <el-tag type="success" round>AI 视频创作</el-tag>
      <h2>AI 视频生成</h2>
      <p>输入文字描述，使用 AI 将创意转化为视频</p>
    </div>

    <el-row :gutter="20">
      <!-- Left: Input -->
      <el-col :md="8" :sm="24">
        <el-card class="input-card" shadow="never">
          <el-form label-position="top">
            <el-form-item label="选择服务商">
              <el-radio-group v-model="provider" style="width:100%">
                <div v-for="p in providers" :key="p.id" style="margin-bottom:8px">
                  <el-radio :value="p.id" :disabled="!p.available">
                    <span :class="{ 'opacity-50': !p.available }">
                      <strong>{{ p.name }}</strong>
                      <br><small style="color:#909399">{{ p.desc }}</small>
                    </span>
                  </el-radio>
                </div>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="描述你想要生成的视频">
              <el-input
                v-model="prompt"
                type="textarea"
                :rows="5"
                placeholder="例如：一只猫在月光下的屋顶上漫步，电影质感，慢动作..."
              />
            </el-form-item>

            <el-button
              type="success"
              size="large"
              :icon="MagicStick"
              :loading="loading"
              :disabled="!prompt.trim()"
              @click="doGenerate"
              style="width:100%"
              round
            >
              {{ loading ? 'AI 正在创作中...' : '生成视频' }}
            </el-button>
          </el-form>
        </el-card>
      </el-col>

      <!-- Right: Result -->
      <el-col :md="16" :sm="24">
        <!-- Error -->
        <el-alert
          v-if="error"
          :title="error"
          type="error"
          show-icon
          closable
          @close="error = ''"
          style="margin-bottom:16px"
        >
          <template #default>
            <p style="margin:0;font-size:12px">提示：可以先使用「演示模式」体验 AI 视频生成的效果</p>
          </template>
        </el-alert>

        <!-- Loading -->
        <el-card v-if="loading" class="result-card" shadow="never">
          <div class="loading-state">
            <el-icon :size="56" color="#67C23A" class="spinning"><MagicStick /></el-icon>
            <p class="loading-text">AI 正在生成视频...</p>
            <p class="loading-hint">这可能需要 1-3 分钟</p>
          </div>
        </el-card>

        <!-- Result -->
        <el-card v-if="result && !loading" class="result-card" shadow="never">
          <div class="video-container">
            <video
              :src="result.url"
              controls
              autoplay
              loop
              style="width:100%; border-radius: 8px;"
            >
              你的浏览器不支持视频播放
            </video>
          </div>
          <div class="result-info">
            <span>
              <el-icon><VideoPlay /></el-icon>
              服务商: {{ result.provider }} · 模型: {{ result.model }}
            </span>
            <el-tag type="success" size="small">生成成功</el-tag>
          </div>
        </el-card>

        <!-- Empty State -->
        <el-card v-if="!result && !loading && !error" class="result-card empty-state" shadow="never">
          <el-icon :size="48" color="#67C23A"><VideoCamera /></el-icon>
          <h3>开始你的创作</h3>
          <p>在左侧输入你想要生成的视频描述，选择生成服务，即可体验 AI 视频创作</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.video-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
.page-header {
  text-align: center;
  margin-bottom: 24px;
}
.page-header h2 {
  margin: 12px 0 8px;
  font-size: 28px;
}
.page-header p {
  color: #909399;
  margin: 0;
}
.input-card, .result-card {
  border-radius: 12px;
}
.opacity-50 {
  opacity: 0.5;
}
.loading-state {
  text-align: center;
  padding: 80px 0;
}
.loading-text {
  font-size: 16px;
  font-weight: 600;
  margin: 16px 0 8px;
}
.loading-hint {
  color: #909399;
  font-size: 13px;
}
.spinning {
  animation: spin 2s linear infinite;
}
@keyframes spin {
  from { transform: rotate(0deg) }
  to { transform: rotate(360deg) }
}
.result-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}
.empty-state {
  text-align: center;
  padding: 80px 40px;
  color: #909399;
}
.empty-state h3 {
  margin: 16px 0 8px;
}
</style>