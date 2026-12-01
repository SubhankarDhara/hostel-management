import { Component, computed, effect, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Admission, Student } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-admissions',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Admissions</h1>
        <p class="page-subtitle">Manage student admission applications and approval decisions</p>
      </div>
      @if (auth.hasPermission('ADMISSION:CREATE')) {
        <button class="btn btn-lime" type="button" (click)="openCreate()">+ New Admission</button>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    <div class="card">
      <div class="toolbar">
        <div class="chip-tabs">
          @for (tab of statusTabs; track tab) {
            <button
              type="button"
              class="chip-tab"
              [class.active]="statusFilter() === tab"
              (click)="statusFilter.set(tab)"
            >
              {{ tab === 'ALL' ? 'All' : tab }}
            </button>
          }
        </div>
      </div>

      @if (filteredAdmissions().length === 0) {
        <div class="empty-state">
          <span>No admissions match this filter.</span>
          @if (auth.hasPermission('ADMISSION:CREATE')) {
            <button class="btn btn-lime" type="button" (click)="openCreate()">+ Create Admission</button>
          }
        </div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>Admission #</th>
                <th>Student</th>
                <th>Applied Date</th>
                <th>Deposit</th>
                <th>Monthly Fee</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (a of filteredAdmissions(); track a.id) {
                <tr>
                  <td><strong>{{ a.admissionNumber }}</strong></td>
                  <td>{{ studentName(a.studentId) }}</td>
                  <td>{{ a.applicationDate }}</td>
                  <td>{{ a.securityDeposit | currency:'INR':'symbol':'1.0-0' }}</td>
                  <td>{{ a.monthlyFee | currency:'INR':'symbol':'1.0-0' }}</td>
                  <td><span class="badge" [class]="admBadge(a.status)">{{ a.status }}</span></td>
                  <td>
                    @if (auth.hasPermission('ADMISSION:APPROVE') && (a.status === 'PENDING' || a.status === 'RETURNED')) {
                      <div class="row-actions">
                        <button
                          class="icon-btn icon-btn-accent"
                          type="button"
                          (click)="decide(a.id, 'APPROVED')"
                          title="Approve Admission"
                          aria-label="Approve Admission"
                        >
                          <svg viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12" /></svg>
                        </button>
                        <button
                          class="icon-btn icon-btn-danger"
                          type="button"
                          (click)="decide(a.id, 'REJECTED')"
                          title="Reject Admission"
                          aria-label="Reject Admission"
                        >
                          <svg viewBox="0 0 24 24"><line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" /></svg>
                        </button>
                      </div>
                    } @else {
                      <span>-</span>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>

    <app-modal [open]="modalOpen()" title="Create Admission Application" (close)="modalOpen.set(false)">
      <form [formGroup]="form" (ngSubmit)="create()">
        <div class="form-grid">
          <div class="field">
            <label>Student</label>
            <select class="select" formControlName="studentId">
              <option [ngValue]="null">Select student</option>
              @for (s of students(); track s.id) {
                <option [ngValue]="s.id">{{ s.firstName }} {{ s.lastName }} ({{ s.studentCode }})</option>
              }
            </select>
          </div>
          <div class="field"><label>Admission Number</label><input class="input" formControlName="admissionNumber" placeholder="ADM-2026-001" /></div>
          <div class="field"><label>Security Deposit (₹)</label><input class="input" type="number" formControlName="securityDeposit" /></div>
          <div class="field"><label>Monthly Fee (₹)</label><input class="input" type="number" formControlName="monthlyFee" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="modalOpen.set(false)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="form.invalid">Submit Application</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .toolbar { margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; }
    .row-actions { display: flex; gap: 6px; }
  `]
})
export class AdmissionsComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly statusTabs = ['ALL', 'PENDING', 'APPROVED', 'CHECKED_IN', 'REJECTED'];
  readonly statusFilter = signal('ALL');
  readonly admissions = signal<Admission[]>([]);
  readonly students = signal<Student[]>([]);
  readonly modalOpen = signal(false);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly filteredAdmissions = computed(() => {
    const f = this.statusFilter();
    return f === 'ALL' ? this.admissions() : this.admissions().filter((a) => a.status === f);
  });

  readonly form = this.fb.group({
    studentId: [null as number | null, Validators.required],
    admissionNumber: ['', Validators.required],
    securityDeposit: [5000, [Validators.required, Validators.min(0)]],
    monthlyFee: [6000, [Validators.required, Validators.min(0)]]
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.load(hid);
    });
  }

  load(hostelId: number): void {
    this.api.listAdmissions(hostelId).subscribe({
      next: (res) => this.admissions.set(res.data?.content || []),
      error: () => void 0
    });
    if (this.auth.hasPermission('STUDENT:VIEW')) {
      this.api.listStudents(hostelId, undefined, 0, 100).subscribe({
        next: (res) => this.students.set(res.data?.content || []),
        error: () => void 0
      });
    }
  }

  studentName(id: number): string {
    const s = this.students().find((st) => st.id === id);
    return s ? `${s.firstName} ${s.lastName} (${s.studentCode})` : `Student #${id}`;
  }

  openCreate(): void {
    this.form.reset({ studentId: null, admissionNumber: '', securityDeposit: 5000, monthlyFee: 6000 });
    this.modalOpen.set(true);
  }

  create(): void {
    const hid = this.auth.selectedHostelId();
    if (!hid || this.form.invalid) return;
    this.error.set(null);
    this.message.set(null);
    this.api.createAdmission({ hostelId: hid, ...this.form.getRawValue(), agreementSigned: true }).subscribe({
      next: (res) => {
        this.message.set('Created admission ' + res.data.admissionNumber);
        this.modalOpen.set(false);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to create admission')
    });
  }

  decide(id: number, decision: string): void {
    const hid = this.auth.selectedHostelId();
    this.api.decideAdmission(id, decision).subscribe({
      next: () => {
        this.message.set('Admission marked ' + decision);
        if (hid) this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Action failed')
    });
  }

  admBadge(status: string): string {
    if (status === 'CHECKED_IN' || status === 'APPROVED') return 'badge-success';
    if (status === 'PENDING' || status === 'RETURNED') return 'badge-warning';
    if (status === 'REJECTED' || status === 'CANCELLED') return 'badge-danger';
    return 'badge-neutral';
  }
}
