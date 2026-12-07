/**
 * Axios 实例：接口地址通过 VITE_API_BASE 注入，默认 /api/v1。
 * 统一拆包 { data, requestId }，错误统一抛出 ApiError。
 */
import axios, { type AxiosInstance } from 'axios'
import type { ApiEnvelope } from '@/types'

export interface ApiErrorBody {
  code: string
  message: string
  details: Record<string, unknown>
}

export const API_BASE: string =
  import.meta.env.VITE_API_BASE || '/api/v1'

export const http: AxiosInstance = axios.create({
  baseURL: API_BASE,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

/** 后端错误响应统一结构 */
export class ApiError extends Error {
  code: string
  details: Record<string, unknown>
  status: number

  constructor(status: number, payload: ApiErrorBody) {
    super(payload.message)
    this.name = 'ApiError'
    this.status = status
    this.code = payload.code
    this.details = payload.details ?? {}
  }
}

/** 从 axios 错误中解析后端 { code, message, details } 结构 */
function toApiErrorBody(error: unknown): ApiErrorBody {
  if (axios.isAxiosError(error)) {
    const status = error.response?.status ?? 0
    const payload = error.response?.data as Partial<ApiErrorBody> | undefined
    return {
      code: payload?.code ?? `HTTP_${status}`,
      message:
        payload?.message ??
        (error.code === 'ECONNABORTED'
          ? '请求超时，请稍后重试'
          : '网络异常，请检查后端服务是否启动'),
      details: payload?.details ?? {},
    }
  }
  return { code: 'UNKNOWN', message: '未知错误', details: {} }
}

/** GET：拆包 data 字段 */
export async function getJson<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  try {
    const res = await http.get<ApiEnvelope<T>>(url, { params })
    return res.data.data
  } catch (error) {
    throw new ApiError(0, toApiErrorBody(error))
  }
}

/** POST：拆包 data 字段 */
export async function postJson<T>(
  url: string,
  body?: Record<string, unknown>,
): Promise<T> {
  try {
    const res = await http.post<ApiEnvelope<T>>(url, body)
    return res.data.data
  } catch (error) {
    throw new ApiError(0, toApiErrorBody(error))
  }
}

/** PATCH：拆包 data 字段 */
export async function patchJson<T>(
  url: string,
  body?: Record<string, unknown>,
): Promise<T> {
  try {
    const res = await http.patch<ApiEnvelope<T>>(url, body)
    return res.data.data
  } catch (error) {
    throw new ApiError(0, toApiErrorBody(error))
  }
}
