import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../../core/config/api.config';
import { Row } from './crud.model';

/**
 * HTTP calls of every CrudPage. The backend follows the same convention for
 * all resources (common/crud/CrudController.java), so one service is enough.
 */
@Injectable({ providedIn: 'root' })
export class CrudApiService {
  private readonly http = inject(HttpClient);

  list<T = Row>(endpoint: string, filters: Record<string, unknown> = {}): Observable<T[]> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filters)) {
      if (value !== null && value !== undefined && value !== '') {
        params = params.set(key, String(value));
      }
    }
    return this.http.get<T[]>(this.url(endpoint), { params });
  }

  get<T = Row>(endpoint: string): Observable<T> {
    return this.http.get<T>(this.url(endpoint));
  }

  create(endpoint: string, body: unknown): Observable<Row> {
    return this.http.post<Row>(this.url(endpoint), body);
  }

  update(endpoint: string, id: number, body: unknown): Observable<Row> {
    return this.http.put<Row>(`${this.url(endpoint)}/${id}`, body);
  }

  delete(endpoint: string, id: number): Observable<void> {
    return this.http.delete<void>(`${this.url(endpoint)}/${id}`);
  }

  /** A business action: POST /api/<endpoint>/<path>. */
  action(endpoint: string, path: string, method: 'POST' | 'PUT', body: unknown): Observable<Row> {
    const url = `${this.url(endpoint)}/${path}`;
    return method === 'PUT'
      ? this.http.put<Row>(url, body ?? {})
      : this.http.post<Row>(url, body ?? {});
  }

  private url(endpoint: string): string {
    return `${API_BASE_URL}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  }
}
