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
      <li v-for="msg in list" :key="msg.id" class="item">
        <div class="meta">
          <b>{{ msg.author }}</b>
          <small>{{ new Date(msg.time).toLocaleString() }}</small>
        </div>
        <!-- 编辑态 只有自己发的留言才给编辑/删除 -->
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
            <button @click="openReply(msg.id)">回复</button>
          </div>
        </template>
        <div v-else>
          <p>{{ msg.content }}</p>
          <button @click="openReply(msg.id)">回复</button>
        </div>
        <!-- 回复输入框 -->
        <div v-if="replyingTo === msg.id" class="reply-box">
          <textarea v-model="replyDraft" rows="2" placeholder="回复…"></textarea>
          <button @click="submitReply(msg.id)">发送</button>
          <button @click="cancelReply">取消</button>
        </div>
        <ul v-if="msg.children && msg.children.length" class="children">
          <li v-for="c in msg.children" :key="c.id" class="reply-item">
            <div class="meta">
              <b>{{ c.author }}</b>
              <small>{{ new Date(c.time).toLocaleString() }}</small>
            </div>
            <p>{{ c.content }}</p>
            <div class="ops">
              <button v-if="c.author === author" @click="startEdit(c)">编辑</button>
              <button v-if="c.author === author" @click="remove(c.id)">删除</button>
            </div>
          </li>
        </ul>
      </li>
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

const router = useRouter()
const { username, logout } = useAuth()
const { list, pageNum, pages, loading, load, add, reply, update, remove } = useMessage()

const author = computed(() => username.value || '匿名')//带自动更新的变量
const draft = ref('')
const editingId = ref<number | null>(null)//这里的null是初始值
// 回复相关
const replyingTo = ref<number | null>(null)
const replyDraft = ref('')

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
function openReply(id: number) {
  replyingTo.value = id
  replyDraft.value = ''
}


function cancelReply() {
  replyingTo.value = null
  replyDraft.value = ''
}

async function submitReply(parentId: number) {
  const text = replyDraft.value.trim()
  if (!text) return
  try {
    await reply(parentId, text)      // 调 store 的 reply
    cancelReply()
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
