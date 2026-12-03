const day = new Intl.DateTimeFormat('en-US', { month: 'short', day: 'numeric' });
const month = new Intl.DateTimeFormat('en-US', { month: 'short', year: '2-digit' });
const full = new Intl.DateTimeFormat('en-US', { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' });

export const formatDay = (date: Date): string => day.format(date);
export const formatMonth = (date: Date): string => month.format(date);
export const formatFullDate = (date: Date): string => full.format(date);

export const formatUsd = (value: number): string =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(value);

export const formatCompactUsd = (value: number): string => {
  const abs = Math.abs(value);
  if (abs >= 1_000_000) {
    return `$${+(value / 1_000_000).toFixed(1)}M`;
  }
  return abs >= 1_000 ? `$${+(value / 1_000).toFixed(1)}k` : `$${value}`;
};
