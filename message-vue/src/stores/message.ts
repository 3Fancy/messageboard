import { ref } from 'vue'
import { request } from '../api/http'
import { getToken } from './auth'

export type Msg = {
  id: number
  author: string
  content: string
  time: number
}

type MessageVO = {
  id: number
  name: string
  content: string
  updateTime: string | null
}

const list = ref<Msg[]>([])

function toMsg(m: MessageVO): Msg {
  return {
    id: m.id,
    author: m.name,
    content: m.content,
    time: m.updateTime ? new Date(m.updateTime).getTime() : Date.now(),
  }
}

export function useMessage() {
  async function load() {
    const data = await request<MessageVO[]>({ url: '/message', method: 'GET' })
    list.value = data.map(toMsg)
  }

  async function add(content: string) {
    await request({
      url: '/message', method: 'POST',
      data: { content, token: getToken() },
    })
    await load()
  }

  async function update(id: number, content: string) {
    await request({
      url: `/message/${id}`, method: 'PUT',
      data: { content, token: getToken() },
    })
    await load()
  }

  async function remove(id: number) {
    await request({
      url: `/message/${id}`, method: 'DELETE',
      data: { token: getToken() },
    })
    await load()
  }

  return { list, load, add, update, remove }
}
