<template>
  <div class="card">
    <h2>登录</h2>
    <!-- @submit.prevent：提交表单但不让浏览器刷新页面 -->
    <form @submit.prevent="onSubmit">
      <!-- v-model：把输入框的内容和 username 变量双向绑定 -->
      <input v-model="username" placeholder="用户名" required />
      <input v-model="password" type="password" placeholder="密码" required />
      <button :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
      <!--{{}}显示变量 ？：三元表达式 disabled禁用-->
    </form>
    <p v-if="err" class="err">{{ err }}</p>
    <!--v-if 判断真假，控制本行是否显示-->
    <p>没有账户？点击<router-link to="/regist">注册</router-link></p>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useAuth } from '../stores/auth';
//即响应式变量，ref的话修改了会在页面显示

const username = ref('');
const password = ref('');
const err = ref('');
const loading = ref(false);

const router = useRouter();
const route = useRoute();
const { login, isLogin } = useAuth();

// 已经登录的人不该再看到登录页
if (isLogin.value) router.replace('/message');

function onSubmit() {
  err.value = '';
  loading.value = true;
  login(username.value, password.value)
    .then(() => {
      // 登录成功后回到原本想去的那页，没有就进留言板
      router.replace((route.query.redirect as string) || '/message');
    })
    .catch((e: Error) => {
      err.value = e.message;
    })
    .finally(() => {
      loading.value = false;
    });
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
