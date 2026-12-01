import { Injectable, signal } from '@angular/core';

export type ThemeId = 'lime' | 'ocean' | 'indigo' | 'coral' | 'emerald';

export interface ThemeOption {
  id: ThemeId;
  name: string;
  swatchPrimary: string;
  swatchSecondary: string;
  swatchSidebar: string;
}

const THEME_KEY = 'hh_theme';

export const THEME_OPTIONS: ThemeOption[] = [
  { id: 'lime', name: 'Lime & Charcoal', swatchPrimary: '#ddf778', swatchSecondary: '#cbb5fa', swatchSidebar: '#1b1c1e' },
  { id: 'ocean', name: 'Ocean Teal', swatchPrimary: '#5eead4', swatchSecondary: '#7dd3fc', swatchSidebar: '#0f292e' },
  { id: 'indigo', name: 'Royal Indigo', swatchPrimary: '#a5b4fc', swatchSecondary: '#f0abfc', swatchSidebar: '#1a1b3a' },
  { id: 'coral', name: 'Sunset Coral', swatchPrimary: '#fda4af', swatchSecondary: '#fdba74', swatchSidebar: '#26191b' },
  { id: 'emerald', name: 'Emerald Mint', swatchPrimary: '#86efac', swatchSecondary: '#93c5fd', swatchSidebar: '#12261e' }
];

@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly themes = THEME_OPTIONS;
  readonly currentTheme = signal<ThemeId>(this.readStoredTheme());

  constructor() {
    this.applyTheme(this.currentTheme());
  }

  setTheme(id: ThemeId): void {
    this.currentTheme.set(id);
    this.saveTheme(id);
    this.applyTheme(id);
  }

  private applyTheme(id: ThemeId): void {
    if (typeof document !== 'undefined' && document.documentElement) {
      document.documentElement.setAttribute('data-theme', id);
    }
  }

  private readStoredTheme(): ThemeId {
    try {
      if (typeof globalThis.localStorage !== 'undefined') {
        const saved = globalThis.localStorage.getItem(THEME_KEY) as ThemeId | null;
        if (saved && THEME_OPTIONS.some((t) => t.id === saved)) {
          return saved;
        }
      }
    } catch {
      // ignore storage errors
    }
    return 'lime';
  }

  private saveTheme(id: ThemeId): void {
    try {
      if (typeof globalThis.localStorage !== 'undefined') {
        globalThis.localStorage.setItem(THEME_KEY, id);
      }
    } catch {
      // ignore storage errors
    }
  }
}
