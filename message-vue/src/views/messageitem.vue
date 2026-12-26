<template>
  <li class="msg-item">
    <div class="meta">
      <b>{{ msg.author }}</b>
      <small>{{ fmt(msg.time) }}</small>
    </div>
    <p>{{ msg.content }}</p>
    <div class="ops">
      <button @click="replying = !replying">回复</button>
      <button v-if="msg.author === author" @click="emit('edit', msg)">编辑</button>
      <button v-if="msg.author === author" @click="emit('delete', msg.id)">删除</button>
    </div>

    <!-- 回复框：任意层级都有 -->
    <div v-if="replying" class="reply-box">
      <textarea v-model="text" rows="2" placeholder="回复…"></textarea>
      <button @click="send">发送</button>
      <button @click="replying = false">取消</button>
    </div>

    <!-- ★ 递归：自己渲染自己的 children，层级 +1 -->
    <ul v-if="msg.children && msg.children.length" class="children">
      <MessageItem
          v-for="c in msg.children" :key="c.id"
          :msg="c" :author="author" :depth="depth + 1"
          @reply="(pid, t) => emit('reply', pid, t)"
          @edit="m => emit('edit', m)"
          @delete="id => emit('delete', id)"
      />
    </ul>
  </li>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Msg } from '../stores/message'

defineOptions({ name: 'MessageItem' })   // 显式声明，保证 <MessageItem> 自引用能解析
const props = defineProps<{ msg: Msg; author: string; depth?: number }>()
const emit = defineEmits<{
  reply: [pid: number, t: string]
  edit: [msg: Msg]
  delete: [id: number]
}>()
const depth = props.depth ?? 0
const replying = ref(false)
const text = ref('')

function send() {
  const t = text.value.trim()
  if (!t) return
  emit('reply', props.msg.id, t)   // ★ 回复“当前这条”，不管它是主留言还是回复
  text.value = ''
  replying.value = false
}
const fmt = (s: number) => new Date(s).toLocaleString()
</script>

<style scoped>
.msg-item { list-style: none; padding: 6px 0; }
.children {
  list-style: none;
  margin-left: 20px;            /* 每层缩进 20px，递归后自动层层递进 */
  padding-left: 10px;
  border-left: 2px solid #e0e0e0;
}
.reply-box { margin: 6px 0; padding: 6px; background: #fafafa; border-radius: 4px; }
.ops button { font-size: 12px; margin-right: 4px; }
</style>