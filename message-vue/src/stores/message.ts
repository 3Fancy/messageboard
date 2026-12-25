import { ref } from 'vue'
import { request } from '../api/http'
import { getToken } from './auth'

export type Msg = {
  id: number
  author: string
  content: string
  time: number
  parentId:number|null
  children:Msg[]
}

type MessageVO = {
  id: number
  name: string
  content: string
  updateTime: string | null
  parentId:number|null
  children?:MessageVO[]
}

type PageResult={
  list:MessageVO[]
  pageNum:number
  pageSize:number
  total:number
  pages:number
}


function toMsg(m: MessageVO): Msg {
  return {
    id: m.id,
    author: m.name,
    content: m.content,
    time: m.updateTime ? new Date(m.updateTime).getTime() : Date.now(),
    parentId:m.parentId,
    children:(m.children||[]).map(toMsg)
  }
}

export function useMessage() {
  const list = ref<Msg[]>([])
  const pageNum=ref(1)
  const pages=ref(0)
  const total = ref(0)
  const loading = ref(false)

  async function load(pn = pageNum.value) {
    loading.value = true
    try {
      const data = await request<PageResult>({
        url: `/message/page?pageNum=${pn}&pageSize=10`,
        method: 'GET',
      })
      list.value = data.list.map(toMsg)   // 每条（含 children）过一遍翻译
      pageNum.value = data.pageNum
      pages.value = data.pages
      total.value = data.total
    } finally {
      loading.value = false
    }
  }
  async function add(content: string) {
      await request({
        url: '/message', method: 'POST',
        data: {content, token: getToken()},
      })
      await load(1)
    }

    // 增：发回复（新增）
  async function reply(parentId: number, content: string) {
      await request({
        url: '/message/reply', method: 'POST',
        data: { content, parentId, token: getToken() },
      })
      await load(pageNum.value)   // 留在当前页
    }
    //改
  async function update(id: number, content: string) {
      await request({
        url: `/message/${id}`, method: 'PUT',
        data: {content, token: getToken()},
      })
      await load(pageNum.value)
    }
    //删
  async function remove(id: number) {
    await request({
      url: `/message/${id}`, method: 'DELETE',
      data: {token: getToken()},
    })
    await load()
  }

  return {list, pageNum, pages, total, loading, load, add, reply, update, remove}
}