<template>
  <!-- App.vue 只是相框：网址变到哪，router-view 这个坑就填哪个页面 -->
  <router-view />
</template>

<script setup lang="ts">
// 根组件不写业务逻辑，页面全部交给路由分发
</script>

<style>
/* 这里不加 scoped，所以是全局样式 */
/*body {
  margin: 0;
  font-family: -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  background: #f5f6f8;
  color: #222;
}*/
</style>
