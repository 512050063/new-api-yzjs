import request from '@/utils/axios'
import type { HomePageContentResponse } from './types'

export async function getHomePageContent(): Promise<HomePageContentResponse> {
  const res = await request.get('/api/home_page_content')
  return res
}
