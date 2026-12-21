import axios, { type AxiosRequestConfig } from 'axios'

type Result<T> = { code: number; msg: string; data: T }

const http = axios.create({ baseURL: '/api' })

export async function request<T>(config: AxiosRequestConfig): Promise<T> {
    try {
        const res = await http.request<Result<T>>(config)
        if (res.data.code !== 200) throw new Error(res.data.msg || '请求失败')
        return res.data.data
    } catch (e) {
        if (axios.isAxiosError(e)) {
            const msg = (e.response?.data as Result<unknown> | undefined)?.msg
            throw new Error(msg || e.message)
        }
        throw e
    }
}
