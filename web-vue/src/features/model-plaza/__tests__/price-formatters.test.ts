import { describe, expect, it } from 'vitest';
import {
  fmtNum,
  fmtK,
  fmtM,
  fmtDate,
  fmtDateTime,
  splitModalities,
  dashIfEmpty,
  fmtTokensRange,
} from '../lib/price-formatters';

describe('price-formatters / pure formatters', () => {
  describe('fmtNum', () => {
    it('小数精度格式化并去尾零', () => {
      expect(fmtNum(0.12, 4)).toBe('0.12');
      expect(fmtNum(0.0025, 4)).toBe('0.0025');
      expect(fmtNum(10, 4)).toBe('10');
      expect(fmtNum(null)).toBe('-');
      expect(fmtNum(undefined)).toBe('-');
      expect(fmtNum(NaN)).toBe('-');
    });
  });

  describe('fmtK / fmtM', () => {
    it('fmtK 千单位格式化', () => {
      expect(fmtK(1500)).toBe('1.5K');
      expect(fmtK(500)).toBe('500');
      expect(fmtK(null)).toBe('-');
    });
    it('fmtM 百万单位格式化', () => {
      expect(fmtM(1_500_000)).toBe('1.5M');
      expect(fmtM(1500)).toBe('1.5K');
      expect(fmtM(500)).toBe('500');
    });
  });

  describe('fmtDate / fmtDateTime', () => {
    it('日期格式化', () => {
      expect(fmtDate(new Date(2025, 6, 30))).toBe('2025-07-30');
      expect(fmtDate('2025-07-30T12:34:56Z').slice(0, 4)).toBe('2025');
      expect(fmtDate(null)).toBe('-');
      expect(fmtDate(undefined)).toBe('-');
    });
    it('日期时间格式化', () => {
      const d = new Date(2025, 6, 30, 8, 5);
      expect(fmtDateTime(d)).toBe('2025-07-30 08:05');
      expect(fmtDateTime(null)).toBe('-');
    });
  });

  describe('splitModalities', () => {
    it('字符串逗号分隔 + 去空', () => {
      expect(splitModalities('text, vision, ,audio')).toEqual(['text', 'vision', 'audio']);
    });
    it('已是数组则 trim + 去空', () => {
      expect(splitModalities([' text ', '', 'vision'])).toEqual(['text', 'vision']);
    });
    it('空值 → 空数组', () => {
      expect(splitModalities(undefined)).toEqual([]);
      expect(splitModalities(null)).toEqual([]);
    });
  });

  describe('dashIfEmpty', () => {
    it('空值返回默认 -', () => {
      expect(dashIfEmpty(null)).toBe('-');
      expect(dashIfEmpty(undefined)).toBe('-');
      expect(dashIfEmpty('')).toBe('-');
      expect(dashIfEmpty('   ')).toBe('-');
      expect(dashIfEmpty(NaN)).toBe('-');
    });
    it('非空转字符串 + 自定义 dashStr', () => {
      expect(dashIfEmpty(0)).toBe('0');
      expect(dashIfEmpty('hello')).toBe('hello');
      expect(dashIfEmpty(null, 'N/A')).toBe('N/A');
    });
  });

  describe('fmtTokensRange', () => {
    it('全空 → -', () => {
      expect(fmtTokensRange(null, null)).toBe('-');
      expect(fmtTokensRange(undefined, undefined)).toBe('-');
    });
    it('min=0, max=-1 → 全量', () => {
      expect(fmtTokensRange(0, -1)).toBe('全量');
    });
    it('max=-1 且 min!=0 → xxxK ~ ∞', () => {
      expect(fmtTokensRange(4, -1)).toBe('4K ~ ∞');
    });
    it('普通区间 → xxxK ~ yyyK', () => {
      expect(fmtTokensRange(8, 128)).toBe('8K ~ 128K');
    });
  });
});
