import { Component, effect, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { PaymentRecord, Student, StudentFee } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-payments',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Payments &amp; Receipts</h1>
        <p class="page-subtitle">Post full or partial payments and issue payment receipts</p>
      </div>
      @if (auth.hasPermission('PAYMENT:CREATE')) {
        <button class="btn btn-lime" type="button" (click)="openRecord()">+ Record Payment</button>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    <div class="card">
      <h2 class="mb-sm">Payment History</h2>
      @if (payments().length === 0) {
        <div class="empty-state">
          <span>No payments posted yet.</span>
          @if (auth.hasPermission('PAYMENT:CREATE')) {
            <button class="btn btn-lime" type="button" (click)="openRecord()">+ Record First Payment</button>
          }
        </div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>Receipt #</th>
                <th>Student</th>
                <th>Fee ID</th>
                <th>Method</th>
                <th>Reference</th>
                <th>Date</th>
                <th>Amount</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              @for (p of payments(); track p.id) {
                <tr>
                  <td><strong>{{ p.receiptNumber }}</strong></td>
                  <td>{{ studentName(p.studentId) }}</td>
                  <td>#{{ p.studentFeeId }}</td>
                  <td>{{ p.paymentMethod }}</td>
                  <td>{{ p.transactionReference || '-' }}</td>
                  <td>{{ p.paymentDate | date:'mediumDate' }}</td>
                  <td><strong>{{ p.amount | currency:'INR':'symbol':'1.0-0' }}</strong></td>
                  <td><span class="badge badge-success">{{ p.status }}</span></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>

    <app-modal [open]="modalOpen()" title="Record Payment" (close)="modalOpen.set(false)">
      <form [formGroup]="form" (ngSubmit)="record()">
        <div class="form-grid">
          <div class="field">
            <label>Due Invoice</label>
            <select class="select" formControlName="studentFeeId">
              <option [ngValue]="null">Select due invoice</option>
              @for (f of dueFees(); track f.id) {
                <option [ngValue]="f.id">{{ f.invoiceNumber }} — {{ studentName(f.studentId) }} (Bal ₹{{ f.balanceAmount }})</option>
              }
            </select>
          </div>
          <div class="field"><label>Amount (₹)</label><input class="input" type="number" formControlName="amount" /></div>
          <div class="field">
            <label>Payment Method</label>
            <select class="select" formControlName="paymentMethod">
              <option value="UPI">UPI</option>
              <option value="CASH">Cash</option>
              <option value="CARD">Card</option>
              <option value="BANK_TRANSFER">Bank Transfer</option>
              <option value="ONLINE">Online</option>
            </select>
          </div>
          <div class="field"><label>Reference</label><input class="input" formControlName="transactionReference" placeholder="UTR / Ref #" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="modalOpen.set(false)">Cancel</button>
          <button class="btn btn-lime" type="submit" [disabled]="form.invalid">Post Payment</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .mb-sm { margin-bottom: 12px; }
  `]
})
export class PaymentsComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly payments = signal<PaymentRecord[]>([]);
  readonly dueFees = signal<StudentFee[]>([]);
  readonly students = signal<Student[]>([]);
  readonly modalOpen = signal(false);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    studentFeeId: [null as number | null, Validators.required],
    amount: [1000, [Validators.required, Validators.min(1)]],
    paymentMethod: ['UPI', Validators.required],
    transactionReference: ['']
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.load(hid);
    });
  }

  load(hostelId: number): void {
    this.api.listPayments(hostelId).subscribe({
      next: (res) => this.payments.set(res.data?.content || []),
      error: () => void 0
    });
    if (this.auth.hasPermission('FEE:VIEW')) {
      this.api.listStudentFees(hostelId).subscribe({
        next: (res) =>
          this.dueFees.set((res.data?.content || []).filter((f) => f.status === 'DUE' || f.status === 'PARTIALLY_PAID')),
        error: () => void 0
      });
    }
    if (this.auth.hasPermission('STUDENT:VIEW')) {
      this.api.listStudents(hostelId, undefined, 0, 100).subscribe({
        next: (res) => this.students.set(res.data?.content || []),
        error: () => void 0
      });
    }
  }

  studentName(id: number): string {
    const s = this.students().find((st) => st.id === id);
    return s ? `${s.firstName} ${s.lastName}` : `Student #${id}`;
  }

  openRecord(): void {
    this.form.reset({ studentFeeId: null, amount: 1000, paymentMethod: 'UPI', transactionReference: '' });
    this.modalOpen.set(true);
  }

  record(): void {
    const hid = this.auth.selectedHostelId();
    const v = this.form.getRawValue();
    if (!hid || !v.studentFeeId || !v.amount) return;
    this.error.set(null);
    this.message.set(null);
    this.api.recordPayment({
      hostelId: hid,
      studentFeeId: v.studentFeeId,
      amount: v.amount,
      paymentMethod: v.paymentMethod || 'UPI',
      transactionReference: v.transactionReference || undefined
    }).subscribe({
      next: (res) => {
        this.message.set('Payment posted: ' + res.data.receiptNumber);
        this.modalOpen.set(false);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Payment failed')
    });
  }
}
