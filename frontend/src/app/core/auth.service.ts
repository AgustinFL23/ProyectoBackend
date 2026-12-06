import { Injectable, computed, signal, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Employee, LoginResponse } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient); private router = inject(Router);
  private readonly tokenKey = 'papeleria.jwt'; private readonly userKey = 'papeleria.user';
  private userState = signal<Employee | null>(this.readUser());
  readonly user = this.userState.asReadonly(); readonly isLoggedIn = computed(() => !!this.userState());
  readonly isManager = computed(() => this.userState()?.rol === 'GERENTE');
  token() { return localStorage.getItem(this.tokenKey); }
  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${environment.apiUrl}/auth/login`, { email, password }).pipe(tap((r) => {
      localStorage.setItem(this.tokenKey, r.token); localStorage.setItem(this.userKey, JSON.stringify(r.empleado)); this.userState.set(r.empleado);
    }));
  }
  validateSession() {
    if (!this.token()) return;
    this.http.get<Employee>(`${environment.apiUrl}/auth/me`).subscribe({ next: (user) => this.setUser(user), error: () => this.logout(false) });
  }
  recover(email: string) { return this.http.post<{ mensaje: string }>(`${environment.apiUrl}/auth/recuperar-password`, { email }); }
  logout(navigate = true) { localStorage.removeItem(this.tokenKey); localStorage.removeItem(this.userKey); this.userState.set(null); if (navigate) void this.router.navigateByUrl('/login'); }
  private setUser(user: Employee) { localStorage.setItem(this.userKey, JSON.stringify(user)); this.userState.set(user); }
  private readUser(): Employee | null { try { return JSON.parse(localStorage.getItem(this.userKey) || 'null') as Employee | null; } catch { return null; } }
}
