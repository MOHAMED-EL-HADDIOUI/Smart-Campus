import apiClient from './client';
import type { PaginatedResponse } from '../types';

export interface CrudApi<T, TCreate> {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) => Promise<PaginatedResponse<T>>;
  getById: (id: number) => Promise<T>;
  create: (data: TCreate) => Promise<T>;
  update: (id: number, data: Partial<TCreate>) => Promise<T>;
  delete: (id: number) => Promise<void>;
}

export function buildCrudApiFactory<T, TCreate>(
  basePath: string,
): CrudApi<T, TCreate> {
  return {
    getAll: (params) =>
      apiClient.get<PaginatedResponse<T>>(basePath, { params }).then((r) => r.data),

    getById: (id) =>
      apiClient.get<T>(`${basePath}/${id}`).then((r) => r.data),

    create: (data) =>
      apiClient.post<T>(basePath, data).then((r) => r.data),

    update: (id, data) =>
      apiClient.put<T>(`${basePath}/${id}`, data).then((r) => r.data),

    delete: (id) =>
      apiClient.delete(`${basePath}/${id}`).then(() => undefined),
  };
}
