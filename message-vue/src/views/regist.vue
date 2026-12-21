<template>
  <div class="card">
    <h2>注册</h2>
    <form @submit.prevent="onSubmit">
      <input v-model="username" placeholder="用户名" required />
      <input v-model="password" type="password" placeholder="密码（至少 6 位）" required />
      <button :disabled="loading">{{ loading ? '注册中…' : '注册' }}</button>
    </form>
    <p v-if="err" class="err">{{ err }}</p>
    <p>已有账户？<router-link to="/login">去登录</router-link></p>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuth } from '../stores/auth';

const username = ref('');
const password = ref('');
const err = ref('');
const loading = ref(false);

const router = useRouter();
const { register } = useAuth();

function onSubmit() {
  err.value = '';
  if (password.value.length < 6) {
    err.value = '密码至少 6 位';
    return;
  }
  loading.value = true;
  register(username.value, password.value)
    .then(() => router.replace('/login'))
    .catch((e: Error) => (err.value = e.message))
    .finally(() => (loading.value = false));
}
</script>

<style scoped>
input {
  display: block;
  width: 100%;
  box-sizing: border-box;
  margin: 8px 0;
  padding: 8px;
}
button {
  width: 100%;
  padding: 8px;
  cursor: pointer;
}
.err {
  color: #d93025;
}
</style>
