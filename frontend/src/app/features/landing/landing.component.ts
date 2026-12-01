import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ThemeSwitcherComponent } from '../../shared/components/theme-switcher/theme-switcher.component';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, ThemeSwitcherComponent],
  template: `
    <div class="landing-page animated-bg-scene">
      <div class="ambient-layer" aria-hidden="true">
        <div class="ambient-grid"></div>
        <div class="ambient-orb orb-1"></div>
        <div class="ambient-orb orb-2"></div>
        <div class="ambient-orb orb-3"></div>
      </div>

      <header class="landing-nav">
        <div class="container nav-inner">
          <a routerLink="/" class="brand">
            <span class="brand-mark">
              <span class="sq-white"></span>
              <span class="sq-lime"></span>
            </span>
            <span class="brand-text">HOSTELHUB</span>
          </a>

          <nav class="nav-links">
            <a href="#features">Features</a>
            <a href="#roles">Roles</a>
            <a href="#workflow">Workflow</a>
          </nav>

          <div class="nav-actions">
            <app-theme-switcher />
            @if (auth.isAuthenticated()) {
              <a routerLink="/app/dashboard" class="btn btn-lime">Go to Dashboard</a>
            } @else {
              <a routerLink="/login" class="btn btn-outline">Login</a>
              <a routerLink="/signup" class="btn btn-lime">Sign Up</a>
            }
          </div>
        </div>
      </header>

      <main class="landing-main">
        <section class="hero">
          <div class="container hero-grid">
            <div class="hero-copy reveal">
              <span class="pill-tag">Multi-Hostel Platform • Boys &amp; Girls Hostels</span>
              <h1>Modern hostel operations, <span>unified in one place.</span></h1>
              <p class="hero-lead">
                Manage buildings, rooms, bed inventory, student admissions, allocations, monthly fee dues,
                and real-time collections across every hostel branch with strict role-based access control.
              </p>
              <div class="hero-cta">
                @if (auth.isAuthenticated()) {
                  <a routerLink="/app/dashboard" class="btn btn-primary">Open Dashboard</a>
                } @else {
                  <a routerLink="/signup" class="btn btn-lime">Student Sign Up</a>
                  <a routerLink="/login" class="btn btn-primary">Admin &amp; Staff Login</a>
                }
              </div>
              <div class="hero-metrics">
                <div><strong>Multi-Branch</strong><span>Boys &amp; Girls Hostels</span></div>
                <div><strong>Bed-Level</strong><span>Zero Double-Booking</span></div>
                <div><strong>RBAC Scoped</strong><span>7 Built-in Roles</span></div>
              </div>
            </div>

            <div class="hero-preview">
              <div class="preview-shell float-preview">
                <div class="preview-sidebar">
                  <div class="p-dot lime"></div>
                  <div class="p-pill active"></div>
                  <div class="p-pill"></div>
                  <div class="p-pill"></div>
                  <div class="p-pill"></div>
                </div>
                <div class="preview-body">
                  <div class="preview-kpis">
                    <div class="pk sky">
                      <span>Vacant Beds</span>
                      <strong>18 / 80</strong>
                    </div>
                    <div class="pk lime">
                      <span>Collections</span>
                      <strong>₹4.8L</strong>
                    </div>
                    <div class="pk lav">
                      <span>Occupancy</span>
                      <strong>78%</strong>
                    </div>
                  </div>
                  <div class="preview-lower">
                    <div class="preview-bars">
                      <div class="bar-label">Admissions vs Checkouts</div>
                      <div class="bars-row">
                        <span class="b l" style="height: 44%; animation-delay: 0s"></span>
                        <span class="b p" style="height: 26%; animation-delay: 0.2s"></span>
                        <span class="b l" style="height: 68%; animation-delay: 0.4s"></span>
                        <span class="b p" style="height: 36%; animation-delay: 0.6s"></span>
                        <span class="b l" style="height: 84%; animation-delay: 0.8s"></span>
                        <span class="b p" style="height: 48%; animation-delay: 1s"></span>
                        <span class="b l" style="height: 76%; animation-delay: 1.2s"></span>
                        <span class="b p" style="height: 32%; animation-delay: 1.4s"></span>
                      </div>
                    </div>
                    <div class="preview-dark">
                      <span>Occupancy Gauge</span>
                      <div class="semi-arc">
                        <div class="arc-fill"></div>
                        <div class="arc-center">78%</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section id="features" class="section">
          <div class="container">
            <div class="section-head">
              <h2>Complete HostelHub Platform Features</h2>
              <p>Built on Spring Boot 3, MySQL 8 Flyway migrations, and Angular 22 standalone modules.</p>
            </div>
            <div class="feature-grid">
              <article class="card f-card">
                <div class="f-icon sky">🏠</div>
                <h3>Boys' &amp; Girls' Multi-Hostel</h3>
                <p>Manage multiple branches under one organization with gender-validated registrations and branch-level settings.</p>
              </article>
              <article class="card f-card">
                <div class="f-icon lime">🏢</div>
                <h3>Building, Room &amp; Bed Inventory</h3>
                <p>Organize buildings, floors, room types, rents, and bed-level availability or maintenance states in real time.</p>
              </article>
              <article class="card f-card">
                <div class="f-icon lav">🛏️</div>
                <h3>Admissions &amp; Safe Allocations</h3>
                <p>Review applications, lock beds transactionally to prevent double-booking, transfer rooms, and track check-outs.</p>
              </article>
              <article class="card f-card">
                <div class="f-icon peach">💳</div>
                <h3>Fees, Partial Payments &amp; Receipts</h3>
                <p>Generate monthly rent dues, apply discounts or penalties, post partial payments, process refunds, and view receipts.</p>
              </article>
              <article class="card f-card">
                <div class="f-icon sky">📋</div>
                <h3>Attendance, Mess &amp; Maintenance</h3>
                <p>Full MySQL schema ready for daily attendance, leave requests, meal menus, visitor gate logs, and repair tickets.</p>
              </article>
              <article class="card f-card">
                <div class="f-icon lime">🛡️</div>
                <h3>RBAC Menus &amp; Student Portal</h3>
                <p>Dynamic role-based navigation enforced in Angular and Spring Security, plus a self-service portal for students.</p>
              </article>
            </div>
          </div>
        </section>

        <section id="roles" class="section alt-bg">
          <div class="container">
            <div class="section-head">
              <h2>Role-Based Portals &amp; Access</h2>
              <p>Every user gets a tailored navigation menu enforced both in the UI and backend APIs.</p>
            </div>
            <div class="roles-grid">
              <div class="card role-chip"><strong>Super Admin</strong><span>Platform-wide hostels, users, and global configuration</span></div>
              <div class="card role-chip"><strong>Hostel Admin</strong><span>Full branch control: rooms, students, admissions, fees</span></div>
              <div class="card role-chip"><strong>Hostel Manager</strong><span>Day-to-day allocations, transfers, and student records</span></div>
              <div class="card role-chip"><strong>Accountant</strong><span>Fee structures, monthly dues, payments, and refunds</span></div>
              <div class="card role-chip"><strong>Warden</strong><span>Student welfare, occupancy monitoring, and reports</span></div>
              <div class="card role-chip"><strong>Student Portal</strong><span>Personal room/bed details, fee dues, and payment receipts</span></div>
            </div>
          </div>
        </section>

        <section id="workflow" class="section">
          <div class="container">
            <div class="cta-banner card-dark">
              <div>
                <h2>Ready to launch HostelHub?</h2>
                <p>Sign in with your administrator credentials or register as a student to explore your portal.</p>
              </div>
              <div class="cta-actions">
                <a routerLink="/login" class="btn btn-lime">Login Now</a>
                <a routerLink="/signup" class="btn btn-outline dark-outline">Create Student Account</a>
              </div>
            </div>
          </div>
        </section>
      </main>

      <footer class="landing-footer">
        <div class="container footer-inner">
          <span>© 2026 HostelHub • Multi-Hostel Management System</span>
          <span>Spring Boot + MySQL 8 + Angular 22</span>
        </div>
      </footer>
    </div>
  `,
  styles: [`
    .landing-page { position: relative; min-height: 100vh; display: flex; flex-direction: column; }
    .landing-main, .landing-footer { position: relative; z-index: 2; }
    .container { max-width: 1180px; margin: 0 auto; padding: 0 22px; width: 100%; }

    .landing-nav { position: sticky; top: 0; z-index: 30; background: rgba(255, 255, 255, 0.84); backdrop-filter: blur(12px); border-bottom: 1px solid var(--border-subtle); }
    .nav-inner { display: flex; align-items: center; justify-content: space-between; height: 60px; gap: 14px; }
    .brand { display: inline-flex; align-items: center; gap: 10px; font-weight: 800; font-size: 15px; letter-spacing: 0.04em; color: var(--text-primary); }
    .brand-mark { position: relative; width: 26px; height: 26px; display: inline-block; }
    .sq-white { position: absolute; top: 2px; left: 2px; width: 15px; height: 15px; border: 2px solid var(--text-primary); border-radius: 4px; transform: rotate(45deg); }
    .sq-lime { position: absolute; bottom: 2px; right: 2px; width: 13px; height: 13px; background: var(--accent-lime); border-radius: 4px; transform: rotate(45deg); }

    .nav-links { display: flex; gap: 24px; font-size: var(--fs-base); font-weight: 600; color: var(--text-secondary); }
    .nav-links a:hover { color: var(--text-primary); }
    .nav-actions { display: flex; align-items: center; gap: 8px; }

    .hero { padding: 48px 0 42px; }
    .hero-grid { display: grid; grid-template-columns: 1.05fr 0.95fr; gap: 36px; align-items: center; }
    .reveal { animation: fadeSlideUp 0.55s ease-out both; }
    .pill-tag { display: inline-block; padding: 5px 13px; border-radius: var(--radius-pill); background: var(--accent-lime); color: var(--accent-lime-fg); font-size: var(--fs-xs); font-weight: 700; margin-bottom: 14px; }
    .hero-copy h1 { font-size: var(--fs-hero); line-height: 1.14; font-weight: 800; margin-bottom: 14px; }
    .hero-copy h1 span { color: var(--accent-lavender-deep); }
    .hero-lead { font-size: var(--fs-md); color: var(--text-secondary); line-height: 1.6; max-width: 520px; margin-bottom: 22px; }
    .hero-cta { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 24px; }
    .hero-metrics { display: flex; flex-wrap: wrap; gap: 24px; padding-top: 16px; border-top: 1px solid var(--border-subtle); }
    .hero-metrics div { display: flex; flex-direction: column; }
    .hero-metrics strong { font-size: var(--fs-md); font-weight: 700; }
    .hero-metrics span { font-size: var(--fs-xs); color: var(--text-secondary); }

    .hero-preview { position: relative; padding: 6px 0; }
    .float-preview { animation: previewBob 6s ease-in-out infinite; }
    .preview-shell { display: grid; grid-template-columns: 64px 1fr; background: #fff; border-radius: 22px; box-shadow: var(--shadow-elevated); overflow: hidden; border: 1px solid var(--border-subtle); min-height: 300px; }
    .preview-sidebar { background: var(--bg-sidebar); padding: 16px 10px; display: flex; flex-direction: column; gap: 12px; align-items: center; }
    .p-dot { width: 18px; height: 18px; border-radius: 5px; transform: rotate(45deg); margin-bottom: 8px; }
    .p-dot.lime { background: var(--accent-lime); }
    .p-pill { width: 40px; height: 10px; border-radius: 999px; background: rgba(255,255,255,0.14); }
    .p-pill.active { width: 52px; height: 22px; background: #fff; margin-left: 10px; }
    .preview-body { padding: 16px; display: flex; flex-direction: column; gap: 12px; background: #fafbfd; }
    .preview-kpis { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
    .pk { border-radius: 12px; padding: 10px; display: flex; flex-direction: column; gap: 3px; }
    .pk span { font-size: 11px; font-weight: 600; color: var(--text-secondary); }
    .pk strong { font-size: 15px; font-weight: 800; }
    .pk.sky { background: var(--accent-sky); }
    .pk.lime { background: var(--accent-lime); }
    .pk.lav { background: var(--accent-lavender); }
    .preview-lower { display: grid; grid-template-columns: 1.3fr 1fr; gap: 10px; flex: 1; }
    .preview-bars { background: #fff; border-radius: 14px; padding: 12px; border: 1px solid var(--border-subtle); display: flex; flex-direction: column; justify-content: space-between; overflow: hidden; }
    .bar-label { font-size: 11px; font-weight: 700; }
    .bars-row { display: flex; align-items: flex-end; gap: 6px; height: 104px; padding-top: 10px; overflow: hidden; }
    .bars-row .b { flex: 1; border-radius: 999px; animation: barPulse 2.8s ease-in-out infinite alternate; }
    .bars-row .b.l { background: var(--accent-lime); }
    .bars-row .b.p { background: var(--accent-lavender); }
    .preview-dark { background: var(--bg-sidebar); color: #fff; border-radius: 14px; padding: 12px; display: flex; flex-direction: column; justify-content: space-between; align-items: center; }
    .preview-dark span { font-size: 11px; font-weight: 600; align-self: flex-start; }
    .semi-arc { position: relative; width: 100px; height: 54px; overflow: hidden; display: flex; align-items: flex-end; justify-content: center; }
    .arc-fill { position: absolute; top: 0; width: 100px; height: 100px; border-radius: 50%; border: 12px solid var(--accent-lime); border-bottom-color: var(--accent-lavender); border-right-color: var(--accent-lavender); transform: rotate(-20deg); }
    .arc-center { position: relative; font-size: 14px; font-weight: 800; color: var(--accent-lime); }

    @keyframes previewBob {
      0%, 100% { transform: translateY(0px); }
      50% { transform: translateY(-5px); }
    }
    @keyframes barPulse {
      0% { transform: scaleY(0.86); transform-origin: bottom; }
      100% { transform: scaleY(1); transform-origin: bottom; }
    }

    .section { padding: 44px 0; position: relative; }
    .alt-bg { background: rgba(255, 255, 255, 0.88); backdrop-filter: blur(8px); border-top: 1px solid var(--border-subtle); border-bottom: 1px solid var(--border-subtle); }
    .section-head { text-align: center; max-width: 580px; margin: 0 auto 28px; }
    .section-head h2 { font-size: var(--fs-2xl); margin-bottom: 6px; }
    .section-head p { color: var(--text-secondary); }

    .feature-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 16px; }
    .f-card { display: flex; flex-direction: column; gap: 8px; transition: transform 0.18s ease, box-shadow 0.18s ease; }
    .f-card:hover { transform: translateY(-3px); box-shadow: var(--shadow-elevated); }
    .f-icon { width: 40px; height: 40px; border-radius: 10px; display: grid; place-items: center; font-size: 18px; }
    .f-icon.sky { background: var(--accent-sky); }
    .f-icon.lime { background: var(--accent-lime); }
    .f-icon.lav { background: var(--accent-lavender); }
    .f-icon.peach { background: var(--accent-peach); }
    .f-card p { color: var(--text-secondary); font-size: var(--fs-sm); line-height: 1.55; }

    .roles-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 12px; }
    .role-chip { display: flex; flex-direction: column; gap: 5px; transition: transform 0.16s ease; }
    .role-chip:hover { transform: translateY(-2px); }
    .role-chip span { font-size: var(--fs-sm); color: var(--text-secondary); }

    .cta-banner { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 18px; padding: 26px 28px; }
    .cta-banner h2 { font-size: var(--fs-xl); margin-bottom: 4px; }
    .cta-banner p { color: #cbd5e1; font-size: var(--fs-sm); }
    .cta-actions { display: flex; flex-wrap: wrap; gap: 10px; }
    .dark-outline { background: transparent; color: #fff; border-color: rgba(255,255,255,0.28); }
    .dark-outline:hover { background: rgba(255,255,255,0.1); color: #fff; }

    .landing-footer { margin-top: auto; padding: 18px 0; border-top: 1px solid var(--border-subtle); color: var(--text-secondary); font-size: var(--fs-xs); background: rgba(255, 255, 255, 0.85); }
    .footer-inner { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 10px; }

    @media (max-width: 900px) {
      .hero-grid { grid-template-columns: 1fr; }
      .nav-links { display: none; }
    }
    @media (max-width: 520px) {
      .preview-kpis { grid-template-columns: 1fr; }
      .preview-lower { grid-template-columns: 1fr; }
      .feature-grid { grid-template-columns: 1fr; }
    }
  `]
})
export class LandingComponent {
  readonly auth = inject(AuthService);
}
