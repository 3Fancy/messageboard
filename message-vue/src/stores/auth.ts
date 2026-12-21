import { ref, computed } from 'vue'
import { request } from '../api/http'

const TOKEN_KEY = 'authToken'
const NAME_KEY = 'userName'

const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
const username = ref<string | null>(localStorage.getItem(NAME_KEY))
const isLogin = computed(() => !!token.value)

type LoginData = { user: { name: string }; token: string }

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function useAuth() {
  async function register(name: string, password: string): Promise<void> {
    await request({ url: '/user/register', method: 'POST', data: { name, password } })
  }

  async function login(name: string, password: string): Promise<void> {
    const data = await request<LoginData>({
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
