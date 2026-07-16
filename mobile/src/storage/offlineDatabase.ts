import AsyncStorage from '@react-native-async-storage/async-storage';

const DB_PREFIX = '@smartcampus_db:';

export interface OfflineRecord {
  id: string;
  table: string;
  data: any;
  action: 'create' | 'update' | 'delete';
  timestamp: number;
  synced: boolean;
  version: number;
}

export interface SyncConflict {
  recordId: string;
  table: string;
  localVersion: OfflineRecord;
  remoteVersion: any;
  conflictType: 'update' | 'delete';
}

/**
 * Offline database manager for mobile sync.
 * Stores records locally and manages sync state.
 */
export class OfflineDatabase {
  private static instance: OfflineDatabase;

  private constructor() {}

  static getInstance(): OfflineDatabase {
    if (!OfflineDatabase.instance) {
      OfflineDatabase.instance = new OfflineDatabase();
    }
    return OfflineDatabase.instance;
  }

  // CRUD Operations

  async save(table: string, id: string, data: any, action: 'create' | 'update' | 'delete'): Promise<void> {
    const key = `${DB_PREFIX}${table}:${id}`;
    const record: OfflineRecord = {
      id,
      table,
      data,
      action,
      timestamp: Date.now(),
      synced: false,
      version: await this.getNextVersion(table, id),
    };

    await AsyncStorage.setItem(key, JSON.stringify(record));
    await this.addToSyncQueue(table, id);
  }

  async get(table: string, id: string): Promise<any | null> {
    const key = `${DB_PREFIX}${table}:${id}`;
    const recordStr = await AsyncStorage.getItem(key);
    if (!recordStr) return null;

    const record: OfflineRecord = JSON.parse(recordStr);
    return record.action === 'delete' ? null : record.data;
  }

  async getAll(table: string): Promise<any[]> {
    const keys = await AsyncStorage.getAllKeys();
    const tablePrefix = `${DB_PREFIX}${table}:`;
    const tableKeys = keys.filter(k => k.startsWith(tablePrefix));

    const records: any[] = [];
    for (const key of tableKeys) {
      const recordStr = await AsyncStorage.getItem(key);
      if (recordStr) {
        const record: OfflineRecord = JSON.parse(recordStr);
        if (record.action !== 'delete') {
          records.push(record.data);
        }
      }
    }

    return records;
  }

  async delete(table: string, id: string): Promise<void> {
    await this.save(table, id, null, 'delete');
  }

  // Sync Queue Management

  private async addToSyncQueue(table: string, id: string): Promise<void> {
    const queueKey = `${DB_PREFIX}sync_queue`;
    const queueStr = await AsyncStorage.getItem(queueKey);
    const queue: { table: string; id: string; timestamp: number }[] = queueStr ? JSON.parse(queueStr) : [];

    // Remove existing entry for same record
    const filtered = queue.filter(item => !(item.table === table && item.id === id));
    filtered.push({ table, id, timestamp: Date.now() });

    await AsyncStorage.setItem(queueKey, JSON.stringify(filtered));
  }

  async getSyncQueue(): Promise<{ table: string; id: string; timestamp: number }[]> {
    const queueKey = `${DB_PREFIX}sync_queue`;
    const queueStr = await AsyncStorage.getItem(queueKey);
    return queueStr ? JSON.parse(queueStr) : [];
  }

  async markSynced(table: string, id: string): Promise<void> {
    const key = `${DB_PREFIX}${table}:${id}`;
    const recordStr = await AsyncStorage.getItem(key);
    if (recordStr) {
      const record: OfflineRecord = JSON.parse(recordStr);
      record.synced = true;
      await AsyncStorage.setItem(key, JSON.stringify(record));
    }

    // Remove from sync queue
    const queueKey = `${DB_PREFIX}sync_queue`;
    const queueStr = await AsyncStorage.getItem(queueKey);
    if (queueStr) {
      const queue: { table: string; id: string; timestamp: number }[] = JSON.parse(queueStr);
      const filtered = queue.filter(item => !(item.table === table && item.id === id));
      await AsyncStorage.setItem(queueKey, JSON.stringify(filtered));
    }
  }

  async clearSyncQueue(): Promise<void> {
    await AsyncStorage.removeItem(`${DB_PREFIX}sync_queue`);
  }

  // Conflict Detection

  async detectConflicts(remoteData: Map<string, any[]>): Promise<SyncConflict[]> {
    const conflicts: SyncConflict[] = [];

    for (const [table, remoteRecords] of remoteData) {
      for (const remoteRecord of remoteRecords) {
        const localRecord = await this.getRecord(table, remoteRecord.id);
        if (localRecord && !localRecord.synced) {
          // Conflict: both local and remote have changes
          if (localRecord.timestamp > (remoteRecord.updatedAt || 0)) {
            conflicts.push({
              recordId: remoteRecord.id,
              table,
              localVersion: localRecord,
              remoteVersion: remoteRecord,
              conflictType: 'update',
            });
          }
        }
      }
    }

    return conflicts;
  }

  // Conflict Resolution Strategies

  async resolveConflictLocalFirst(conflict: SyncConflict): Promise<void> {
    // Keep local version
    await this.save(conflict.table, conflict.recordId, conflict.localVersion.data, 'update');
    await this.markSynced(conflict.table, conflict.recordId);
  }

  async resolveConflictRemoteFirst(conflict: SyncConflict): Promise<void> {
    // Accept remote version
    await this.save(conflict.table, conflict.recordId, conflict.remoteVersion, 'update');
    await this.markSynced(conflict.table, conflict.recordId);
  }

  async resolveConflictMerge(conflict: SyncConflict, mergedData: any): Promise<void> {
    // Use merged data
    await this.save(conflict.table, conflict.recordId, mergedData, 'update');
    await this.markSynced(conflict.table, conflict.recordId);
  }

  // Version Management

  private async getNextVersion(table: string, id: string): Promise<number> {
    const record = await this.getRecord(table, id);
    return record ? record.version + 1 : 1;
  }

  private async getRecord(table: string, id: string): Promise<OfflineRecord | null> {
    const key = `${DB_PREFIX}${table}:${id}`;
    const recordStr = await AsyncStorage.getItem(key);
    return recordStr ? JSON.parse(recordStr) : null;
  }

  // Statistics

  async getStats(): Promise<{ totalRecords: number; pendingSync: number; synced: number }> {
    const keys = await AsyncStorage.getAllKeys();
    const dbKeys = keys.filter(k => k.startsWith(DB_PREFIX) && !k.endsWith('sync_queue'));

    let totalRecords = 0;
    let pendingSync = 0;
    let synced = 0;

    for (const key of dbKeys) {
      const recordStr = await AsyncStorage.getItem(key);
      if (recordStr) {
        const record: OfflineRecord = JSON.parse(recordStr);
        totalRecords++;
        if (record.synced) {
          synced++;
        } else {
          pendingSync++;
        }
      }
    }

    return { totalRecords, pendingSync, synced };
  }

  async clearAll(): Promise<void> {
    const keys = await AsyncStorage.getAllKeys();
    const dbKeys = keys.filter(k => k.startsWith(DB_PREFIX));
    await AsyncStorage.multiRemove(dbKeys);
  }
}

export default OfflineDatabase;
