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

    <!-- 查询（R）：v-for 把数组渲染成一条条留言
     ul无序列表，li列表中的一项-->
    <ul>
      <MessageItem
          v-for="m in list" :key="m.id"
          :msg="m" :author="author"
          @reply="(pid, t) => submitReply(pid, t)"
          @edit="startEdit"
          @delete="remove"
      />
    </ul>
    <p v-if="!list.length" class="empty">还没有留言，快来发第一条。</p>
    <div v-if="pages > 1" class="pager">
      <button v-for="p in pages" :key="p"
              :class="{ on: p === pageNum }"
              @click="goPage(p)">{{ p }}</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'
import { useMessage, type Msg } from '../stores/message'
import MessageItem from './messageitem.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const { username, logout } = useAuth()
const { list, pageNum, pages, load, add, reply, update, remove } = useMessage()

const author = computed(() => username.value || '匿名')//带自动更新的变量
const draft = ref('')
const editingId = ref<number | null>(null)//这里的null是初始值
// 回复框、层级缩进交给 MessageItem 组件自己管理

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
    ElMessage.error((e as Error).message)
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
async function submitReply(parentId: number, content: string) {
  try {
    await reply(parentId, content)      // 调 store 的 reply
  } catch (e) {
    window.alert((e as Error).message)
  }
}

function goPage(p: number) {
  load(p)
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
/* 让回复缩进 + 左边竖线，形成“挂在下面”的树状感 */
.children {
  list-style: none;
  margin: 8px 0 0 24px;          /* 左缩进，拉开层级 */
  padding: 0 0 0 12px;
  border-left: 2px solid #e0e0e0;
}
.reply-item {
  list-style: none;
  padding: 8px 0;
  border-bottom: 1px dashed #f0f0f0;
}
.reply-item:last-child {
  border-bottom: none;
}
.reply-item p {
  margin: 4px 0;
  font-size: 14px;
  color: #444;
}
.ops button {
  font-size: 12px;
  margin-right: 4px;
}
.reply-box {
  margin: 6px 0;
  padding: 8px;
  background: #fafafa;
  border-radius: 4px;
}
</style>
