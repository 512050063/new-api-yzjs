import request from '@/utils/axios';
import type {
  PriceSource,
  PriceSyncApply,
  PriceSyncPreview,
} from './types';

export function isApiSuccess(response: { code?: number; success?: boolean }): boolean {
  return response?.code === 200 || response?.success === true;
}

export async function listSources(): Promise<PriceSource[]> {
  const res: any = await request.get('/api/price-source/list');
  return isApiSuccess(res) ? (res.data ?? []) : [];
}

export async function createSource(data: PriceSource): Promise<void> {
  await request.post('/api/price-source', data);
}

export async function updateSource(id: number, data: PriceSource): Promise<void> {
  await request.put(`/api/price-source/${id}`, data);
}

export async function deleteSource(id: number): Promise<void> {
  await request.delete(`/api/price-source/${id}`);
}

export async function previewSync(sourceIds?: number[]): Promise<PriceSyncPreview> {
  const res: any = await request.post('/api/price-sync/preview', sourceIds ?? []);
  if (!isApiSuccess(res)) throw new Error(res?.message || '预览失败');
  return res.data;
}

export async function applySync(data: PriceSyncApply): Promise<number> {
  const res: any = await request.post('/api/price-sync/apply', data);
  if (!isApiSuccess(res)) throw new Error(res?.message || '应用失败');
  return res.data;
}

export async function discardSync(taskId: number): Promise<void> {
  await request.delete(`/api/price-sync/task/${taskId}`);
}
