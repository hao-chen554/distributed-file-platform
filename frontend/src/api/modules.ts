import { http } from './http'

export const login = (data: { username: string; password: string }) => http.post('/auth/login', data)
export const register = (data: { username: string; password: string }) => http.post('/auth/register', data)
export const initUpload = (data: { originalName: string; md5: string; size: number; contentType?: string }) => http.post('/files/init', data)
export const uploadChunk = (fileId: number, index: number, chunk: Blob) => {
  const form = new FormData()
  form.append('chunk', chunk)
  return http.post(`/files/${fileId}/chunks/${index}`, form)
}
export const mergeFile = (fileId: number) => http.post(`/files/${fileId}/merge`)
export const fileProgress = (fileId: number) => http.get(`/files/${fileId}/progress`)
export const files = (page = 1, size = 10) => http.get('/files', { params: { page, size } })
export const createTask = (data: unknown) => http.post('/tasks', data)
export const tasks = (page = 1, size = 10) => http.get('/tasks', { params: { page, size } })
export const taskDetail = (id: number) => http.get(`/tasks/${id}`)
export const subTasks = (id: number) => http.get(`/tasks/${id}/subtasks`, { params: { page: 1, size: 200 } })
export const taskLogs = (id: number) => http.get(`/tasks/${id}/logs`, { params: { page: 1, size: 200 } })
export const retryTask = (id: number) => http.post(`/tasks/${id}/retry`)
export const executors = () => http.get('/executors')
export const dashboard = () => http.get('/tasks/dashboard')
