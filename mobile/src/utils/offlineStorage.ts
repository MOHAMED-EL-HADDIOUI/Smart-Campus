import AsyncStorage from '@react-native-async-storage/async-storage';

const CACHE_PREFIX = '@smartcampus:';
const DEFAULT_TTL = 5 * 60 * 1000; // 5 minutes

interface CacheEntry<T> {
  data: T;
  timestamp: number;
  ttl: number;
}

export const offlineStorage = {
  async set<T>(key: string, data: T, ttl: number = DEFAULT_TTL): Promise<void> {
    const entry: CacheEntry<T> = {
      data,
      timestamp: Date.now(),
      ttl,
    };
    await AsyncStorage.setItem(`${CACHE_PREFIX}${key}`, JSON.stringify(entry));
  },

  async get<T>(key: string): Promise<T | null> {
    try {
      const value = await AsyncStorage.getItem(`${CACHE_PREFIX}${key}`);
      if (!value) return null;

      const entry: CacheEntry<T> = JSON.parse(value);
      if (Date.now() - entry.timestamp > entry.ttl) {
        await AsyncStorage.removeItem(`${CACHE_PREFIX}${key}`);
        return null;
      }

      return entry.data;
    } catch {
      return null;
    }
  },

  async remove(key: string): Promise<void> {
    await AsyncStorage.removeItem(`${CACHE_PREFIX}${key}`);
  },

  async clear(): Promise<void> {
    const keys = await AsyncStorage.getAllKeys();
    const smartCampusKeys = keys.filter((k) => k.startsWith(CACHE_PREFIX));
    await AsyncStorage.multiRemove(smartCampusKeys);
  },

  async getQueue(): Promise<OfflineAction[]> {
    const queue = await AsyncStorage.getItem(`${CACHE_PREFIX}queue`);
    return queue ? JSON.parse(queue) : [];
  },

  async addToQueue(action: OfflineAction): Promise<void> {
    const queue = await this.getQueue();
    queue.push({ ...action, id: Date.now().toString(), timestamp: Date.now() });
    await AsyncStorage.setItem(`${CACHE_PREFIX}queue`, JSON.stringify(queue));
  },

  async removeFromQueue(actionId: string): Promise<void> {
    const queue = await this.getQueue();
    const filtered = queue.filter((a) => a.id !== actionId);
    await AsyncStorage.setItem(`${CACHE_PREFIX}queue`, JSON.stringify(filtered));
  },

  async clearQueue(): Promise<void> {
    await AsyncStorage.removeItem(`${CACHE_PREFIX}queue`);
  },
};

export interface OfflineAction {
  id?: string;
  type: string;
  endpoint: string;
  method: 'GET' | 'POST' | 'PUT' | 'DELETE';
  data?: any;
  timestamp?: number;
  retryCount?: number;
}
