// Holds the latest diagnosis so the result screen can show it (route params are not meant for large JSON).
import type { Diagnosis } from './api';

let latest: { diagnosis: Diagnosis; imageUri: string; at: number } | null = null;

export const scanStore = {
  set(diagnosis: Diagnosis, imageUri: string) {
    latest = { diagnosis, imageUri, at: Date.now() };
  },
  get() {
    return latest;
  },
};
