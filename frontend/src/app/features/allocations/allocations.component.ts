import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Admission, Bed, Room, RoomAllocation, Student } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-allocations',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Room &amp; Bed Allocations</h1>
        <p class="page-subtitle">Allocate available beds to approved admissions, transfer rooms, or check out</p>
      </div>
      @if (auth.hasPermission('ALLOCATION:CREATE')) {
        <button class="btn btn-lime" type="button" (click)="openAllocate()">+ Allocate Bed</button>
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

      @if (filteredAllocations().length === 0) {
        <div class="empty-state">
          <span>No bed allocations match this filter.</span>
          @if (auth.hasPermission('ALLOCATION:CREATE')) {
            <button class="btn btn-lime" type="button" (click)="openAllocate()">+ Allocate First Bed</button>
          }
        </div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Room / Bed</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (al of filteredAllocations(); track al.id) {
                <tr>
                  <td><strong>{{ studentName(al.studentId) }}</strong></td>
                  <td>{{ bedLabel(al.roomId, al.bedId) }}</td>
                  <td>{{ al.startDate }}</td>
                  <td>{{ al.endDate || '-' }}</td>
                  <td><span class="badge" [class]="al.status === 'ACTIVE' ? 'badge-success' : 'badge-neutral'">{{ al.status }}</span></td>
                  <td>
                    @if (auth.hasPermission('ALLOCATION:EDIT') && al.status === 'ACTIVE') {
                      <div class="row-actions">
                        <button
                          class="icon-btn"
                          type="button"
                          (click)="openTransfer(al)"
                          title="Transfer Bed"
                          aria-label="Transfer Bed"
                        >
                          <svg viewBox="0 0 24 24"><polyline points="17 1 21 5 17 9" /><path d="M3 11V9a4 4 0 0 1 4-4h14" /><polyline points="7 23 3 19 7 15" /><path d="M21 13v2a4 4 0 0 1-4 4H3" /></svg>
                        </button>
                        <button
                          class="icon-btn icon-btn-danger"
                          type="button"
                          (click)="checkout(al.id)"
                          title="Check Out"
                          aria-label="Check Out"
                        >
                          <svg viewBox="0 0 24 24"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><polyline points="16 17 21 12 16 7" /><line x1="21" y1="12" x2="9" y2="12" /></svg>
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

    <app-modal [open]="activeModal() === 'allocate'" title="Allocate Bed &amp; Check-In" (close)="activeModal.set(null)">
      <form [formGroup]="form" (ngSubmit)="allocate()">
        <div class="form-grid">
          <div class="field">
            <label>Approved Admission</label>
            <select class="select" formControlName="admissionId">
              <option [ngValue]="null">Select admission</option>
              @for (a of approvedAdmissions(); track a.id) {
                <option [ngValue]="a.id">{{ a.admissionNumber }} — {{ studentName(a.studentId) }}</option>
              }
            </select>
          </div>
          <div class="field">
            <label>Available Bed</label>
            <select class="select" formControlName="bedId">
              <option [ngValue]="null">Select available bed</option>
              @for (b of availableBeds(); track b.id) {
                <option [ngValue]="b.id">{{ b.bedCode }} (Room {{ b.roomNumber }})</option>
              }
            </select>
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-lime" type="submit" [disabled]="form.invalid">Allocate &amp; Check In</button>
        </div>
      </form>
    </app-modal>

    <app-modal [open]="activeModal() === 'transfer'" title="Transfer Bed" (close)="activeModal.set(null)">
      <form [formGroup]="transferForm" (ngSubmit)="submitTransfer()">
        <div class="form-grid">
          <div class="field">
            <label>New Available Bed</label>
            <select class="select" formControlName="newBedId">
              <option [ngValue]="null">Select new bed</option>
              @for (b of availableBeds(); track b.id) {
                <option [ngValue]="b.id">{{ b.bedCode }} (Room {{ b.roomNumber }})</option>
              }
            </select>
          </div>
          <div class="field">
            <label>Reason</label>
            <input class="input" formControlName="reason" placeholder="Room transfer reason" />
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="transferForm.invalid">Confirm Transfer</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .toolbar { margin-bottom: 12px; }
    .row-actions { display: flex; gap: 6px; }
  `]
})
export class AllocationsComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly statusTabs = ['ALL', 'ACTIVE', 'TRANSFERRED', 'CLOSED'];
  readonly statusFilter = signal('ALL');
  readonly allocations = signal<RoomAllocation[]>([]);
  readonly approvedAdmissions = signal<Admission[]>([]);
  readonly availableBeds = signal<Bed[]>([]);
  readonly students = signal<Student[]>([]);
  readonly rooms = signal<Room[]>([]);
  readonly activeModal = signal<'allocate' | 'transfer' | null>(null);
  readonly transferTargetId = signal<number | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly filteredAllocations = computed(() => {
    const f = this.statusFilter();
    return f === 'ALL' ? this.allocations() : this.allocations().filter((a) => a.status === f);
  });

  readonly form = this.fb.group({
    admissionId: [null as number | null, Validators.required],
    bedId: [null as number | null, Validators.required]
  });

  readonly transferForm = this.fb.group({
    newBedId: [null as number | null, Validators.required],
    reason: ['']
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.load(hid);
    });
  }

  load(hostelId: number): void {
    this.api.listAllocations(hostelId).subscribe({
      next: (res) => this.allocations.set(res.data?.content || []),
      error: () => void 0
    });
    if (this.auth.hasPermission('ADMISSION:VIEW')) {
      this.api.listAdmissions(hostelId, 'APPROVED', 0, 100).subscribe({
        next: (res) => this.approvedAdmissions.set(res.data?.content || []),
        error: () => void 0
      });
    }
    if (this.auth.hasPermission('ROOM:VIEW')) {
      this.api.findAvailableBeds(hostelId).subscribe({
        next: (res) => this.availableBeds.set(res.data || []),
        error: () => void 0
      });
      this.api.listRooms(hostelId, 0, 100).subscribe({
        next: (res) => this.rooms.set(res.data?.content || []),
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
    return s ? `${s.firstName} ${s.lastName} (${s.studentCode})` : `Student #${id}`;
  }

  bedLabel(roomId: number, bedId: number): string {
    const room = this.rooms().find((r) => r.id === roomId);
    const bed = room?.beds.find((b) => b.id === bedId);
    if (room && bed) return `Room ${room.roomNumber} / ${bed.bedCode}`;
    if (room) return `Room ${room.roomNumber} / Bed #${bedId}`;
    return `Room #${roomId} / Bed #${bedId}`;
  }

  openAllocate(): void {
    this.form.reset();
    this.activeModal.set('allocate');
  }

  openTransfer(al: RoomAllocation): void {
    this.transferTargetId.set(al.id);
    this.transferForm.reset({ newBedId: null, reason: '' });
    this.activeModal.set('transfer');
  }

  allocate(): void {
    const hid = this.auth.selectedHostelId();
    const v = this.form.getRawValue();
    if (!hid || !v.admissionId || !v.bedId) return;
    this.error.set(null);
    this.message.set(null);
    this.api.allocateBed({ hostelId: hid, admissionId: v.admissionId, bedId: v.bedId, checkInNow: true }).subscribe({
      next: () => {
        this.message.set('Bed allocated and student checked in');
        this.activeModal.set(null);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Allocation failed')
    });
  }

  submitTransfer(): void {
    const hid = this.auth.selectedHostelId();
    const id = this.transferTargetId();
    const v = this.transferForm.getRawValue();
    if (!id || !v.newBedId) return;
    this.error.set(null);
    this.api.transferBed(id, { newBedId: v.newBedId, reason: v.reason || undefined }).subscribe({
      next: () => {
        this.message.set('Bed transferred successfully');
        this.activeModal.set(null);
        if (hid) this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Transfer failed')
    });
  }

  checkout(allocationId: number): void {
    const hid = this.auth.selectedHostelId();
    this.api.checkoutAllocation(allocationId, 'Checked out from UI').subscribe({
      next: () => {
        this.message.set('Student checked out and bed released');
        if (hid) this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Checkout failed')
    });
  }
}
