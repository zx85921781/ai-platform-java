<script setup>
import NavBar from './components/NavBar.vue'
</script>

<template>
  <div class="app-container">
    <NavBar />
    <main class="main-content">
      <router-view />
    </main>
    <footer class="app-footer">
      <p>Built with ❤️ using Vue 3 · Spring Boot · Element Plus</p>
    </footer>
  </div>
</template>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}
.main-content {
  flex: 1;
}
.app-footer {
  text-align: center;
  padding: 16px 0;
  color: #999;
  font-size: 13px;
  border-top: 1px solid #e4e7ed;
  margin-top: auto;
}
</style>
