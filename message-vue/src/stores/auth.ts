import { ref, computed } from 'vue'
import { request } from '../api/http'

const TOKEN_KEY = 'authToken'
const NAME_KEY = 'userName'
//；local storage是键值对仓库

const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
const username = ref<string | null>(localStorage.getItem(NAME_KEY))
//读上一次的值
const isLogin = computed(() => !!token.value)//自动切换

type LoginData = { user: { name: string }; token: string }//后端登录接口返回一个token一个username

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function useAuth() {
  async function register(name: string, password: string): Promise<void> {
    await request({ url: '/user/register', method: 'POST', data: { name, password } })
  }
//把用户名和密码给后端，不返回任何东西
  async function login(name: string, password: string): Promise<void> {
    const data = await request<LoginData>({//调后端拿token
      url: '/user/login', method: 'POST', data: { name, password },
    })
    token.value = data.token
    username.value = data.user.name
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(NAME_KEY, data.user.name)
  }

  function logout() {
    token.value = null
    username.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(NAME_KEY)
  }

  return { token, username, isLogin, login, register, logout }
}
