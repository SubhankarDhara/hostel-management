import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, AuthResponse, PublicHostelInfo, UserInfo } from '../models/api.models';

const ACCESS_TOKEN_KEY = 'hh_access_token';
const REFRESH_TOKEN_KEY = 'hh_refresh_token';
const USER_KEY = 'hh_user';
const HOSTEL_KEY = 'hh_selected_hostel_id';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly memoryFallback = new Map<string, string>();
  private readonly _user = signal<UserInfo | null>(this.readStoredUser());
  private readonly _accessToken = signal<string | null>(this.getItem(ACCESS_TOKEN_KEY));
  private readonly _selectedHostelId = signal<number | null>(this.readStoredHostelId());

  readonly user = this._user.asReadonly();
  readonly accessToken = this._accessToken.asReadonly();
  readonly selectedHostelId = this._selectedHostelId.asReadonly();
  readonly isAuthenticated = computed(() => !!this._accessToken() && !!this._user());
  readonly isSuperAdmin = computed(() => !!this._user()?.superAdmin);

  readonly accessibleHostelIds = computed<number[]>(() => {
    const u = this._user();
    if (!u) return [];
    return Object.keys(u.hostelRoles || {}).map(Number);
  });

  readonly currentRoles = computed<string[]>(() => {
    const u = this._user();
    if (!u) return [];
    if (u.superAdmin) return ['SUPER_ADMIN'];
    const hid = this._selectedHostelId();
    if (hid && u.hostelRoles?.[String(hid)]) {
      return u.hostelRoles[String(hid)];
    }
    return Object.values(u.hostelRoles || {}).flat();
  });

  readonly isStudentOnly = computed(() => {
    const u = this._user();
    if (!u || u.superAdmin) return false;
    const roles = this.currentRoles();
    return roles.length > 0 && roles.every((r) => r === 'STUDENT');
  });

  login(username: string, password: string): Observable<ApiResponse<AuthResponse>> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${environment.apiBaseUrl}/auth/login`, { username, password })
      .pipe(tap((res) => this.persistSession(res.data)));
  }

  signup(payload: {
    fullName: string;
    username: string;
    email: string;
    password: string;
    phone?: string;
    hostelId?: number | null;
    gender?: 'MALE' | 'FEMALE' | 'OTHER' | null;
  }): Observable<ApiResponse<AuthResponse>> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${environment.apiBaseUrl}/auth/signup`, payload)
      .pipe(tap((res) => this.persistSession(res.data)));
  }

  getPublicHostels(): Observable<ApiResponse<PublicHostelInfo[]>> {
    return this.http.get<ApiResponse<PublicHostelInfo[]>>(`${environment.apiBaseUrl}/auth/public-hostels`);
  }

  refresh(): Observable<ApiResponse<AuthResponse>> {
    const refreshToken = this.getItem(REFRESH_TOKEN_KEY);
    return this.http
      .post<ApiResponse<AuthResponse>>(`${environment.apiBaseUrl}/auth/refresh`, { refreshToken })
      .pipe(tap((res) => this.persistSession(res.data)));
  }

  fetchMe(): Observable<ApiResponse<UserInfo>> {
    return this.http.get<ApiResponse<UserInfo>>(`${environment.apiBaseUrl}/auth/me`).pipe(
      tap((res) => {
        this._user.set(res.data);
        this.setItem(USER_KEY, JSON.stringify(res.data));
        this.ensureSelectedHostel(res.data);
      })
    );
  }

  logout(): void {
    const refreshToken = this.getItem(REFRESH_TOKEN_KEY);
    if (refreshToken) {
      this.http.post(`${environment.apiBaseUrl}/auth/logout`, { refreshToken }).subscribe({
        error: () => void 0
      });
    }
    this.removeItem(ACCESS_TOKEN_KEY);
    this.removeItem(REFRESH_TOKEN_KEY);
    this.removeItem(USER_KEY);
    this.removeItem(HOSTEL_KEY);
    this._accessToken.set(null);
    this._user.set(null);
    this._selectedHostelId.set(null);
    this.router.navigate(['/login']);
  }

  setSelectedHostelId(hostelId: number): void {
    this._selectedHostelId.set(hostelId);
    this.setItem(HOSTEL_KEY, String(hostelId));
  }

  hasPermission(permissionCode: string): boolean {
    const u = this._user();
    if (!u) return false;
    if (u.superAdmin) return true;
    const hid = this._selectedHostelId();
    if (hid != null && u.hostelPermissions?.[String(hid)]) {
      return u.hostelPermissions[String(hid)].includes(permissionCode);
    }
    return Object.values(u.hostelPermissions || {}).some((list) => list.includes(permissionCode));
  }

  hasAnyPermission(codes: string[]): boolean {
    return codes.some((c) => this.hasPermission(c));
  }

  private persistSession(auth: AuthResponse): void {
    this.setItem(ACCESS_TOKEN_KEY, auth.accessToken);
    this.setItem(REFRESH_TOKEN_KEY, auth.refreshToken);
    this.setItem(USER_KEY, JSON.stringify(auth.user));
    this._accessToken.set(auth.accessToken);
    this._user.set(auth.user);
    this.ensureSelectedHostel(auth.user);
  }

  private ensureSelectedHostel(user: UserInfo): void {
    const current = this._selectedHostelId();
    const ids = Object.keys(user.hostelRoles || {}).map(Number);
    if (current != null && (user.superAdmin || ids.includes(current))) {
      return;
    }
    if (ids.length > 0) {
      this.setSelectedHostelId(ids[0]);
    }
  }

  private readStoredUser(): UserInfo | null {
    try {
      const raw = this.getItem(USER_KEY);
      return raw ? (JSON.parse(raw) as UserInfo) : null;
    } catch {
      return null;
    }
  }

  private readStoredHostelId(): number | null {
    const raw = this.getItem(HOSTEL_KEY);
    const num = raw ? Number(raw) : NaN;
    return Number.isFinite(num) ? num : null;
  }

  private getItem(key: string): string | null {
    try {
      if (typeof globalThis.localStorage !== 'undefined') {
        return globalThis.localStorage.getItem(key);
      }
    } catch {
      // fallback below
    }
    return this.memoryFallback.get(key) ?? null;
  }

  private setItem(key: string, value: string): void {
    try {
      if (typeof globalThis.localStorage !== 'undefined') {
        globalThis.localStorage.setItem(key, value);
        return;
      }
    } catch {
      // fallback below
    }
    this.memoryFallback.set(key, value);
  }

  private removeItem(key: string): void {
    try {
      if (typeof globalThis.localStorage !== 'undefined') {
        globalThis.localStorage.removeItem(key);
        return;
      }
    } catch {
      // fallback below
    }
    this.memoryFallback.delete(key);
  }
}
