import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  it('should default to lime theme and update document data-theme attribute', () => {
    const service = TestBed.inject(ThemeService);
    expect(service.currentTheme()).toBe('lime');

    service.setTheme('ocean');
    expect(service.currentTheme()).toBe('ocean');
    expect(document.documentElement.getAttribute('data-theme')).toBe('ocean');
  });
});
