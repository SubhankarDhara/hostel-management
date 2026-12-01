import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { PublicHostelInfo } from '../../../core/models/api.models';
import { ThemeSwitcherComponent } from '../../../shared/components/theme-switcher/theme-switcher.component';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ThemeSwitcherComponent],
  template: `
    <div class="auth-page animated-bg-scene">
      <div class="ambient-layer" aria-hidden="true">
        <div class="ambient-grid"></div>
        <div class="ambient-orb orb-1"></div>
        <div class="ambient-orb orb-2"></div>
        <div class="ambient-orb orb-3"></div>
        <div class="aurora-sweep"></div>
        <div class="bg-rings">
          <span class="ring r1"></span>
          <span class="ring r2"></span>
          <span class="diamond d1"></span>
          <span class="diamond d2"></span>
        </div>
        <div class="floating-particles">
          <span class="pt p1"></span>
          <span class="pt p2"></span>
          <span class="pt p3"></span>
          <span class="pt p4"></span>
          <span class="pt p5"></span>
          <span class="pt p6"></span>
          <span class="pt p7"></span>
          <span class="pt p8"></span>
        </div>
      </div>

      <div class="auth-top-theme">
        <app-theme-switcher />
      </div>

      <div class="auth-shell">
        <aside class="auth-brand-panel">
          <a routerLink="/" class="brand-dark">
            <span class="sq-lime"></span>
            <span>HOSTELHUB</span>
          </a>
          <div class="brand-copy">
            <span class="tag">Student Self-Service Registration</span>
            <h2>Join your hostel portal in seconds.</h2>
            <p>Track your room and bed allocation, download fee receipts, and stay updated with hostel operations.</p>
          </div>

          <div class="panel-illustration" aria-hidden="true">
            <div class="badge-row">
              <span class="float-badge fb-1"><i class="dot lime"></i> Room &amp; Bed Info</span>
              <span class="float-badge fb-2"><i class="dot lav"></i> Instant Receipts</span>
            </div>
            <svg viewBox="0 0 240 116" class="auth-svg" fill="none">
              <ellipse cx="120" cy="64" rx="100" ry="32" stroke="var(--accent-lime)" stroke-opacity="0.32" stroke-width="1.4" class="dash-orbit" />
              <ellipse cx="120" cy="64" rx="76" ry="22" stroke="var(--accent-lavender)" stroke-opacity="0.28" stroke-width="1.2" class="dash-orbit-rev" />
              <g class="float-bldg">
                <rect x="64" y="20" width="112" height="72" rx="12" fill="rgba(255,255,255,0.06)" stroke="var(--accent-lavender)" stroke-opacity="0.7" stroke-width="1.5" />
                <circle cx="92" cy="50" r="14" fill="var(--accent-lime)" fill-opacity="0.88" class="pulse-avatar" />
                <rect x="116" y="38" width="46" height="8" rx="4" fill="var(--accent-sky)" fill-opacity="0.85" />
                <rect x="116" y="53" width="34" height="7" rx="3.5" fill="var(--accent-lavender)" fill-opacity="0.75" />
                <rect x="80" y="74" width="80" height="7" rx="3.5" fill="rgba(255,255,255,0.22)" />
              </g>
            </svg>
          </div>
        </aside>

        <section class="auth-form-panel">
          <div class="form-head stagger s1">
            <h1>Create Account</h1>
            <p>Register as a student and select your hostel branch</p>
          </div>

          @if (error()) {
            <div class="alert alert-error">{{ error() }}</div>
          }

          <form [formGroup]="form" (ngSubmit)="submit()" class="auth-form">
            <div class="form-grid stagger s2">
              <div class="field">
                <label>Full Name</label>
                <input class="input" type="text" formControlName="fullName" placeholder="e.g. Aarav Sharma" />
              </div>
              <div class="field">
                <label>Username</label>
                <input class="input" type="text" formControlName="username" placeholder="e.g. aarav.s" />
              </div>
            </div>

            <div class="form-grid stagger s3">
              <div class="field">
                <label>Email</label>
                <input class="input" type="email" formControlName="email" placeholder="aarav@example.com" />
              </div>
              <div class="field">
                <label>Phone</label>
                <input class="input" type="text" formControlName="phone" placeholder="+91 9876543210" />
              </div>
            </div>

            <div class="form-grid stagger s3">
              <div class="field">
                <label>Hostel Branch (Optional)</label>
                <select class="select" formControlName="hostelId">
                  <option [ngValue]="null">-- Select Hostel --</option>
                  @for (h of hostels(); track h.id) {
                    <option [ngValue]="h.id">{{ h.name }} ({{ h.hostelType }})</option>
                  }
                </select>
              </div>
              <div class="field">
                <label>Gender</label>
                <select class="select" formControlName="gender">
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
            </div>

            <div class="field stagger s4">
              <label>Password (min 6 characters)</label>
              <input class="input" type="password" formControlName="password" placeholder="Create a strong password" />
            </div>

            <button class="btn btn-lime btn-full btn-shimmer stagger s4" type="submit" [disabled]="loading() || form.invalid">
              {{ loading() ? 'Creating account...' : 'Sign Up & Continue' }}
            </button>
          </form>

          <div class="auth-footer stagger s4">
            <span>Already registered? <a routerLink="/login">Sign in</a></span>
            <a routerLink="/">Back to Home</a>
          </div>
        </section>
      </div>
    </div>
  `,
  styles: [`
    .auth-page { position: relative; min-height: 100vh; display: grid; place-items: center; padding: 24px; }
    .auth-top-theme { position: fixed; top: 16px; right: 20px; z-index: 30; }

    .aurora-sweep {
      position: absolute;
      inset: -35%;
      background: conic-gradient(from 45deg at 50% 50%, transparent 0deg, rgba(255,255,255,0.34) 70deg, transparent 155deg);
      animation: auroraRotate 15s linear infinite;
      opacity: 0.55;
    }

    .bg-rings { position: absolute; inset: 0; pointer-events: none; }
    .ring {
      position: absolute;
      border-radius: 50%;
      border: 2px dashed var(--accent-lavender);
      opacity: 0.28;
    }
    .r1 { width: 320px; height: 320px; top: 8%; left: 6%; animation: auroraRotate 28s linear infinite; }
    .r2 { width: 240px; height: 240px; bottom: 10%; right: 8%; border-color: var(--accent-lime); animation: auroraRotate 22s linear infinite reverse; }
    .diamond {
      position: absolute;
      width: 56px;
      height: 56px;
      border-radius: 14px;
      border: 2px solid var(--accent-lavender);
      opacity: 0.3;
      animation: diamondDrift 10s ease-in-out infinite alternate;
    }
    .d1 { top: 20%; right: 18%; }
    .d2 { bottom: 18%; left: 16%; border-color: var(--accent-lime); animation-delay: -4s; }

    .floating-particles { position: absolute; inset: 0; pointer-events: none; }
    .pt {
      position: absolute;
      border-radius: 50%;
      opacity: 0.72;
      animation: particleRise 8s ease-in-out infinite;
    }
    .p1 { width: 12px; height: 12px; background: var(--accent-lime); left: 10%; top: 72%; animation-duration: 7.5s; }
    .p2 { width: 16px; height: 16px; background: var(--accent-lavender); left: 22%; top: 20%; animation-duration: 10s; animation-delay: -2s; }
    .p3 { width: 10px; height: 10px; background: var(--accent-sky); left: 78%; top: 68%; animation-duration: 8.5s; animation-delay: -4s; }
    .p4 { width: 14px; height: 14px; background: var(--accent-lime); left: 88%; top: 25%; animation-duration: 9.5s; animation-delay: -5s; }
    .p5 { width: 9px; height: 9px; background: var(--accent-lavender); left: 52%; top: 88%; animation-duration: 11s; animation-delay: -3s; }
    .p6 { width: 13px; height: 13px; background: var(--accent-sky); left: 62%; top: 14%; animation-duration: 9s; animation-delay: -6s; }
    .p7 { width: 11px; height: 11px; background: var(--accent-lime); left: 36%; top: 12%; animation-duration: 8s; animation-delay: -1s; }
    .p8 { width: 15px; height: 15px; background: var(--accent-lavender); left: 82%; top: 52%; animation-duration: 10.5s; animation-delay: -7s; }

    .auth-shell {
      position: relative;
      z-index: 2;
      width: 100%;
      max-width: 960px;
      display: grid;
      grid-template-columns: 0.85fr 1.15fr;
      background: rgba(255, 255, 255, 0.93);
      backdrop-filter: blur(14px);
      border-radius: 22px;
      overflow: hidden;
      box-shadow: var(--shadow-elevated);
      border: 1px solid var(--border-subtle);
      animation: cardEnter 0.5s cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .auth-brand-panel { position: relative; background: var(--bg-sidebar); color: #fff; padding: 30px; display: flex; flex-direction: column; justify-content: space-between; overflow: hidden; transition: background-color 0.25s ease; }
    .brand-dark { display: inline-flex; align-items: center; gap: 10px; font-weight: 800; font-size: 15px; letter-spacing: 0.05em; }
    .sq-lime { width: 15px; height: 15px; background: var(--accent-lime); border-radius: 4px; transform: rotate(45deg); display: inline-block; animation: spinLogo 6s ease-in-out infinite alternate; }
    .brand-copy { position: relative; z-index: 2; margin: 16px 0 8px; }
    .tag { display: inline-block; padding: 5px 12px; border-radius: 999px; background: rgba(255, 255, 255, 0.1); color: var(--accent-lavender); font-size: var(--fs-xs); font-weight: 600; margin-bottom: 10px; }
    .brand-copy h2 { font-size: 21px; margin-bottom: 8px; line-height: 1.25; }
    .brand-copy p { color: #cbd5e1; font-size: var(--fs-sm); line-height: 1.55; }

    .panel-illustration { position: relative; margin-top: 8px; padding-top: 6px; }
    .badge-row { display: flex; justify-content: space-between; gap: 8px; margin-bottom: 6px; padding: 6px 2px 2px; }
    .auth-svg { width: 100%; height: 116px; display: block; overflow: hidden; }
    .dash-orbit { stroke-dasharray: 6 6; animation: dashFlow 8s linear infinite; }
    .dash-orbit-rev { stroke-dasharray: 4 6; animation: dashFlow 10s linear infinite reverse; }
    .float-bldg { animation: floatGentle 4.8s ease-in-out infinite; }
    .pulse-avatar { animation: avatarPulse 2.6s ease-in-out infinite alternate; }

    .float-badge {
      padding: 4px 10px;
      border-radius: 999px;
      background: rgba(255, 255, 255, 0.11);
      border: 1px solid rgba(255, 255, 255, 0.16);
      font-size: 11px;
      font-weight: 600;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      animation: badgeBob 4.2s ease-in-out infinite;
    }
    @keyframes badgeBob {
      0%, 100% { transform: translateY(0px); }
      50% { transform: translateY(-4px); }
    }
    .fb-2 { animation-delay: -2s; }
    .dot { width: 7px; height: 7px; border-radius: 50%; display: inline-block; }
    .dot.lime { background: var(--accent-lime); }
    .dot.lav { background: var(--accent-lavender); }

    .auth-form-panel { padding: 32px 34px; }
    .form-head { margin-bottom: 16px; }
    .form-head h1 { font-size: var(--fs-2xl); margin-bottom: 4px; }
    .form-head p { color: var(--text-secondary); font-size: var(--fs-sm); }
    .auth-form { display: flex; flex-direction: column; gap: 12px; }
    .btn-full { width: 100%; margin-top: 4px; }

    .btn-shimmer { position: relative; overflow: hidden; }
    .btn-shimmer::after {
      content: '';
      position: absolute;
      inset: 0;
      transform: translateX(-100%);
      background: linear-gradient(90deg, transparent, rgba(255,255,255,0.38), transparent);
      transition: transform 0.6s ease;
    }
    .btn-shimmer:hover:not(:disabled)::after { transform: translateX(100%); }

    .stagger { animation: fadeSlideUp 0.45s ease-out both; }
    .s1 { animation-delay: 0.05s; }
    .s2 { animation-delay: 0.11s; }
    .s3 { animation-delay: 0.17s; }
    .s4 { animation-delay: 0.23s; }

    .auth-footer { margin-top: 18px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; font-size: var(--fs-sm); color: var(--text-secondary); }
    .auth-footer a { font-weight: 700; color: var(--text-primary); text-decoration: underline; }

    @keyframes auroraRotate {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }
    @keyframes dashFlow {
      from { stroke-dashoffset: 0; }
      to { stroke-dashoffset: -48; }
    }
    @keyframes diamondDrift {
      0% { transform: rotate(20deg) translate(0, 0); }
      100% { transform: rotate(65deg) translate(22px, -18px); }
    }
    @keyframes particleRise {
      0%, 100% { transform: translate(0, 0) scale(1); opacity: 0.5; }
      50% { transform: translate(22px, -36px) scale(1.3); opacity: 0.95; }
    }
    @keyframes cardEnter {
      from { opacity: 0; transform: translateY(18px) scale(0.97); }
      to { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes spinLogo {
      0% { transform: rotate(45deg); }
      100% { transform: rotate(135deg); }
    }
    @keyframes avatarPulse {
      0% { opacity: 0.72; }
      100% { opacity: 1; }
    }

    @media (max-width: 820px) {
      .auth-shell { grid-template-columns: 1fr; }
      .auth-brand-panel { padding: 24px; }
      .panel-illustration { display: none; }
      .auth-form-panel { padding: 24px 20px; }
    }
  `]
})
export class SignupComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly hostels = signal<PublicHostelInfo[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    fullName: ['', [Validators.required]],
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    hostelId: [null as number | null],
    gender: ['MALE' as 'MALE' | 'FEMALE' | 'OTHER'],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  ngOnInit(): void {
    this.auth.getPublicHostels().subscribe({
      next: (res) => this.hostels.set(res.data || []),
      error: () => void 0
    });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set(null);

    const v = this.form.getRawValue();
    this.auth
      .signup({
        fullName: v.fullName || '',
        username: v.username || '',
        email: v.email || '',
        phone: v.phone || undefined,
        hostelId: v.hostelId,
        gender: v.gender,
        password: v.password || ''
      })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.router.navigate(['/app/dashboard']);
        },
        error: (err) => {
          this.loading.set(false);
          this.error.set(err?.error?.message || 'Registration failed');
        }
      });
  }
}
