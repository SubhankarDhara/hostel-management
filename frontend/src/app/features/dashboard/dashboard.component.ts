import { Component, computed, effect, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';
import { Admission, DashboardSummary, PortalSummary, Student } from '../../core/models/api.models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe, RouterLink],
  template: `
    @if (auth.isStudentOnly()) {
      <!-- Student Self-Service Dashboard -->
      <div class="page-header">
        <div>
          <h1>Student Portal</h1>
          <p class="page-subtitle">Your room allocation, fee dues, and payment receipts</p>
        </div>
      </div>

      @if (portal(); as p) {
        <div class="kpi-row">
          <div class="kpi-card sky">
            <div class="kpi-icon">🛏</div>
            <div>
              <span>Assigned Room &amp; Bed</span>
              <strong>{{ p.roomNumber ? p.roomNumber + ' / ' + p.bedCode : 'Not Allocated' }}</strong>
            </div>
          </div>
          <div class="kpi-card lime">
            <div class="kpi-icon">🧾</div>
            <div>
              <span>Total Outstanding</span>
              <strong>{{ p.totalOutstanding | currency:'INR':'symbol':'1.0-0' }}</strong>
            </div>
          </div>
          <div class="kpi-card lav">
            <div class="kpi-icon">🏢</div>
            <div>
              <span>Hostel Branch</span>
              <strong>{{ p.hostelName || 'Unassigned' }}</strong>
            </div>
          </div>
        </div>

        <div class="two-col">
          <div class="card">
            <div class="card-head">
              <h2>My Fee Invoices</h2>
            </div>
            @if (p.fees.length === 0) {
              <div class="empty-state">No fee invoices found.</div>
            } @else {
              <div class="table-wrap">
                <table class="hh-table">
                  <thead>
                    <tr>
                      <th>Invoice</th>
                      <th>Month</th>
                      <th>Due Date</th>
                      <th>Net</th>
                      <th>Balance</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    @for (f of p.fees; track f.id) {
                      <tr>
                        <td><strong>{{ f.invoiceNumber }}</strong></td>
                        <td>{{ f.billingMonth || '-' }}</td>
                        <td>{{ f.dueDate }}</td>
                        <td>{{ f.netAmount | currency:'INR':'symbol':'1.0-0' }}</td>
                        <td>{{ f.balanceAmount | currency:'INR':'symbol':'1.0-0' }}</td>
                        <td><span class="badge" [class]="feeBadge(f.status)">{{ f.status }}</span></td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            }
          </div>

          <div class="card">
            <div class="card-head">
              <h2>My Payment Receipts</h2>
            </div>
            @if (p.payments.length === 0) {
              <div class="empty-state">No payments recorded yet.</div>
            } @else {
              <div class="table-wrap">
                <table class="hh-table">
                  <thead>
                    <tr>
                      <th>Receipt</th>
                      <th>Date</th>
                      <th>Method</th>
                      <th>Amount</th>
                    </tr>
                  </thead>
                  <tbody>
                    @for (pay of p.payments; track pay.id) {
                      <tr>
                        <td><strong>{{ pay.receiptNumber }}</strong></td>
                        <td>{{ pay.paymentDate | date:'mediumDate' }}</td>
                        <td>{{ pay.paymentMethod }}</td>
                        <td><strong>{{ pay.amount | currency:'INR':'symbol':'1.0-0' }}</strong></td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            }
          </div>
        </div>
      } @else {
        <div class="card empty-state">Loading your student portal...</div>
      }
    } @else {
      <!-- Admin / Operations Dashboard -->
      @if (!auth.selectedHostelId()) {
        <div class="card onboarding-card">
          <h1>Welcome to HostelHub</h1>
          <p class="page-subtitle">No hostel branch is selected or created yet. Create your first hostel branch to start managing rooms, students, and fees.</p>
          @if (auth.isSuperAdmin()) {
            <a routerLink="/app/hostels" class="btn btn-lime">+ Create First Hostel</a>
          }
        </div>
      } @else {
        <div class="page-header">
          <div>
            <h1>Dashboard Overview</h1>
            <p class="page-subtitle">Real-time occupancy, admissions, and fee collections for the selected hostel</p>
          </div>
          <div class="page-header-actions">
            @if (auth.hasPermission('STUDENT:CREATE')) {
              <a routerLink="/app/students" class="btn btn-outline">+ Students</a>
            }
            @if (auth.hasPermission('ALLOCATION:CREATE')) {
              <a routerLink="/app/allocations" class="btn btn-outline">+ Allocate Bed</a>
            }
            @if (auth.hasPermission('PAYMENT:CREATE')) {
              <a routerLink="/app/payments" class="btn btn-lime">+ Record Payment</a>
            }
          </div>
        </div>

        <div class="dash-grid">
          <div class="dash-main">
            <div class="kpi-row">
              <div class="kpi-card sky">
                <div class="kpi-icon">🚪</div>
                <div>
                  <span>Vacant Beds</span>
                  <strong>{{ summary()?.availableBeds ?? 0 }}/{{ summary()?.totalBeds ?? 0 }}</strong>
                </div>
              </div>
              <div class="kpi-card lime">
                <div class="kpi-icon">📝</div>
                <div>
                  <span>Pending Admissions</span>
                  <strong>{{ summary()?.pendingAdmissions ?? 0 }}</strong>
                </div>
              </div>
              <div class="kpi-card lav">
                <div class="kpi-icon">👥</div>
                <div>
                  <span>Total Active Students</span>
                  <strong>{{ summary()?.totalActiveStudents ?? 0 }}/{{ summary()?.totalBeds ?? 0 }}</strong>
                </div>
              </div>
            </div>

            <div class="card chart-card">
              <div class="card-head">
                <h2>Monthly Operations Snapshot</h2>
                <div class="legend">
                  <span><i class="dot lime"></i> Occupied / Collected</span>
                  <span><i class="dot lav"></i> Vacant / Due</span>
                </div>
              </div>
              <div class="bar-chart">
                @for (bar of comparisonBars(); track bar.label) {
                  <div class="bar-col">
                    <div class="bar-pair">
                      <div class="bar lime" [style.height.%]="bar.primaryPct" [title]="bar.label + ': ' + bar.primaryPct + '%'"></div>
                      <div class="bar lav" [style.height.%]="bar.secondaryPct" [title]="bar.label + ': ' + bar.secondaryPct + '%'"></div>
                    </div>
                    <span class="bar-x">{{ bar.label }}</span>
                  </div>
                }
              </div>
            </div>

            <div class="card">
              <div class="card-head">
                <h2>Recent Admissions</h2>
                <a routerLink="/app/admissions" class="btn btn-outline btn-sm">Manage All</a>
              </div>
              @if (recentAdmissions().length === 0) {
                <div class="empty-state">
                  <span>No admissions recorded yet for this hostel.</span>
                  @if (auth.hasPermission('ADMISSION:CREATE')) {
                    <a routerLink="/app/admissions" class="btn btn-lime">Create First Admission</a>
                  }
                </div>
              } @else {
                <div class="table-wrap">
                  <table class="hh-table">
                    <thead>
                      <tr>
                        <th>Admission #</th>
                        <th>Student</th>
                        <th>Applied</th>
                        <th>Monthly Fee</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      @for (adm of recentAdmissions(); track adm.id) {
                        <tr>
                          <td><strong>{{ adm.admissionNumber }}</strong></td>
                          <td>{{ studentLabel(adm.studentId) }}</td>
                          <td>{{ adm.applicationDate }}</td>
                          <td>{{ adm.monthlyFee | currency:'INR':'symbol':'1.0-0' }}</td>
                          <td><span class="badge" [class]="admBadge(adm.status)">{{ adm.status }}</span></td>
                        </tr>
                      }
                    </tbody>
                  </table>
                </div>
              }
            </div>
          </div>

          <div class="dash-side">
            <div class="card side-card">
              <h2>Fee Collection Status</h2>
              <div class="donut-wrap">
                <svg viewBox="0 0 140 140" class="donut-svg">
                  <circle cx="70" cy="70" r="52" fill="none" stroke="var(--accent-lavender)" stroke-width="20" />
                  <circle
                    cx="70"
                    cy="70"
                    r="52"
                    fill="none"
                    stroke="var(--accent-lime)"
                    stroke-width="20"
                    [attr.stroke-dasharray]="paidDashArray()"
                    stroke-dashoffset="81.68"
                  />
                </svg>
                <div class="donut-center">
                  <strong>{{ paidPercent() }}%</strong>
                  <span>Collected</span>
                </div>
              </div>
              <div class="side-stats">
                <div><span>Collected</span><strong>{{ summary()?.monthlyCollections ?? 0 | currency:'INR':'symbol':'1.0-0' }}</strong></div>
                <div><span>Outstanding</span><strong>{{ summary()?.totalOutstandingFees ?? 0 | currency:'INR':'symbol':'1.0-0' }}</strong></div>
              </div>
              <div class="legend center">
                <span><i class="dot lime"></i> Paid ({{ paidPercent() }}%)</span>
                <span><i class="dot lav"></i> Due ({{ 100 - paidPercent() }}%)</span>
              </div>
            </div>

            <div class="card-dark side-card">
              <h2>Occupancy Overview</h2>
              <div class="gauge-wrap">
                <svg viewBox="0 0 200 115" class="gauge-svg">
                  <path d="M 20 100 A 80 80 0 0 1 180 100" fill="none" stroke="rgba(255,255,255,0.16)" stroke-width="20" stroke-linecap="round" />
                  <path
                    d="M 20 100 A 80 80 0 0 1 180 100"
                    fill="none"
                    stroke="var(--accent-lime)"
                    stroke-width="20"
                    stroke-linecap="round"
                    [attr.stroke-dasharray]="occupancyDashArray()"
                  />
                </svg>
                <div class="gauge-badge">{{ summary()?.occupancyRatePercent ?? 0 }}%</div>
              </div>
              <div class="gauge-labels">
                <div><span class="dot lime"></span> Occupied: <strong>{{ summary()?.occupiedBeds ?? 0 }}</strong></div>
                <div><span class="dot lav"></span> Maint: <strong>{{ summary()?.maintenanceBeds ?? 0 }}</strong></div>
              </div>
            </div>
          </div>
        </div>
      }
    }
  `,
  styles: [`
    .dash-grid { display: grid; grid-template-columns: 1fr 300px; gap: 18px; align-items: start; animation: fadeSlideUp 0.3s ease-out; }
    .dash-main { display: flex; flex-direction: column; gap: 16px; min-width: 0; }
    .dash-side { display: flex; flex-direction: column; gap: 16px; }

    .kpi-row { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
    .kpi-card {
      border-radius: var(--radius-lg);
      padding: 15px 16px;
      display: flex;
      align-items: center;
      gap: 12px;
      box-shadow: var(--shadow-card);
      transition: transform 0.16s ease, background-color 0.22s ease;
    }
    .kpi-card:hover { transform: translateY(-2px); }
    .kpi-card.sky { background: var(--accent-sky); }
    .kpi-card.lime { background: var(--accent-lime); }
    .kpi-card.lav { background: var(--accent-lavender); }
    .kpi-icon { width: 40px; height: 40px; border-radius: 11px; background: rgba(255,255,255,0.78); display: grid; place-items: center; font-size: 18px; flex-shrink: 0; }
    .kpi-card span { display: block; font-size: var(--fs-xs); font-weight: 600; color: var(--text-secondary); }
    .kpi-card strong { display: block; font-size: 19px; font-weight: 800; color: var(--text-primary); margin-top: 2px; }

    .card-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 14px; flex-wrap: wrap; }
    .legend { display: flex; align-items: center; gap: 14px; font-size: var(--fs-xs); color: var(--text-secondary); font-weight: 600; }
    .legend.center { justify-content: center; margin-top: 6px; }
    .dot { display: inline-block; width: 9px; height: 9px; border-radius: 50%; margin-right: 5px; }
    .dot.lime { background: var(--accent-lime); border: 1px solid rgba(0,0,0,0.18); }
    .dot.lav { background: var(--accent-lavender); }

    .bar-chart { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; align-items: end; height: 175px; padding-top: 10px; }
    .bar-col { display: flex; flex-direction: column; align-items: center; height: 100%; justify-content: flex-end; gap: 8px; }
    .bar-pair { display: flex; align-items: flex-end; gap: 6px; height: 140px; width: 100%; justify-content: center; }
    .bar { width: 12px; border-radius: 999px; transition: height 0.35s ease, background-color 0.2s ease; min-height: 10%; }
    .bar.lime { background: var(--accent-lime); }
    .bar.lav { background: var(--accent-lavender); }
    .bar-x { font-size: var(--fs-xs); color: var(--text-secondary); font-weight: 600; }

    .side-card { display: flex; flex-direction: column; gap: 12px; }
    .donut-wrap { position: relative; width: 148px; height: 148px; margin: 4px auto; display: grid; place-items: center; }
    .donut-svg { width: 100%; height: 100%; transform: rotate(-90deg); }
    .donut-center { position: absolute; text-align: center; }
    .donut-center strong { display: block; font-size: 18px; font-weight: 800; }
    .donut-center span { font-size: var(--fs-xs); color: var(--text-secondary); }

    .side-stats { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; background: var(--bg-canvas); padding: 10px 12px; border-radius: var(--radius-md); }
    .side-stats span { display: block; font-size: 11px; color: var(--text-secondary); }
    .side-stats strong { font-size: var(--fs-sm); font-weight: 700; }

    .gauge-wrap { position: relative; display: flex; flex-direction: column; align-items: center; margin-top: 4px; }
    .gauge-svg { width: 185px; height: 105px; }
    .gauge-badge {
      position: absolute;
      bottom: 8px;
      background: rgba(255, 255, 255, 0.12);
      border: 2px solid var(--accent-lavender);
      color: var(--accent-lime);
      border-radius: 999px;
      padding: 5px 13px;
      font-weight: 800;
      font-size: var(--fs-md);
    }
    .gauge-labels { display: flex; justify-content: space-between; font-size: var(--fs-xs); color: #cbd5e1; padding-top: 4px; }

    .two-col { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 16px; margin-top: 16px; }
    .onboarding-card { display: flex; flex-direction: column; align-items: flex-start; gap: 12px; }

    @media (max-width: 1120px) {
      .dash-grid { grid-template-columns: 1fr; }
      .dash-side { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); }
    }
    @media (max-width: 720px) {
      .kpi-row { grid-template-columns: 1fr; }
    }
  `]
})
export class DashboardComponent {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly recentAdmissions = signal<Admission[]>([]);
  readonly studentMap = signal<Record<number, Student>>({});
  readonly portal = signal<PortalSummary | null>(null);

  readonly paidPercent = computed(() => {
    const s = this.summary();
    if (!s) return 0;
    const total = Number(s.monthlyCollections) + Number(s.totalOutstandingFees);
    if (total <= 0) return 100;
    return Math.round((Number(s.monthlyCollections) / total) * 100);
  });

  readonly paidDashArray = computed(() => {
    const circumference = 2 * Math.PI * 52;
    const filled = (this.paidPercent() / 100) * circumference;
    return `${filled} ${circumference}`;
  });

  readonly occupancyDashArray = computed(() => {
    const arcLen = Math.PI * 80;
    const pct = Math.min(100, Math.max(0, this.summary()?.occupancyRatePercent ?? 0));
    const filled = (pct / 100) * arcLen;
    return `${filled} ${arcLen}`;
  });

  readonly comparisonBars = computed(() => {
    const s = this.summary();
    const occ = s ? Math.round(s.occupancyRatePercent) : 0;
    const avail = Math.max(10, 100 - occ);
    const paid = this.paidPercent();
    const unpaid = Math.max(10, 100 - paid);
    return [
      { label: 'Beds', primaryPct: Math.max(12, occ), secondaryPct: avail },
      { label: 'Rooms', primaryPct: s && s.totalRooms ? Math.min(100, Math.max(18, occ + 10)) : 20, secondaryPct: 35 },
      { label: 'Fees', primaryPct: Math.max(12, paid), secondaryPct: unpaid },
      { label: 'Adms', primaryPct: s ? Math.min(100, Math.max(16, s.totalActiveStudents * 12)) : 18, secondaryPct: s ? Math.min(90, Math.max(12, s.pendingAdmissions * 18)) : 12 },
      { label: 'Maint', primaryPct: Math.max(15, occ), secondaryPct: s && s.totalBeds ? Math.max(10, Math.round((s.maintenanceBeds / s.totalBeds) * 100)) : 10 },
      { label: 'Cap', primaryPct: Math.max(20, occ), secondaryPct: Math.max(14, avail) }
    ];
  });

  constructor() {
    effect(() => {
      if (this.auth.isStudentOnly()) {
        this.api.getPortalSummary().subscribe({
          next: (res) => this.portal.set(res.data),
          error: () => void 0
        });
        return;
      }

      const hid = this.auth.selectedHostelId();
      if (!hid) return;

      if (this.auth.hasPermission('REPORT:VIEW')) {
        this.api.getDashboardSummary(hid).subscribe({
          next: (res) => this.summary.set(res.data),
          error: () => void 0
        });
      }
      if (this.auth.hasPermission('ADMISSION:VIEW')) {
        this.api.listAdmissions(hid, undefined, 0, 5).subscribe({
          next: (res) => this.recentAdmissions.set(res.data?.content || []),
          error: () => void 0
        });
      }
      if (this.auth.hasPermission('STUDENT:VIEW')) {
        this.api.listStudents(hid, undefined, 0, 100).subscribe({
          next: (res) => {
            const map: Record<number, Student> = {};
            for (const st of res.data?.content || []) map[st.id] = st;
            this.studentMap.set(map);
          },
          error: () => void 0
        });
      }
    });
  }

  studentLabel(id: number): string {
    const s = this.studentMap()[id];
    return s ? `${s.firstName} ${s.lastName} (${s.studentCode})` : `Student #${id}`;
  }

  admBadge(status: string): string {
    if (status === 'CHECKED_IN' || status === 'APPROVED') return 'badge-success';
    if (status === 'PENDING' || status === 'RETURNED') return 'badge-warning';
    if (status === 'REJECTED' || status === 'CANCELLED') return 'badge-danger';
    return 'badge-neutral';
  }

  feeBadge(status: string): string {
    if (status === 'PAID') return 'badge-success';
    if (status === 'PARTIALLY_PAID') return 'badge-warning';
    if (status === 'DUE') return 'badge-danger';
    return 'badge-neutral';
  }
}
