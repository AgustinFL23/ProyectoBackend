import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private base = environment.apiUrl.replace(/\/$/, '');
  get<T>(path: string, query?: Record<string, string | number | undefined>): Observable<T> {
    let params = new HttpParams();
    Object.entries(query || {}).forEach(([key, value]) => { if (value !== undefined && value !== '') params = params.set(key, value); });
    return this.http.get<T>(`${this.base}${path}`, { params });
  }
  post<T>(path: string, body: unknown): Observable<T> { return this.http.post<T>(`${this.base}${path}`, body); }
  put<T>(path: string, body: unknown): Observable<T> { return this.http.put<T>(`${this.base}${path}`, body); }
  delete<T>(path: string) { return this.http.delete<T>(`${this.base}${path}`); }
  upload<T>(path: string, body: FormData) { return this.http.post<T>(`${this.base}${path}`, body); }
  download(path: string, filename: string): Observable<void> {
    return new Observable((subscriber) => this.http.get(`${this.base}${path}`, { responseType: 'blob' }).subscribe({
      next: (blob) => { const url = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = filename; a.click(); URL.revokeObjectURL(url); subscriber.next(); subscriber.complete(); },
      error: (err) => subscriber.error(err),
    }));
  }
}
