import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';
import { Hostel } from '../../core/models/api.models';
import { ThemeSwitcherComponent } from '../../shared/components/theme-switcher/theme-switcher.component';

interface NavItem {
  label: string;
  route: string;
  icon: string;
  show: () => boolean;
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule, ThemeSwitcherComponent],
  template: `
    <div class="shell-layout">
      @if (mobileMenuOpen()) {
        <div class="mobile-backdrop" (click)="mobileMenuOpen.set(false)"></div>
      }

      <aside class="sidebar" [class.open]="mobileMenuOpen()">
        <div class="sidebar-top">
          <a routerLink="/app/dashboard" class="brand" (click)="mobileMenuOpen.set(false)">
            <span class="brand-mark">
              <span class="sq-outline"></span>
              <span class="sq-lime"></span>
            </span>
            <span class="brand-name">HOSTELHUB</span>
          </a>
          <button class="close-mobile" type="button" (click)="mobileMenuOpen.set(false)" aria-label="Close menu">✕</button>
        </div>

        <nav class="nav-list">
          @for (item of visibleNavItems(); track item.route) {
            <a
              [routerLink]="item.route"
              routerLinkActive="active"
              class="nav-item"
              (click)="mobileMenuOpen.set(false)"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              <span class="nav-label">{{ item.label }}</span>
            </a>
          }
        </nav>

        <div class="sidebar-bottom">
          <div class="sidebar-anim-art" aria-hidden="true">
            <svg viewBox="0 0 220 120" class="sb-svg" fill="none" xmlns="http://www.w3.org/2000/svg">
              <!-- Animated orbital rings -->
              <ellipse cx="110" cy="64" rx="92" ry="34" stroke="var(--accent-lavender)" stroke-opacity="0.28" stroke-width="1.2" stroke-dasharray="5 5" class="orbit-ring" />
              <ellipse cx="110" cy="64" rx="68" ry="24" stroke="var(--accent-lime)" stroke-opacity="0.25" stroke-width="1.2" class="orbit-ring-rev" />

              <!-- Floating sparkles -->
              <circle cx="34" cy="34" r="3" fill="var(--accent-lime)" class="twinkle t1" />
              <circle cx="186" cy="28" r="2.5" fill="var(--accent-lavender)" class="twinkle t2" />
              <circle cx="174" cy="92" r="3" fill="var(--accent-sky)" class="twinkle t3" />

              <!-- Stylized Hostel Building Silhouette -->
              <g class="building-float">
                <rect x="64" y="34" width="44" height="68" rx="6" fill="rgba(255,255,255,0.06)" stroke="var(--accent-lavender)" stroke-opacity="0.55" stroke-width="1.4" />
                <rect x="112" y="48" width="42" height="54" rx="6" fill="rgba(255,255,255,0.04)" stroke="var(--accent-lime)" stroke-opacity="0.55" stroke-width="1.4" />
                <!-- Animated glowing windows -->
                <rect x="74" y="44" width="8" height="8" rx="2" fill="var(--accent-lime)" class="win w1" />
                <rect x="90" y="44" width="8" height="8" rx="2" fill="var(--accent-lavender)" class="win w2" />
                <rect x="74" y="59" width="8" height="8" rx="2" fill="var(--accent-sky)" class="win w3" />
                <rect x="90" y="59" width="8" height="8" rx="2" fill="var(--accent-lime)" class="win w4" />
                <rect x="74" y="74" width="8" height="8" rx="2" fill="var(--accent-lavender)" class="win w1" />
                <rect x="90" y="74" width="8" height="8" rx="2" fill="var(--accent-lime)" class="win w2" />
                <rect x="81" y="89" width="10" height="13" rx="2" fill="var(--accent-lime)" fill-opacity="0.85" />

                <rect x="122" y="58" width="8" height="8" rx="2" fill="var(--accent-lime)" class="win w3" />
                <rect x="136" y="58" width="8" height="8" rx="2" fill="var(--accent-sky)" class="win w1" />
                <rect x="122" y="73" width="8" height="8" rx="2" fill="var(--accent-lavender)" class="win w4" />
                <rect x="136" y="73" width="8" height="8" rx="2" fill="var(--accent-lime)" class="win w2" />
                <path d="M24 102 H196" stroke="rgba(255,255,255,0.22)" stroke-width="1.4" stroke-linecap="round" />
              </g>
            </svg>
          </div>

          <button type="button" class="logout-btn" (click)="auth.logout()">
            <span class="nav-icon">↪</span>
            <span>Logout</span>
          </button>
        </div>
      </aside>

      <div class="main-area">
        <header class="topbar">
          <div class="topbar-left">
            <button class="menu-toggle" type="button" (click)="mobileMenuOpen.set(true)" aria-label="Open menu">☰</button>
            <div class="search-box">
              <span class="s-icon">🔍</span>
              <input
                type="text"
                placeholder="Search hostel records..."
                [ngModel]="searchTerm()"
                (ngModelChange)="searchTerm.set($event)"
              />
            </div>
          </div>

          <div class="topbar-right">
            <app-theme-switcher />
            @if (hostels().length > 0) {
              <div class="hostel-switcher">
                <label class="sr-only" for="hostelSelect">Active Hostel</label>
                <select
                  id="hostelSelect"
                  class="hostel-select"
                  [ngModel]="auth.selectedHostelId()"
                  (ngModelChange)="onHostelChange($event)"
                >
                  @for (h of hostels(); track h.id) {
                    <option [ngValue]="h.id">{{ h.name }} ({{ h.hostelType }})</option>
                  }
                </select>
              </div>
            }

            <div class="role-pill">{{ primaryRoleLabel() }}</div>

            <div class="user-chip">
              <div class="avatar">{{ initials() }}</div>
              <div class="user-meta">
                <strong>{{ auth.user()?.fullName }}</strong>
                <span>@{{ auth.user()?.username }}</span>
              </div>
            </div>
          </div>
        </header>

        <main class="content-canvas">
          <router-outlet></router-outlet>
        </main>
      </div>
    </div>
  `,
  styles: [`
    .shell-layout { display: flex; min-height: 100vh; background: var(--bg-canvas); }

    .sidebar {
      width: 244px;
      flex-shrink: 0;
      background: var(--bg-sidebar);
      color: #e2e8f0;
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      padding: 18px 0 16px 14px;
      position: sticky;
      top: 0;
      height: 100vh;
      overflow-y: auto;
      overflow-x: hidden;
      z-index: 40;
      transition: background-color 0.25s ease, left 0.22s ease;
    }

    .sidebar-top { display: flex; align-items: center; justify-content: space-between; padding: 0 16px 16px 10px; }
    .brand { display: inline-flex; align-items: center; gap: 10px; color: #ffffff; font-weight: 800; font-size: 14px; letter-spacing: 0.06em; }
    .brand-mark { position: relative; width: 26px; height: 26px; display: inline-block; }
    .sq-outline { position: absolute; top: 2px; left: 2px; width: 14px; height: 14px; border: 2px solid #ffffff; border-radius: 3px; transform: rotate(45deg); animation: brandPulse 5s ease-in-out infinite alternate; }
    .sq-lime { position: absolute; bottom: 2px; right: 2px; width: 12px; height: 12px; background: var(--accent-lime); border-radius: 3px; transform: rotate(45deg); transition: background-color 0.25s ease; }
    .close-mobile { display: none; background: transparent; border: none; color: #fff; font-size: 18px; cursor: pointer; }

    .nav-list { display: flex; flex-direction: column; gap: 4px; flex: 1; }
    .nav-item {
      display: flex;
      align-items: center;
      gap: 11px;
      padding: 9px 16px;
      border-radius: 999px 0 0 999px;
      font-size: var(--fs-base);
      font-weight: 500;
      color: #b4bcc8;
      transition: background-color 0.18s ease, color 0.18s ease, padding-left 0.18s ease;
      animation: navFadeIn 0.35s ease-out both;
    }
    .nav-item:hover { background: var(--bg-sidebar-hover); color: #ffffff; padding-left: 20px; }
    .nav-item:hover .nav-icon { transform: scale(1.12); }
    .nav-item.active {
      background: var(--bg-canvas);
      color: var(--text-primary);
      font-weight: 700;
      padding-left: 18px;
      box-shadow: -4px 4px 12px rgba(0, 0, 0, 0.12);
    }
    .nav-icon { font-size: 14px; width: 20px; text-align: center; transition: transform 0.18s ease; }

    .sidebar-bottom { position: relative; padding-top: 10px; padding-right: 14px; }
    .sidebar-anim-art { margin-bottom: 10px; pointer-events: none; overflow: hidden; border-radius: 12px; }
    .sb-svg { width: 100%; height: 98px; display: block; overflow: hidden; }
    .orbit-ring { stroke-dasharray: 6 6; animation: dashOrbit 8s linear infinite; }
    .orbit-ring-rev { stroke-dasharray: 4 6; animation: dashOrbit 10s linear infinite reverse; }
    .building-float { animation: sbFloat 5.2s ease-in-out infinite; }
    .twinkle { transform-box: fill-box; transform-origin: center; animation: twinkleDot 2.8s ease-in-out infinite alternate; }
    .t2 { animation-delay: 0.9s; }
    .t3 { animation-delay: 1.7s; }
    .win { animation: windowGlow 3.2s ease-in-out infinite alternate; }
    .w2 { animation-delay: 0.8s; }
    .w3 { animation-delay: 1.5s; }
    .w4 { animation-delay: 2.2s; }

    @keyframes navFadeIn {
      from { opacity: 0; transform: translateX(-8px); }
      to { opacity: 1; transform: translateX(0); }
    }

    @keyframes brandPulse {
      0% { transform: rotate(45deg) scale(1); }
      100% { transform: rotate(135deg) scale(1.06); }
    }
    @keyframes dashOrbit {
      from { stroke-dashoffset: 0; }
      to { stroke-dashoffset: -48; }
    }
    @keyframes sbFloat {
      0%, 100% { transform: translateY(0px); }
      50% { transform: translateY(-4px); }
    }
    @keyframes twinkleDot {
      0% { opacity: 0.25; transform: scale(0.8); }
      100% { opacity: 1; transform: scale(1.25); }
    }
    @keyframes windowGlow {
      0% { opacity: 0.35; }
      100% { opacity: 0.95; }
    }

    .logout-btn {
      width: 100%;
      height: 36px;
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 0 14px;
      background: transparent;
      border: 1px solid rgba(255, 255, 255, 0.14);
      border-radius: var(--radius-sm);
      color: #e2e8f0;
      font-weight: 600;
      font-size: var(--fs-sm);
      cursor: pointer;
      transition: background-color 0.15s ease;
    }
    .logout-btn:hover { background: rgba(255, 255, 255, 0.08); }

    .main-area { flex: 1; min-width: 0; display: flex; flex-direction: column; }

    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding: 12px 24px;
      background: var(--bg-canvas);
      position: sticky;
      top: 0;
      z-index: 20;
    }
    .topbar-left { display: flex; align-items: center; gap: 10px; flex: 1; }
    .menu-toggle { display: none; height: 36px; border: 1px solid var(--border-subtle); background: #fff; border-radius: var(--radius-sm); padding: 0 12px; font-size: 15px; cursor: pointer; }
    .search-box {
      display: flex;
      align-items: center;
      gap: 8px;
      height: 36px;
      background: #eceef3;
      border: 1.5px solid transparent;
      border-radius: var(--radius-sm);
      padding: 0 12px;
      max-width: 280px;
      width: 100%;
      transition: border-color 0.15s ease, box-shadow 0.15s ease, background-color 0.15s ease;
    }
    .search-box:focus-within {
      background: #ffffff;
      border-color: var(--border-focus);
      box-shadow: var(--focus-shadow);
    }
    .search-box input { border: none; background: transparent; outline: none; width: 100%; height: 100%; color: var(--text-primary); }
    .s-icon { font-size: 12px; opacity: 0.65; }

    .topbar-right { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
    .hostel-select {
      height: 36px;
      padding: 0 12px;
      border-radius: var(--radius-sm);
      border: 1.5px solid var(--border-subtle);
      background: #fff;
      font-weight: 600;
      font-size: var(--fs-sm);
      color: var(--text-primary);
      outline: none;
      transition: border-color 0.15s ease, box-shadow 0.15s ease;
    }
    .hostel-select:focus {
      border-color: var(--border-focus);
      box-shadow: var(--focus-shadow);
    }
    .role-pill {
      padding: 6px 12px;
      border-radius: var(--radius-pill);
      background: var(--accent-lime);
      color: var(--accent-lime-fg);
      font-size: var(--fs-xs);
      font-weight: 700;
    }
    .user-chip { display: flex; align-items: center; gap: 10px; background: #fff; padding: 5px 12px 5px 6px; border-radius: var(--radius-pill); border: 1px solid var(--border-subtle); }
    .avatar { width: 32px; height: 32px; border-radius: 50%; background: var(--bg-sidebar); color: var(--accent-lime); display: grid; place-items: center; font-weight: 700; font-size: var(--fs-xs); }
    .user-meta { display: flex; flex-direction: column; line-height: 1.2; }
    .user-meta strong { font-size: var(--fs-xs); }
    .user-meta span { font-size: 11px; color: var(--text-muted); }

    .content-canvas { padding: 4px 28px 34px; flex: 1; }

    .mobile-backdrop { display: none; }
    .sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0,0,0,0); }

    @media (max-width: 960px) {
      .sidebar {
        position: fixed;
        left: -270px;
        transition: left 0.22s ease;
      }
      .sidebar.open { left: 0; }
      .close-mobile { display: inline-block; }
      .menu-toggle { display: inline-flex; }
      .mobile-backdrop {
        display: block;
        position: fixed;
        inset: 0;
        background: rgba(15, 23, 42, 0.45);
        z-index: 35;
      }
      .topbar { padding: 14px 18px; }
      .content-canvas { padding: 4px 18px 26px; }
      .user-meta { display: none; }
    }
    @media (max-width: 540px) {
      .search-box { display: none; }
    }
  `]
})
export class ShellComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);

  readonly mobileMenuOpen = signal(false);
  readonly hostels = signal<Hostel[]>([]);
  readonly searchTerm = signal('');

  private readonly navCatalog: NavItem[] = [
    { label: 'Dashboard', route: '/app/dashboard', icon: '⊞', show: () => true },
    { label: 'Hostels', route: '/app/hostels', icon: '🏢', show: () => this.auth.isSuperAdmin() || this.auth.hasPermission('HOSTEL:VIEW') },
    { label: 'Rooms & Beds', route: '/app/rooms', icon: '🛏', show: () => !this.auth.isStudentOnly() && this.auth.hasAnyPermission(['BUILDING:VIEW', 'ROOM:VIEW']) },
    { label: 'Students', route: '/app/students', icon: '👥', show: () => !this.auth.isStudentOnly() && this.auth.hasPermission('STUDENT:VIEW') },
    { label: 'Admissions', route: '/app/admissions', icon: '📝', show: () => !this.auth.isStudentOnly() && this.auth.hasPermission('ADMISSION:VIEW') },
    { label: 'Allocations', route: '/app/allocations', icon: '🔑', show: () => !this.auth.isStudentOnly() && this.auth.hasPermission('ALLOCATION:VIEW') },
    { label: 'Fees & Dues', route: '/app/fees', icon: '🧾', show: () => !this.auth.isStudentOnly() && this.auth.hasPermission('FEE:VIEW') },
    { label: 'Payments', route: '/app/payments', icon: '💳', show: () => !this.auth.isStudentOnly() && this.auth.hasPermission('PAYMENT:VIEW') },
    { label: 'Users & Roles', route: '/app/users', icon: '🛡', show: () => this.auth.isSuperAdmin() || this.auth.hasPermission('USER:VIEW') }
  ];

  readonly visibleNavItems = computed(() => this.navCatalog.filter((n) => n.show()));

  readonly primaryRoleLabel = computed(() => {
    const roles = this.auth.currentRoles();
    return roles.length > 0 ? roles[0].replace('_', ' ') : 'USER';
  });

  readonly initials = computed(() => {
    const name = this.auth.user()?.fullName || 'HH';
    return name
      .split(/\s+/)
      .slice(0, 2)
      .map((s) => s[0]?.toUpperCase() || '')
      .join('');
  });

  ngOnInit(): void {
    this.loadHostels();
  }

  loadHostels(): void {
    this.api.listHostels(0, 50).subscribe({
      next: (res) => {
        const items = res.data?.content || [];
        this.hostels.set(items);
        if (items.length > 0 && !this.auth.selectedHostelId()) {
          this.auth.setSelectedHostelId(items[0].id);
        }
      },
      error: () => void 0
    });
  }

  onHostelChange(hostelId: number): void {
    if (hostelId) {
      this.auth.setSelectedHostelId(Number(hostelId));
    }
  }
}
