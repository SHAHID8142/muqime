const BN_DIGITS = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'] as const;

export function toBanglaDigits(input: string | number): string {
  return String(input).replace(/\d/g, (d) => BN_DIGITS[Number(d)]);
}

/**
 * Natural Bangla time-of-day label — avoids mixing Bangla digits with English AM/PM.
 */
export function banglaPeriod(hours24: number): string {
  if (hours24 < 4) return 'রাত';
  if (hours24 < 7) return 'ভোর';
  if (hours24 < 11) return 'সকাল';
  if (hours24 < 15) return 'দুপুর';
  if (hours24 < 17) return 'বিকাল';
  if (hours24 < 19) return 'সন্ধ্যা';
  return 'রাত';
}

export function formatBanglaTime(date: Date): string {
  const h24 = date.getHours();
  const h12 = h24 % 12 || 12;
  const mins = String(date.getMinutes()).padStart(2, '0');
  return `${banglaPeriod(h24)} ${toBanglaDigits(h12)}:${toBanglaDigits(mins)}`;
}

export function applyOffset(date: Date, offsetMinutes: number): Date {
  if (!offsetMinutes) return date;
  return new Date(date.getTime() + offsetMinutes * 60_000);
}

export function formatOffsetBadge(offsetMinutes: number): string | null {
  if (offsetMinutes === 0) return null;
  const sign = offsetMinutes > 0 ? '+' : '−';
  return `${sign}${toBanglaDigits(Math.abs(offsetMinutes))} মি`;
}

export function formatCountdownBn(target: Date, now: Date): string {
  const totalMins = Math.max(0, Math.round((target.getTime() - now.getTime()) / 60_000));
  if (totalMins === 0) return 'এখন ওয়াক্ত শুরু হচ্ছে';
  const hours = Math.floor(totalMins / 60);
  const mins = totalMins % 60;
  if (hours > 0 && mins > 0) {
    return `আরও ${toBanglaDigits(hours)} ঘণ্টা ${toBanglaDigits(mins)} মিনিট বাকি`;
  }
  if (hours > 0) {
    return `আরও ${toBanglaDigits(hours)} ঘণ্টা বাকি`;
  }
  return `আরও ${toBanglaDigits(mins)} মিনিট বাকি`;
}
