import { inject } from 'vue'
import { ElMessage } from 'element-plus'
import { useStore } from '@/stores/my'

export function useBlog() {
  const axios = inject('axios')
  const store = useStore()
  async function request(method, url, params, data) {
    try {
      const { data: result } = await axios({ url: '/api/' + url, method, params, data })
      if (!result.success) throw Error(result.msg || '操作失败')
      return result.map
    } catch (e) {
      if (e.response?.status === 401) store.user.user = null
      ElMessage.error(e.response?.data?.msg || e.message)
      throw e
    }
  }
  return {
    get: async (url, params) => (await request('get', url, params)).data,
    post: async (url, params, data) => (await request('post', url, params, data)).data,
    page: (url, params, data) => request('post', url, params, data)
  }
}
export const states = {published:'已发布', draft:'草稿', scheduled:'定时发布', offline:'已下架'}
export const stamp = v => String(v || '').replace('T',' ').slice(0,19)
