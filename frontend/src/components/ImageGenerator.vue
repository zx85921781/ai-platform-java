<script setup>
import { ref } from 'vue'
import { Picture, Download, Refresh, MagicStick } from '@element-plus/icons-vue'
import { generateImage } from '@/api'

const prompt = ref('')
const size = ref('1024x1024')
const style = ref('natural')
const loading = ref(false)
const imageUrl = ref(null)
const revisedPrompt = ref('')
const error = ref('')

const sizes = ['1024x1024', '1792x1024', '1024x1792']
const styles = [
  { label: '🎨 自然写实', value: 'natural' },
  { label: '🎬 电影质感', value: 'cinematic' },
  { label: '📷 摄影风格', value: 'photographic' },
  { label: '🖼️ 油画风格', value: 'oil-painting' },
  { label: '🌈 水彩风格', value: 'watercolor' },
  { label: '🦸 动漫风格', value: 'anime' },
  { label: '🎮 3D 渲染', value: '3d-render' },
  { label: '✏️ 素描风格', value: 'sketch' }
]

const stylePrompts = {
  natural: 'photorealistic, highly detailed, natural lighting, 8k quality',
  cinematic: 'cinematic lighting, movie poster quality, dramatic atmosphere',
  photographic: 'professional photography, sharp focus, studio lighting',
  'oil-painting': 'oil painting style, visible brushstrokes, rich textures',
  watercolor: 'watercolor painting, soft colors, flowing style',
  anime: 'anime style, manga art, vibrant colors, clean lines',
  '3d-render': '3D render, octane render, unreal engine, ray tracing',
  sketch: 'pencil sketch, charcoal drawing, detailed linework'
}

const doGenerate = async () => {
  if (!prompt.value.trim() || loading.value) return
  loading.value = true
  error.value = ''
  imageUrl.value = null
  revisedPrompt.value = ''

  try {
    const enhanced = `${prompt.value}, ${stylePrompts[style.value]}`
    const res = await generateImage(enhanced, size.value)
    imageUrl.value = res.data.imageUrl
    revisedPrompt.value = res.data.revisedPrompt || ''
  } catch (err) {
    error.value = err.response?.data?.error || err.message || '生成失败'
  } finally {
    loading.value = false
  }
}

const downloadImage = () => {
  if (!imageUrl.value) return
  const a = document.createElement('a')
  a.href = imageUrl.value
  a.download = `ai-image-${Date.now()}.png`
  a.click()
}
</script>

<template>
  <div class="image-page">
    <div class="page-header">
      <el-tag type="warning" round>DALL-E 3 图片生成</el-tag>
      <h2>AI 图片生成器</h2>
      <p>用文字描述你想要的画面，AI 将为你创造独一无二的图像</p>
    </div>

    <el-card class="input-card" shadow="never">
      <el-form label-position="top">
        <el-form-item label="描述你想要生成的图片">
          <el-input
            v-model="prompt"
            type="textarea"
            :rows="3"
            placeholder="例如：一只可爱的柴犬戴着墨镜在海滩上冲浪，日落时分，电影质感..."
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="图片尺寸">
              <el-radio-group v-model="size">
                <el-radio-button v-for="s in sizes" :key="s" :value="s">{{ s }}</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="风格选择">
              <el-select v-model="style" style="width:100%">
                <el-option v-for="s in styles" :key="s.value" :label="s.label" :value="s.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-button
          type="warning"
          size="large"
          :icon="MagicStick"
          :loading="loading"
          :disabled="!prompt.trim()"
          @click="doGenerate"
          style="width:100%"
          round
        >
          {{ loading ? 'AI 正在创作中...' : '生成图片' }}
        </el-button>
      </el-form>
    </el-card>

    <!-- Error -->
    <el-alert v-if="error" :title="error" type="error" show-icon closable @close="error = ''" style="margin-top:16px" />

    <!-- Loading -->
    <el-card v-if="loading" class="result-card" shadow="never">
      <div class="loading-state">
        <el-icon :size="48" color="#E6A23C" class="spinning"><MagicStick /></el-icon>
        <p>AI 正在创作中...</p>
      </div>
    </el-card>

    <!-- Result -->
    <el-card v-if="imageUrl && !loading" class="result-card" shadow="never">
      <div class="image-container">
        <img :src="imageUrl" :alt="prompt" class="generated-image" />
      </div>
      <div class="result-actions">
        <span v-if="revisedPrompt" class="revised-hint">{{ revisedPrompt }}</span>
        <div>
          <el-button type="primary" :icon="Refresh" @click="doGenerate" size="small">重新生成</el-button>
          <el-button type="success" :icon="Download" @click="downloadImage" size="small">下载</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.image-page {
  max-width: 800px;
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
.input-card {
  border-radius: 12px;
}
.result-card {
  margin-top: 16px;
  border-radius: 12px;
}
.loading-state {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}
.loading-state p {
  margin-top: 12px;
}
.spinning {
  animation: spin 2s linear infinite;
}
@keyframes spin {
  from { transform: rotate(0deg) }
  to { transform: rotate(360deg) }
}
.image-container {
  display: flex;
  justify-content: center;
}
.generated-image {
  max-width: 100%;
  max-height: 512px;
  border-radius: 8px;
}
.result-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}
.revised-hint {
  font-size: 12px;
  color: #909399;
  max-width: 60%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>