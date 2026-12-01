import type { ScanRecord } from './api';

let items: ScanRecord[] = [];

export const historyCache = {
  set(list: ScanRecord[]) { items = list; },
  find(id: number) { return items.find((i) => i.id === id) ?? null; },
};
