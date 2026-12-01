import { Component, computed, effect, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { FeeType, Student, StudentFee } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-fees',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Fees &amp; Dues</h1>
        <p class="page-subtitle">Configure fee types, generate monthly rent invoices, and track student balances</p>
      </div>
      @if (auth.hasPermission('FEE:CREATE')) {
        <div class="page-header-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set('feeType')">+ Fee Type</button>
          <button class="btn btn-lime" type="button" (click)="activeModal.set('invoice')">+ Issue Invoice</button>
        </div>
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

      @if (filteredFees().length === 0) {
        <div class="empty-state">
          <span>No student fee invoices match this filter.</span>
          @if (auth.hasPermission('FEE:CREATE')) {
            <button class="btn btn-lime" type="button" (click)="activeModal.set('invoice')">+ Issue First Invoice</button>
          }
        </div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>Invoice</th>
                <th>Student</th>
                <th>Due Date</th>
                <th>Net</th>
                <th>Paid</th>
                <th>Balance</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              @for (f of filteredFees(); track f.id) {
                <tr>
                  <td><strong>{{ f.invoiceNumber }}</strong></td>
                  <td>{{ studentName(f.studentId) }}</td>
                  <td>{{ f.dueDate }}</td>
                  <td>{{ f.netAmount | currency:'INR':'symbol':'1.0-0' }}</td>
                  <td>{{ f.paidAmount | currency:'INR':'symbol':'1.0-0' }}</td>
                  <td><strong>{{ f.balanceAmount | currency:'INR':'symbol':'1.0-0' }}</strong></td>
                  <td><span class="badge" [class]="feeBadge(f.status)">{{ f.status }}</span></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>

    <app-modal [open]="activeModal() === 'feeType'" title="Create Fee Type" (close)="activeModal.set(null)">
      <form [formGroup]="feeTypeForm" (ngSubmit)="createFeeType()">
        <div class="form-grid">
          <div class="field"><label>Code</label><input class="input" formControlName="code" placeholder="RENT" /></div>
          <div class="field"><label>Name</label><input class="input" formControlName="name" placeholder="Monthly Room Rent" /></div>
          <div class="field">
            <label>Category</label>
            <select class="select" formControlName="category">
              <option value="RENT">Rent</option>
              <option value="MESS">Mess</option>
              <option value="SECURITY_DEPOSIT">Security Deposit</option>
              <option value="ADMISSION">Admission</option>
              <option value="UTILITY">Utility</option>
            </select>
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="feeTypeForm.invalid">Add Fee Type</button>
        </div>
      </form>
    </app-modal>

    <app-modal [open]="activeModal() === 'invoice'" title="Issue Student Fee Invoice" (close)="activeModal.set(null)">
      <form [formGroup]="invoiceForm" (ngSubmit)="createInvoice()">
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
          <div class="field">
            <label>Fee Type</label>
            <select class="select" formControlName="feeTypeId">
              <option [ngValue]="null">Select fee type</option>
              @for (ft of feeTypes(); track ft.id) {
                <option [ngValue]="ft.id">{{ ft.name }}</option>
              }
            </select>
          </div>
          <div class="field"><label>Amount (₹)</label><input class="input" type="number" formControlName="baseAmount" /></div>
          <div class="field"><label>Due Date</label><input class="input" type="date" formControlName="dueDate" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-lime" type="submit" [disabled]="invoiceForm.invalid">Issue Invoice</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .toolbar { margin-bottom: 12px; }
  `]
})
export class FeesComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly statusTabs = ['ALL', 'DUE', 'PARTIALLY_PAID', 'PAID'];
  readonly statusFilter = signal('ALL');
  readonly feeTypes = signal<FeeType[]>([]);
  readonly fees = signal<StudentFee[]>([]);
  readonly students = signal<Student[]>([]);
  readonly activeModal = signal<'feeType' | 'invoice' | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly filteredFees = computed(() => {
    const f = this.statusFilter();
    return f === 'ALL' ? this.fees() : this.fees().filter((x) => x.status === f);
  });

  readonly feeTypeForm = this.fb.nonNullable.group({
    code: ['', Validators.required],
    name: ['', Validators.required],
    category: ['RENT', Validators.required]
  });

  readonly invoiceForm = this.fb.group({
    studentId: [null as number | null, Validators.required],
    feeTypeId: [null as number | null, Validators.required],
    baseAmount: [6000, [Validators.required, Validators.min(1)]],
    dueDate: [new Date().toISOString().slice(0, 10), Validators.required]
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.load(hid);
    });
  }

  load(hostelId: number): void {
    this.api.listFeeTypes(hostelId).subscribe({
      next: (res) => this.feeTypes.set(res.data || []),
      error: () => void 0
    });
    this.api.listStudentFees(hostelId).subscribe({
      next: (res) => this.fees.set(res.data?.content || []),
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

  createFeeType(): void {
    const hid = this.auth.selectedHostelId();
    if (!hid || this.feeTypeForm.invalid) return;
    this.error.set(null);
    this.api.createFeeType({ hostelId: hid, ...this.feeTypeForm.getRawValue() }).subscribe({
      next: () => {
        this.message.set('Fee type created');
        this.feeTypeForm.reset({ code: '', name: '', category: 'RENT' });
        this.activeModal.set(null);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to create fee type')
    });
  }

  createInvoice(): void {
    const hid = this.auth.selectedHostelId();
    if (!hid || this.invoiceForm.invalid) return;
    this.error.set(null);
    this.api.createStudentFee({ hostelId: hid, ...this.invoiceForm.getRawValue() }).subscribe({
      next: (res) => {
        this.message.set('Invoice issued: ' + res.data.invoiceNumber);
        this.activeModal.set(null);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to issue invoice')
    });
  }

  feeBadge(status: string): string {
    if (status === 'PAID') return 'badge-success';
    if (status === 'PARTIALLY_PAID') return 'badge-warning';
    if (status === 'DUE') return 'badge-danger';
    return 'badge-neutral';
  }
}
