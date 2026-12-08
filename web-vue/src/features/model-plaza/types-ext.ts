import type { PlazaCardModel } from './types';

export interface Filters {
  keyword: string | null;
  modelCategory: string | null;
  pricingMode: string | null;
  sortBy: 'updatedDesc' | 'updatedAsc' | 'nameAsc' | 'nameDesc';
}

export const DEFAULT_FILTERS: Filters = {
  keyword: null,
  modelCategory: null,
  pricingMode: null,
  sortBy: 'updatedDesc',
};

export interface ActiveChip {
  key: keyof Filters | string;
  label: string;
  removable?: boolean;
}

export function applyFrontendFilters(
  allRecords: PlazaCardModel[],
  filters: Filters,
): PlazaCardModel[] {
  let list = [...allRecords];
  switch (filters.sortBy) {
    case 'updatedAsc':
      list.sort((a, b) => toTs(a.updatedAt) - toTs(b.updatedAt)); break;
    case 'nameAsc':
      list.sort((a, b) => (a.modelName ?? '').localeCompare(b.modelName ?? '', 'zh-Hans-CN')); break;
    case 'nameDesc':
      list.sort((a, b) => (b.modelName ?? '').localeCompare(a.modelName ?? '', 'zh-Hans-CN')); break;
    case 'updatedDesc':
    default:
      list.sort((a, b) => toTs(b.updatedAt) - toTs(a.updatedAt));
  }
  return list;
}
function toTs(t: string | number | Date | null | undefined): number {
  if (!t) return 0;
  const d = new Date(t);
  return Number.isNaN(d.getTime()) ? 0 : d.getTime();
}

export function buildActiveChips(filters: Filters): ActiveChip[] {
  const chips: ActiveChip[] = [];
  if (filters.keyword) chips.push({ key: 'keyword', label: `搜索：${filters.keyword}`, removable: true });
  if (filters.modelCategory) chips.push({ key: 'modelCategory', label: categoryLabel(filters.modelCategory), removable: true });
  if (filters.pricingMode) chips.push({ key: 'pricingMode', label: pricingLabel(filters.pricingMode), removable: true });
  const sortChip = sortLabel(filters.sortBy);
  if (sortChip) chips.push({ key: 'sortBy', label: `排序：${sortChip}`, removable: filters.sortBy !== 'updatedDesc' });
  return chips;
}
export function categoryLabel(v: string): string {
  const map: Record<string, string> = { text: '文本', vision: '视觉', voice: '语音', embedding: '嵌入' };
  return map[v] ?? v;
}
export function pricingLabel(v: string): string {
  const map: Record<string, string> = { single: '单一价', tiered: '阶梯价', per_call: '按次' };
  return map[v] ?? v;
}
export function sortLabel(v: Filters['sortBy']): string {
  const map: Record<Filters['sortBy'], string> = {
    updatedDesc: '最新更新', updatedAsc: '最早更新',
    nameAsc: '名称 A-Z', nameDesc: '名称 Z-A',
  };
  return map[v] ?? v;
}
export function activeFilterCount(filters: Filters): number {
  let n = 0;
  if (filters.keyword) n++;
  if (filters.modelCategory) n++;
  if (filters.pricingMode) n++;
  if (filters.sortBy !== 'updatedDesc') n++;
  return n;
}
