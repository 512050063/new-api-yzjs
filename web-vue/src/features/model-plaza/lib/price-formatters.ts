export function fmtNum(n: number | null | undefined, digits = 4): string {
  if (n == null || Number.isNaN(n)) return '-';
  const fixed = Number(n).toFixed(digits);
  return fixed.replace(/\.?0+$/, '');
}

export function fmtK(n: number | null | undefined, digits = 2): string {
  if (n == null || Number.isNaN(n)) return '-';
  const v = Number(n);
  if (v >= 1000) return fmtNum(v / 1000, digits) + 'K';
  return String(v);
}

export function fmtM(n: number | null | undefined, digits = 2): string {
  if (n == null || Number.isNaN(n)) return '-';
  const v = Number(n);
  if (v >= 1_000_000) return fmtNum(v / 1_000_000, digits) + 'M';
  if (v >= 1000) return fmtK(v, digits);
  return String(v);
}

export function fmtDate(d: Date | string | number | null | undefined): string {
  if (d == null) return '-';
  const date = typeof d === 'object' && d instanceof Date ? d : new Date(d);
  if (Number.isNaN(date.getTime())) return '-';
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function fmtDateTime(d: Date | string | number | null | undefined): string {
  if (d == null) return '-';
  const date = typeof d === 'object' && d instanceof Date ? d : new Date(d);
  if (Number.isNaN(date.getTime())) return '-';
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hh = String(date.getHours()).padStart(2, '0');
  const mm = String(date.getMinutes()).padStart(2, '0');
  return `${y}-${m}-${day} ${hh}:${mm}`;
}

export function splitModalities(s?: string | string[]): string[] {
  if (s == null) return [];
  const arr = Array.isArray(s) ? s : String(s).split(',');
  return arr.map(x => (x ?? '').trim()).filter(Boolean);
}

export function dashIfEmpty(v: unknown, dashStr = '-'): string {
  if (v == null) return dashStr;
  if (typeof v === 'number' && Number.isNaN(v)) return dashStr;
  if (typeof v === 'string' && v.trim() === '') return dashStr;
  return String(v);
}

export function fmtTokensRange(
  min: number | undefined | null,
  max: number | undefined | null,
): string {
  const hasMin = min != null && !Number.isNaN(min);
  const hasMax = max != null && !Number.isNaN(max);
  if (!hasMin && !hasMax) return '-';
  if (hasMin && hasMax && min === 0 && max === -1) return '全量';
  if (hasMax && max === -1) return `${fmtK(min ?? 0)}K ~ ∞`;
  if (hasMin && hasMax) return `${fmtK(min)}K ~ ${fmtK(max)}K`;
  if (hasMin) return `${fmtK(min)}K`;
  return `${fmtK(max)}K`;
}
