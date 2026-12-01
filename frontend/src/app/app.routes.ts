import { Routes } from '@angular/router';
import { authGuard, guestGuard, permissionGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/landing/landing.component').then((m) => m.LandingComponent)
  },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/authentication/login/login.component').then((m) => m.LoginComponent)
  },
  {
    path: 'signup',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/authentication/signup/signup.component').then((m) => m.SignupComponent)
  },
  {
    path: 'app',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell/shell.component').then((m) => m.ShellComponent),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {
        path: 'dashboard',
        loadComponent: () => import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent)
      },
      {
        path: 'hostels',
        canActivate: [permissionGuard(['HOSTEL:VIEW'])],
        loadComponent: () => import('./features/hostel/hostels.component').then((m) => m.HostelsComponent)
      },
      {
        path: 'rooms',
        canActivate: [permissionGuard(['BUILDING:VIEW', 'ROOM:VIEW'])],
        loadComponent: () => import('./features/rooms/rooms.component').then((m) => m.RoomsComponent)
      },
      {
        path: 'students',
        canActivate: [permissionGuard(['STUDENT:VIEW'])],
        loadComponent: () => import('./features/students/students.component').then((m) => m.StudentsComponent)
      },
      {
        path: 'admissions',
        canActivate: [permissionGuard(['ADMISSION:VIEW'])],
        loadComponent: () => import('./features/admissions/admissions.component').then((m) => m.AdmissionsComponent)
      },
      {
        path: 'allocations',
        canActivate: [permissionGuard(['ALLOCATION:VIEW'])],
        loadComponent: () => import('./features/allocations/allocations.component').then((m) => m.AllocationsComponent)
      },
      {
        path: 'fees',
        canActivate: [permissionGuard(['FEE:VIEW'])],
        loadComponent: () => import('./features/fees/fees.component').then((m) => m.FeesComponent)
      },
      {
        path: 'payments',
        canActivate: [permissionGuard(['PAYMENT:VIEW'])],
        loadComponent: () => import('./features/payments/payments.component').then((m) => m.PaymentsComponent)
      },
      {
        path: 'users',
        canActivate: [permissionGuard(['USER:VIEW'])],
        loadComponent: () => import('./features/users/users.component').then((m) => m.UsersComponent)
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
