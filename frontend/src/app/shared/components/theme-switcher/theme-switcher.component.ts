import { Component, inject, signal } from '@angular/core';
import { ThemeId, ThemeService } from '../../../core/services/theme.service';

@Component({
  selector: 'app-theme-switcher',
  standalone: true,
  template: `
    <div class="theme-wrap">
      <button
        type="button"
        class="theme-trigger"
        (click)="open.set(!open())"
        title="Change color theme"
      >
        <span class="swatch-pair">
          <i class="sw" [style.background]="activeOption().swatchPrimary"></i>
          <i class="sw" [style.background]="activeOption().swatchSecondary"></i>
        </span>
        <span class="theme-label">{{ activeOption().name }}</span>
        <span class="caret">▾</span>
      </button>

      @if (open()) {
        <div class="theme-backdrop" (click)="open.set(false)"></div>
        <div class="theme-menu">
          <div class="menu-title">Color Theme</div>
          @for (t of themeService.themes; track t.id) {
            <button
              type="button"
              class="theme-option"
              [class.selected]="themeService.currentTheme() === t.id"
              (click)="select(t.id)"
            >
              <span class="swatch-trio">
                <i [style.background]="t.swatchSidebar"></i>
                <i [style.background]="t.swatchPrimary"></i>
                <i [style.background]="t.swatchSecondary"></i>
              </span>
              <span>{{ t.name }}</span>
              @if (themeService.currentTheme() === t.id) {
                <span class="check">✓</span>
              }
            </button>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .theme-wrap { position: relative; display: inline-block; }
    .theme-trigger {
      height: 36px;
      padding: 0 11px;
      border-radius: var(--radius-sm);
      border: 1.5px solid var(--border-subtle);
      background: var(--bg-surface);
      color: var(--text-primary);
      display: inline-flex;
      align-items: center;
      gap: 8px;
      font-size: var(--fs-xs);
      font-weight: 600;
      cursor: pointer;
      transition: border-color 0.15s ease, box-shadow 0.15s ease;
    }
    .theme-trigger:hover { border-color: var(--border-focus); }
    .swatch-pair { display: inline-flex; align-items: center; }
    .sw { width: 11px; height: 11px; border-radius: 50%; border: 1px solid rgba(0,0,0,0.18); display: inline-block; }
    .sw + .sw { margin-left: -4px; }
    .caret { font-size: 10px; opacity: 0.65; }

    .theme-backdrop { position: fixed; inset: 0; z-index: 60; }
    .theme-menu {
      position: absolute;
      right: 0;
      top: 42px;
      z-index: 65;
      width: 210px;
      background: var(--bg-surface);
      border: 1px solid var(--border-subtle);
      border-radius: var(--radius-md);
      box-shadow: var(--shadow-elevated);
      padding: 6px;
      animation: fadePop 0.14s ease-out;
    }
    .menu-title { font-size: 11px; font-weight: 700; color: var(--text-muted); padding: 6px 8px; text-transform: uppercase; letter-spacing: 0.04em; }
    .theme-option {
      width: 100%;
      height: 36px;
      padding: 0 10px;
      border: none;
      border-radius: 8px;
      background: transparent;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: 9px;
      font-size: var(--fs-sm);
      font-weight: 500;
      cursor: pointer;
      text-align: left;
    }
    .theme-option:hover { background: var(--bg-muted); }
    .theme-option.selected { background: var(--bg-canvas); font-weight: 700; }
    .swatch-trio { display: inline-flex; gap: 3px; }
    .swatch-trio i { width: 10px; height: 10px; border-radius: 50%; border: 1px solid rgba(0,0,0,0.15); display: inline-block; }
    .check { margin-left: auto; color: var(--border-focus); font-weight: 800; }
    @media (max-width: 640px) {
      .theme-label { display: none; }
    }
    @keyframes fadePop {
      from { opacity: 0; transform: translateY(-4px); }
      to { opacity: 1; transform: translateY(0); }
    }
  `]
})
export class ThemeSwitcherComponent {
  readonly themeService = inject(ThemeService);
  readonly open = signal(false);

  activeOption() {
    return this.themeService.themes.find((t) => t.id === this.themeService.currentTheme()) || this.themeService.themes[0];
  }

  select(id: ThemeId): void {
    this.themeService.setTheme(id);
    this.open.set(false);
  }
}
