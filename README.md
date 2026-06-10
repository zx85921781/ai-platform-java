# 🤖 AI Platform — Java + Vue3 全栈 AI 创作平台

一站式 AI 平台：智能问答、AI 图片生成、AI 视频创作。

[![Tech](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot)](https://spring.io/)
[![Tech](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vue.js)](https://vuejs.org/)
[![Tech](https://img.shields.io/badge/Element_Plus-2.14-409EFF?logo=element)](https://element-plus.org/)
[![Tech](https://img.shields.io/badge/OpenAI-GPT--4o-green?logo=openai)](https://openai.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## ✨ 功能特性

| 功能 | 技术 | 说明 |
|------|------|------|
| 💬 智能问答 | GPT-4o | SSE 流式响应，Markdown 渲染，多轮对话 |
| 🎨 AI 图片 | DALL-E 3 | 8 种艺术风格，3 种尺寸，一键下载 |
| 🎬 AI 视频 | Replicate/Sora/演示 | 多服务商切换，视频预览播放 |

---

## 🏗️ 技术栈

**后端**
- Spring Boot 3.3 (Java 17)
- Spring Web + WebFlux (SSE 流式响应)
- Lombok
- Maven

**前端**
- Vue 3 (Composition API)
- Vite 8
- Element Plus (UI 组件库)
- Vue Router 4
- Pinia
- Axios

---

## 📁 项目结构

```
ai-platform-java/
├── backend/                        # Spring Boot 后端
│   ├── pom.xml                     # Maven 配置
│   └── src/main/java/com/aiplatform/
│       ├── AiPlatformApplication.java
│       ├── config/CorsConfig.java
│       ├── controller/
│       │   ├── ChatController.java     # 聊天 API (SSE)
│       │   ├── ImageController.java    # 图片生成 API
│       │   └── VideoController.java    # 视频生成 API
│       ├── dto/
│       │   ├── ChatRequest.java
│       │   ├── ImageRequest.java
│       │   └── VideoRequest.java
│       └── service/
│           ├── ChatService.java        # 聊天服务 (OpenAI 流式)
│           ├── ImageService.java       # 图片生成服务
│           └── VideoService.java       # 视频生成服务
├── frontend/                       # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/index.js
│       ├── api/index.js
│       ├── views/
│       │   ├── Home.vue
│       │   ├── Chat.vue
│       │   ├── ImageGen.vue
│       │   └── VideoGen.vue
│       └── components/
│           ├── NavBar.vue
│           ├── ChatBox.vue
│           ├── ImageGenerator.vue
│           └── VideoGenerator.vue
└── README.md
```

---

## 🚀 快速启动

### 环境要求

- **JDK 17+**
- **Maven 3.6+**
- **Node.js 18+**
- **OpenAI API Key**
从 https://platform.openai.com/api-keys 获取

### 1️⃣ 启动后端

```bash
cd backend

# 配置 API Key (Windows PowerShell)
$env:OPENAI_API_KEY="sk-your-api-key-here"

# 或 Linux/Mac
export OPENAI_API_KEY=sk-your-api-key-here

# 启动 Spring Boot
mvnw spring-boot:run
# 后端运行在 http://localhost:8080
```

### 2️⃣ 启动前端

```bash
cd frontend
npm install
npm run dev
# 前端运行在 http://localhost:5173
```

### 3️⃣ 访问应用

浏览器打开 **http://localhost:5173**

---

## 🔑 环境变量

| 变量 | 必填 | 说明 |
|------|------|------|
| `OPENAI_API_KEY` | ✅ | OpenAI API 密钥 |
| `OPENAI_BASE_URL` | ❌ | OpenAI API 代理地址 |
| `OPENAI_CHAT_MODEL` | ❌ | 聊天模型 (默认 gpt-4o) |
| `OPENAI_IMAGE_MODEL` | ❌ | 图片模型 (默认 dall-e-3) |
| `REPLICATE_API_KEY` | ❌ | Replicate API 密钥（视频生成） |

---

## 📖 使用指南

### 智能问答
1. 配置 `OPENAI_API_KEY`
2. 启动前后端
3. 进入「智能问答」页面
4. 输入问题，享受流式对话体验

### 图片生成
- 选择 8 种风格：自然写实 / 电影质感 / 摄影 / 油画 / 水彩 / 动漫 / 3D / 素描
- 选择 3 种尺寸：1:1 / 16:9 / 9:16
- 生成后支持预览、重新生成、下载

### 视频创作
- **演示模式**：无需任何 Key 即可体验
- **Replicate**：需配置 `REPLICATE_API_KEY`
- **OpenAI Sora**：需白名单权限

---

## 🚢 部署

### 后端打包

```bash
cd backend
mvnw clean package -DskipTests
java -jar target/ai-platform-backend-1.0.0.jar
```

### 前端打包

```bash
cd frontend
npm run build
# 将 dist/ 目录部署到 Nginx 等静态服务器
```

---

## 📄 License

MIT © 2026
