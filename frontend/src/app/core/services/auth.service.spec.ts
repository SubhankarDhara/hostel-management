import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should not be authenticated initially', () => {
    expect(service.isAuthenticated()).toBe(false);
    expect(service.hasPermission('ROOM:VIEW')).toBe(false);
  });

  it('should evaluate hostel-scoped permissions after login', () => {
    service.login('warden1', 'secret123').subscribe();

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({
      success: true,
      timestamp: new Date().toISOString(),
      data: {
        accessToken: 'jwt-token',
        refreshToken: 'refresh-token',
        tokenType: 'Bearer',
        expiresInMs: 900000,
        user: {
          id: 2,
          organizationId: 1,
          username: 'warden1',
          fullName: 'Warden One',
          superAdmin: false,
          hostelRoles: { '1': ['WARDEN'] },
          hostelPermissions: { '1': ['ROOM:VIEW', 'STUDENT:VIEW'] }
        }
      }
    });

    expect(service.isAuthenticated()).toBe(true);
    expect(service.hasPermission('ROOM:VIEW')).toBe(true);
    expect(service.hasPermission('PAYMENT:CREATE')).toBe(false);
    expect(service.isStudentOnly()).toBe(false);
  });
});
