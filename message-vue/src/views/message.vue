<template>
  <div class="card">
    <h2>留言板</h2>
    <p class="who">当前用户：{{ author }}</p>

    <!-- 新增（C） -->
    <textarea v-model="draft" rows="3" placeholder="说点什么…"></textarea>
    <div class="btns">
      <button @click="submit">{{ editingId ? '保存修改' : '发布留言' }}</button>
      <button v-if="editingId" @click="cancelEdit">取消编辑</button>
      <button class="ghost" @click="logoutAndGo">退出登录</button>
    </div>

    <!-- 查询（R）：v-for 把数组渲染成一条条留言 -->
    <ul>
      <li v-for="msg in list" :key="msg.id" class="item">
        <div class="meta">
          <b>{{ msg.author }}</b>
          <small>{{ new Date(msg.time).toLocaleString() }}</small>
        </div>

        <!-- 只有自己发的留言才给编辑/删除 -->
        <template v-if="msg.author === author">
          <!-- 修改（U）：编辑态把正文换成输入框 -->
          <div v-if="editingId === msg.id">
            <textarea v-model="draft" rows="2"></textarea>
            <button @click="submit">保存</button>
            <button @click="cancelEdit">取消</button>
          </div>
          <div v-else>
            <p>{{ msg.content }}</p>
            <button @click="startEdit(msg)">编辑</button>
            <!-- 删除（D） -->
            <button @click="remove(msg.id)">删除</button>
          </div>
        </template>

        <p v-else>{{ msg.content }}</p>
      </li>
    </ul>

    <p v-if="!list.length" class="empty">还没有留言，快来发第一条。</p>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'
import { useMessage, type Msg } from '../stores/message'

const router = useRouter()
const { username, logout } = useAuth()
const { list, load, add, update, remove } = useMessage()

const author = computed(() => username.value || '匿名')
const draft = ref('')
const editingId = ref<number | null>(null)

onMounted(load)   // 进页面时从后端拉列表

async function submit() {
  const text = draft.value.trim()
  if (!text) return
  try {
    if (editingId.value) await update(editingId.value, text)
    else await add(text)          // 原来是 add(author.value, text)
    draft.value = ''
    editingId.value = null
  } catch (e) {
    window.alert((e as Error).message)
  }
}

function startEdit(msg: Msg) {
  editingId.value = msg.id
  draft.value = msg.content
}

function cancelEdit() {
  editingId.value = null
  draft.value = ''
}

function logoutAndGo() {
  logout()
  router.replace('/login')
}
</script>

<style scoped>
textarea {
  width: 100%;
  box-sizing: border-box;
  padding: 8px;
}
.btns {
  margin: 8px 0;
}
.item {
  list-style: none;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}
.meta {
  display: flex;
  justify-content: space-between;
}
.who {
  color: #666;
}
.empty {
  color: #999;
}
.ghost {
  background: #fff;
  border: 1px solid #ccc;
}
</style>
