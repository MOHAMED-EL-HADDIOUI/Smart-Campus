import NetInfo from '@react-native-community/netinfo';
import apiClient from '../api/apiClient';
import OfflineDatabase, { OfflineRecord, SyncConflict } from '../storage/offlineDatabase';

export type SyncStatus = 'idle' | 'syncing' | 'synced' | 'error' | 'conflict';

export interface SyncResult {
  synced: number;
  conflicts: number;
  errors: number;
  duration: number;
}

export interface SyncListener {
  onStatusChange: (status: SyncStatus) => void;
  onProgress: (current: number, total: number) => void;
  onConflict: (conflicts: SyncConflict[]) => void;
}

/**
 * Background sync service with conflict detection and resolution.
 * Handles offline/online transitions and data synchronization.
 */
class SyncService {
  private db: OfflineDatabase;
  private listeners: SyncListener[] = [];
  private currentStatus: SyncStatus = 'idle';
  private syncInterval: ReturnType<typeof setInterval> | null = null;
  private isOnline: boolean = true;

  constructor() {
    this.db = OfflineDatabase.getInstance();
    this.setupNetworkListener();
    this.startPeriodicSync();
  }

  // Network monitoring

  private setupNetworkListener(): void {
    NetInfo.addEventListener(state => {
      const wasOffline = !this.isOnline;
      this.isOnline = state.isConnected ?? false;

      if (wasOffline && this.isOnline) {
        log.info('Device came online, starting sync');
        this.syncAll();
      }
    });
  }

  // Periodic sync

  private startPeriodicSync(): void {
    // Sync every 5 minutes when online
    this.syncInterval = setInterval(() => {
      if (this.isOnline) {
        this.syncAll();
      }
    }, 5 * 60 * 1000);
  }

  stopPeriodicSync(): void {
    if (this.syncInterval) {
      clearInterval(this.syncInterval);
      this.syncInterval = null;
    }
  }

  // Listener management

  addListener(listener: SyncListener): void {
    this.listeners.push(listener);
  }

  removeListener(listener: SyncListener): void {
    this.listeners = this.listeners.filter(l => l !== listener);
  }

  private notifyStatusChange(status: SyncStatus): void {
    this.currentStatus = status;
    this.listeners.forEach(l => l.onStatusChange(status));
  }

  private notifyProgress(current: number, total: number): void {
    this.listeners.forEach(l => l.onProgress(current, total));
  }

  private notifyConflict(conflicts: SyncConflict[]): void {
    this.listeners.forEach(l => l.onConflict(conflicts));
  }

  // Core sync operations

  async syncAll(): Promise<SyncResult> {
    if (!this.isOnline) {
      return { synced: 0, conflicts: 0, errors: 0, duration: 0 };
    }

    const startTime = Date.now();
    this.notifyStatusChange('syncing');

    try {
      const queue = await this.db.getSyncQueue();
      let synced = 0;
      let conflicts = 0;
      let errors = 0;

      // Get remote data for conflict detection
      const remoteData = await this.fetchRemoteData();
      const detectedConflicts = await this.db.detectConflicts(remoteData);

      if (detectedConflicts.length > 0) {
        this.notifyConflict(detectedConflicts);
        conflicts = detectedConflicts.length;
      }

      // Process sync queue
      const total = queue.length;
      for (let i = 0; i < queue.length; i++) {
        const item = queue[i];
        this.notifyProgress(i + 1, total);

        try {
          await this.syncRecord(item.table, item.id);
          await this.db.markSynced(item.table, item.id);
          synced++;
        } catch (error) {
          console.error('Failed to sync item', { table: item.table, id: item.id, error });
          errors++;
        }
      }

      const duration = Date.now() - startTime;
      this.notifyStatusChange(synced > 0 ? 'synced' : 'idle');

      const result: SyncResult = { synced, conflicts, errors, duration };
      log.info(`Sync completed: ${synced} synced, ${conflicts} conflicts, ${errors} errors in ${duration}ms`);
      return result;

    } catch (error) {
      console.error('Sync failed:', error);
      this.notifyStatusChange('error');
      return { synced: 0, conflicts: 0, errors: 1, duration: Date.now() - startTime };
    }
  }

  private async syncRecord(table: string, id: string): Promise<void> {
    const record = await this.db.get(table, id);
    if (!record) return;

    // Upload to server
    await apiClient.post(`/v1/sync/${table}`, {
      id,
      data: record,
      timestamp: Date.now(),
    });
  }

  private async fetchRemoteData(): Promise<Map<string, any[]>> {
    const remoteData = new Map<string, any[]>();

    try {
      // Fetch recent data from server
      const tables = ['courses', 'grades', 'announcements', 'schedule'];
      for (const table of tables) {
        const data = await apiClient.get(`/v1/sync/${table}/recent`);
        if (data && Array.isArray(data)) {
          remoteData.set(table, data);
        }
      }
    } catch (error) {
      console.error('Failed to fetch remote data:', error);
    }

    return remoteData;
  }

  // Manual sync triggers

  async syncTable(table: string): Promise<SyncResult> {
    const startTime = Date.now();
    this.notifyStatusChange('syncing');

    try {
      const queue = await this.db.getSyncQueue();
      const tableQueue = queue.filter(item => item.table === table);
      let synced = 0;
      let errors = 0;

      for (const item of tableQueue) {
        try {
          await this.syncRecord(item.table, item.id);
          await this.db.markSynced(item.table, item.id);
          synced++;
        } catch (error) {
          console.error('Failed to sync item', { table: item.table, id: item.id, error });
          errors++;
        }
      }

      const duration = Date.now() - startTime;
      this.notifyStatusChange('synced');
      return { synced, conflicts: 0, errors, duration };

    } catch (error) {
      console.error('Table sync failed:', error);
      this.notifyStatusChange('error');
      return { synced: 0, conflicts: 0, errors: 1, duration: Date.now() - startTime };
    }
  }

  async forceFullSync(): Promise<SyncResult> {
    await this.db.clearSyncQueue();
    return this.syncAll();
  }

  // Status

  getStatus(): SyncStatus {
    return this.currentStatus;
  }

  isDeviceOnline(): boolean {
    return this.isOnline;
  }

  async getPendingCount(): Promise<number> {
    const queue = await this.db.getSyncQueue();
    return queue.length;
  }

  async getSyncStats(): Promise<{
    pending: number;
    synced: number;
    total: number;
  }> {
    const stats = await this.db.getStats();
    return {
      pending: stats.pendingSync,
      synced: stats.synced,
      total: stats.totalRecords,
    };
  }
}

// Singleton instance
export const syncService = new SyncService();
export default syncService;
