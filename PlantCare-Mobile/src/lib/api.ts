// Client for the existing PlantCare Java backend (port 8080). The Java backend forwards scans to the
// local AI service and saves history in SQLite. The phone must use the PC's Wi-Fi address - never localhost.
import AsyncStorage from '@react-native-async-storage/async-storage';
import Constants from 'expo-constants';
import * as SecureStore from 'expo-secure-store';
import { Platform } from 'react-native';

const CLOUD_URL = process.env.EXPO_PUBLIC_API_URL?.trim();
const SERVER_KEY = CLOUD_URL ? 'plantcare.serverUrl.cloud.v1' : 'plantcare.serverUrl';

// Default server: in Expo Go / development the app was loaded from the PC's Expo server, so the Java backend
// is on that same PC (same Wi-Fi address, port 8080). A standalone APK uses app.json "extra.apiBaseUrl".
// A server saved in Settings always wins.
function defaultServer(): string {
  if (CLOUD_URL) return normalizeServer(CLOUD_URL);
  const hostUri = Constants.expoConfig?.hostUri; // e.g. "192.168.1.23:8081" when running from `expo start`
  const host = hostUri?.split(':')[0];
  if (host && host !== 'localhost' && host !== '127.0.0.1') return `http://${host}:8080`;
  return (Constants.expoConfig?.extra as { apiBaseUrl?: string } | undefined)?.apiBaseUrl ?? 'http://192.168.1.10:8080';
}
const DEFAULT_SERVER = defaultServer();

let cachedServer: string | null = null;
let sessionToken: string | null = null;
let sessionExpired: (() => void) | null = null;
export function onSessionExpired(callback: (() => void) | null) { sessionExpired = callback; }
const SESSION_KEY = 'plantcare.cloud.session.v1';
const canPersist = !!CLOUD_URL && Platform.OS !== 'web';
let storageWork: Promise<unknown> = Promise.resolve();
function writeSession(value: string | null) {
  if (!canPersist) return Promise.resolve();
  const work = storageWork.catch(() => {}).then(() => value === null ? SecureStore.deleteItemAsync(SESSION_KEY) : SecureStore.setItemAsync(SESSION_KEY, value));
  storageWork = work;
  return work;
}
export function clearSession() { sessionToken = null; return writeSession(null); }
async function acceptSession(r: { user: User; token: string }): Promise<User> {
  if (!r.token) throw new ApiError('Server did not issue a session token.');
  sessionToken = r.token;
  try { await writeSession(r.token); } catch { /* Keep the current in-memory login if device storage is unavailable. */ }
  return r.user;
}
export async function restoreSession(): Promise<User | null> {
  if (!canPersist) return null;
  await storageWork.catch(() => {});
  const token = await SecureStore.getItemAsync(SESSION_KEY);
  if (!token) return null;
  sessionToken = token;
  try { const r = await request<{ success: true; user: User }>('/session'); return r.user; }
  catch (e) { if (e instanceof ApiError && e.status === 401) { await clearSession().catch(() => {}); return null; } sessionToken = null; throw e; }
}

export function normalizeServer(input: string): string {
  let s = input.trim().replace(/\/+$/, '');
  if (!/^https?:\/\//i.test(s)) s = CLOUD_URL ? `https://${s}` : `http://${s}`;
  s = s.replace(/\/api$/i, '');
  if (CLOUD_URL && !/^https:\/\//i.test(s)) throw new Error('Production server requires HTTPS.');
  if (/^http:\/\//i.test(s) && !/:\d+$/.test(s.replace(/^https?:\/\//i, ''))) s = `${s}:8080`;
  return s;
}

export async function getServer(): Promise<string> {
  if (cachedServer) return cachedServer;
  try {
    cachedServer = CLOUD_URL ? DEFAULT_SERVER : (await AsyncStorage.getItem(SERVER_KEY)) || DEFAULT_SERVER;
  } catch {
    cachedServer = DEFAULT_SERVER;
  }
  return cachedServer;
}

export async function setServer(url: string): Promise<string> {
  const s = normalizeServer(url);
  if (CLOUD_URL && s !== DEFAULT_SERVER) throw new Error('This build uses the configured PlantCare cloud server.');
  if (cachedServer && cachedServer !== s) { await clearSession().catch(() => {}); sessionExpired?.(); }
  cachedServer = s;
  await AsyncStorage.setItem(SERVER_KEY, s);
  return s;
}

export class ApiError extends Error {
  constructor(message: string, public status?: number) {
    super(message);
  }
}

/** Address of the PC that served the app in Expo Go (changes when the PC joins another Wi-Fi). */
export function detectedServer(): string | null {
  if (CLOUD_URL) return null;
  const host = Constants.expoConfig?.hostUri?.split(':')[0];
  return host && host !== 'localhost' && host !== '127.0.0.1' ? `http://${host}:8080` : null;
}

async function send(server: string, path: string, init: RequestInit, timeoutMs: number): Promise<Response> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(`${server}/api${path}`, {
      ...init,
      headers: { 'Content-Type': 'application/json', Accept: 'application/json', ...(init.headers ?? {}), ...(sessionToken && path !== '/login' && path !== '/register' ? { Authorization: `Bearer ${sessionToken}` } : {}) },
      signal: controller.signal,
    });
  } finally {
    clearTimeout(timer);
  }
}

async function request<T>(path: string, init: RequestInit = {}, timeoutMs = 20000): Promise<T> {
  let server = await getServer();
  let res: Response;
  try {
    res = await send(server, path, init, timeoutMs);
  } catch (e: unknown) {
    const aborted = e instanceof Error && e.name === 'AbortError';
    if (CLOUD_URL) throw new ApiError(`Cannot reach the PlantCare cloud server. Check your internet connection and try again.`);
    // The PC may have moved to another Wi-Fi: a saved old address then fails. If Expo Go knows the PC's
    // current address, try it once and remember it when it works.
    // (An old address on another Wi-Fi usually times out instead of being refused, so retry on both.)
    const fresh = detectedServer();
    if (fresh && fresh !== server && !sessionToken) {
      try {
        res = await send(fresh, path, init, timeoutMs);
        server = await setServer(fresh);
      } catch {
        throw new ApiError(`Cannot reach the PlantCare server (tried ${server} and ${fresh}). Make sure your phone and PC are on the same Wi-Fi, the PC firewall allows port 8080, and the server address in Server settings is correct.`);
      }
    } else {
      throw new ApiError(
        aborted
          ? `The PlantCare server at ${server} did not answer in time. If the PC joined another Wi-Fi, open Server settings and enter its new address; otherwise try again.`
          : `Cannot reach the PlantCare server at ${server}. Make sure your phone and PC are on the same Wi-Fi, the PC firewall allows port 8080, and the server address in Server settings is correct.`,
      );
    }
  }
  let data: any = null;
  try {
    data = await res.json();
  } catch {
    throw new ApiError(`The server returned an unexpected response (HTTP ${res.status}).`, res.status);
  }
  if (res.status === 401 && path !== '/login' && path !== '/register') { await clearSession().catch(() => {}); sessionExpired?.(); }
  if (!res.ok || data?.success === false) {
    throw new ApiError(data?.error || data?.detail || `Request failed (HTTP ${res.status}).`, res.status);
  }
  return data as T;
}

// ------------------------------------------------------------------ types (match the backend JSON)
export interface User { id: number; fullName: string; email: string }

export interface Care { wateringEn: string; wateringUr: string; sunlightEn: string; sunlightUr: string; generalEn: string; generalUr: string }

export interface Diagnosis {
  plantNameEn: string; plantNameUr: string; scientificName?: string | null;
  category: string; categoryUr?: string | null; speciesConfidence: number; speciesValidated?: boolean | null;
  alternatives: { nameEn: string; nameUr: string; probability: number }[];
  healthStatus: 'healthy' | 'diseased' | 'possibly_diseased' | 'physical_damage' | 'uncertain' | 'unsupported';
  diagnosisType?: 'trained_model' | 'visual_estimate' | 'healthy' | null;
  diseaseNameEn?: string | null; diseaseNameUr?: string | null;
  confidence: number; confidenceLevel: 'low' | 'medium' | 'high';
  confidenceNoteEn: string; confidenceNoteUr: string;
  symptomsEn: string[]; symptomsUr: string[]; causesEn: string[]; causesUr: string[];
  treatmentEn: string[]; treatmentUr: string[]; homeRemediesEn: string[]; homeRemediesUr: string[];
  preventionEn: string[]; preventionUr: string[]; medicinesEn: string[]; medicinesUr: string[];
  warningsEn: string[]; warningsUr: string[];
  explanationEn: string; explanationUr: string;
  care: Care; modelEngine?: string;
}

export interface ScanRecord {
  id: number; plantSpecies: string; problemEn: string; problemUr: string;
  diagnosisEn: string; diagnosisUr: string; remedyEn: string; remedyUr: string; scannedAt: string;
}

export interface Stats { totalScans: number; myPlants: number; growthLogs: number; totalActivities: number }

export interface TroubleshootItem {
  id: string; titleEn: string; titleUr: string; category: string; summaryEn: string; summaryUr: string;
  causesEn: string[] | string; causesUr: string[] | string; remediesEn: string[] | string; remediesUr: string[] | string;
  preventionEn: string[] | string; preventionUr: string[] | string;
}

// ------------------------------------------------------------------ endpoints
export const api = {
  logout: async () => { try { if (sessionToken) await request('/logout', { method: 'POST' }); } finally { await clearSession(); } },
  login: (email: string, password: string) =>
    request<{ success: true; user: User; token: string }>('/login', { method: 'POST', body: JSON.stringify({ email, password }) }).then(acceptSession),

  register: (fullName: string, email: string, password: string, confirmPassword: string) =>
    request<{ success: true; user: User; token: string }>('/register', {
      method: 'POST', body: JSON.stringify({ fullName, email, password, confirmPassword }),
    }).then(acceptSession),

  /** Sends the real photo (JPEG base64) to the Java backend -> local AI. Can take a while on a slow PC. */
  scan: (userId: number, imageBase64: string) =>
    request<Diagnosis>('/scan', {
      method: 'POST', body: JSON.stringify({ userId, imageBase64, mimeType: 'image/jpeg' }),
    }, 120000),

  scans: (userId: number) => request<ScanRecord[]>(`/scans?userId=${userId}`),
  stats: (userId: number) => request<Stats>(`/stats?userId=${userId}`),
  troubleshoot: () => request<TroubleshootItem[]>('/troubleshoot'),

  /** Quick connectivity check used by Settings. */
  ping: async (): Promise<number> => {
    const t = Date.now();
    await request<unknown>('/profiles', {}, 8000);
    return Date.now() - t;
  },
};

/** The backend sometimes returns list fields as a Python-style string "['a', 'b']" - normalise to an array. */
export function asList(v: string[] | string | null | undefined): string[] {
  if (!v) return [];
  if (Array.isArray(v)) return v;
  const t = v.trim();
  if (t.startsWith('[') && t.endsWith(']')) {
    return t.slice(1, -1).split(/',\s*'|",\s*"/).map((s) => s.replace(/^['"]|['"]$/g, '').trim()).filter(Boolean);
  }
  // History rows store lists joined with "; " (English) or "؛ " (Urdu). Some English items contain their own
  // "; ", so only split where the next item starts (capital letter or digit).
  return t.split(/;\s+(?=[A-Z0-9])|؛\s*/).map((x) => x.trim()).filter(Boolean);
}
