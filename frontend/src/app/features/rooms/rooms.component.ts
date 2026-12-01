import { Component, effect, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Building, Floor, Room } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-rooms',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Buildings, Floors, Rooms &amp; Beds</h1>
        <p class="page-subtitle">Configure hostel structure and manage bed-level inventory</p>
      </div>
      @if (auth.selectedHostelId()) {
        <div class="page-header-actions">
          @if (auth.hasPermission('BUILDING:CREATE')) {
            <button class="btn btn-outline" type="button" (click)="activeModal.set('building')">+ Building</button>
            <button class="btn btn-outline" type="button" (click)="activeModal.set('floor')">+ Floor</button>
          }
          @if (auth.hasPermission('ROOM:CREATE')) {
            <button class="btn btn-lime" type="button" (click)="activeModal.set('room')">+ Room &amp; Beds</button>
          }
        </div>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    @if (!auth.selectedHostelId()) {
      <div class="card empty-state">Select a hostel first from the top switcher.</div>
    } @else {
      <div class="card">
        <h2 class="mb-sm">Rooms &amp; Bed Inventory</h2>
        @if (rooms().length === 0) {
          <div class="empty-state">No rooms configured in this hostel yet. Use the buttons above to add a building, floor, and room.</div>
        } @else {
          <div class="table-wrap">
            <table class="hh-table">
              <thead>
                <tr>
                  <th>Room</th>
                  <th>Type</th>
                  <th>Capacity</th>
                  <th>Monthly Rent</th>
                  <th>Status</th>
                  <th>Beds</th>
                </tr>
              </thead>
              <tbody>
                @for (r of rooms(); track r.id) {
                  <tr>
                    <td><strong>{{ r.roomNumber }}</strong></td>
                    <td>{{ r.roomType }}</td>
                    <td>{{ r.capacity }}</td>
                    <td>{{ r.monthlyRent | currency:'INR':'symbol':'1.0-0' }}</td>
                    <td><span class="badge" [class]="statusBadge(r.status)">{{ r.status }}</span></td>
                    <td>
                      <div class="beds-wrap">
                        @for (b of r.beds; track b.id) {
                          <span class="bed-chip" [class]="b.status.toLowerCase()">
                            {{ b.bedCode }} ({{ b.status }})
                            @if (auth.hasPermission('ROOM:EDIT') && b.status !== 'OCCUPIED') {
                              <button
                                type="button"
                                class="mini-btn"
                                (click)="toggleMaintenance(b.id, b.status)"
                                title="Toggle Maintenance"
                                aria-label="Toggle Maintenance"
                              >
                                <svg viewBox="0 0 24 24" class="mini-svg"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76Z" /></svg>
                              </button>
                            }
                          </span>
                        }
                      </div>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </div>
    }

    <app-modal [open]="activeModal() === 'building'" title="Add Building" (close)="activeModal.set(null)">
      <form [formGroup]="buildingForm" (ngSubmit)="createBuilding()">
        <div class="form-grid">
          <div class="field"><label>Code</label><input class="input" formControlName="code" placeholder="BLK-A" /></div>
          <div class="field"><label>Name</label><input class="input" formControlName="name" placeholder="Block A" /></div>
          <div class="field"><label>Floors</label><input class="input" type="number" formControlName="totalFloors" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="buildingForm.invalid">Save Building</button>
        </div>
      </form>
    </app-modal>

    <app-modal [open]="activeModal() === 'floor'" title="Add Floor" (close)="activeModal.set(null)">
      <form [formGroup]="floorForm" (ngSubmit)="createFloor()">
        <div class="form-grid">
          <div class="field">
            <label>Building</label>
            <select class="select" formControlName="buildingId">
              <option [ngValue]="null">Select building</option>
              @for (b of buildings(); track b.id) {
                <option [ngValue]="b.id">{{ b.name }}</option>
              }
            </select>
          </div>
          <div class="field"><label>Floor #</label><input class="input" type="number" formControlName="floorNumber" /></div>
          <div class="field"><label>Floor Name</label><input class="input" formControlName="name" placeholder="1st Floor" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="floorForm.invalid">Save Floor</button>
        </div>
      </form>
    </app-modal>

    <app-modal [open]="activeModal() === 'room'" title="Add Room &amp; Beds" (close)="activeModal.set(null)">
      <form [formGroup]="roomForm" (ngSubmit)="createRoom()">
        <div class="form-grid">
          <div class="field">
            <label>Building</label>
            <select class="select" formControlName="buildingId" (change)="onRoomBuildingChange()">
              <option [ngValue]="null">Select building</option>
              @for (b of buildings(); track b.id) {
                <option [ngValue]="b.id">{{ b.name }}</option>
              }
            </select>
          </div>
          <div class="field">
            <label>Floor</label>
            <select class="select" formControlName="floorId">
              <option [ngValue]="null">Select floor</option>
              @for (f of floors(); track f.id) {
                <option [ngValue]="f.id">{{ f.name }} (#{{ f.floorNumber }})</option>
              }
            </select>
          </div>
          <div class="field"><label>Room No</label><input class="input" formControlName="roomNumber" placeholder="101" /></div>
          <div class="field">
            <label>Type</label>
            <select class="select" formControlName="roomType">
              <option value="SINGLE">Single</option>
              <option value="DOUBLE">Double</option>
              <option value="TRIPLE">Triple</option>
              <option value="DORMITORY">Dormitory</option>
            </select>
          </div>
          <div class="field"><label>Capacity (Beds)</label><input class="input" type="number" formControlName="capacity" /></div>
          <div class="field"><label>Monthly Rent (₹)</label><input class="input" type="number" formControlName="monthlyRent" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="activeModal.set(null)">Cancel</button>
          <button class="btn btn-lime" type="submit" [disabled]="roomForm.invalid">Create Room &amp; Beds</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .mb-sm { margin-bottom: 12px; }
    .beds-wrap { display: flex; flex-wrap: wrap; gap: 6px; }
    .bed-chip { display: inline-flex; align-items: center; gap: 5px; padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: 600; background: var(--bg-muted); }
    .bed-chip.available { background: var(--status-success-bg); color: var(--status-success-fg); }
    .bed-chip.occupied { background: var(--accent-lavender); color: var(--text-primary); }
    .bed-chip.maintenance { background: var(--status-warning-bg); color: var(--status-warning-fg); }
    .mini-btn { border: none; background: transparent; cursor: pointer; padding: 2px; display: inline-flex; align-items: center; color: inherit; }
    .mini-svg { width: 12px; height: 12px; stroke: currentColor; fill: none; stroke-width: 2; stroke-linecap: round; stroke-linejoin: round; }
  `]
})
export class RoomsComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly buildings = signal<Building[]>([]);
  readonly floors = signal<Floor[]>([]);
  readonly rooms = signal<Room[]>([]);
  readonly activeModal = signal<'building' | 'floor' | 'room' | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly buildingForm = this.fb.nonNullable.group({
    code: ['', Validators.required],
    name: ['', Validators.required],
    totalFloors: [1, [Validators.required, Validators.min(1)]]
  });

  readonly floorForm = this.fb.group({
    buildingId: [null as number | null, Validators.required],
    floorNumber: [1, Validators.required],
    name: ['', Validators.required]
  });

  readonly roomForm = this.fb.group({
    buildingId: [null as number | null, Validators.required],
    floorId: [null as number | null, Validators.required],
    roomNumber: ['', Validators.required],
    roomType: ['DOUBLE', Validators.required],
    capacity: [2, [Validators.required, Validators.min(1)]],
    monthlyRent: [6000, [Validators.required, Validators.min(0)]]
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.loadAll(hid);
    });
  }

  loadAll(hostelId: number): void {
    this.api.listBuildings(hostelId).subscribe({
      next: (res) => {
        const b = res.data || [];
        this.buildings.set(b);
        if (b.length > 0) {
          this.loadFloors(hostelId, b[0].id);
        } else {
          this.floors.set([]);
        }
      },
      error: () => void 0
    });
    this.api.listRooms(hostelId, 0, 50).subscribe({
      next: (res) => this.rooms.set(res.data?.content || []),
      error: () => void 0
    });
  }

  loadFloors(hostelId: number, buildingId: number): void {
    this.api.listFloors(hostelId, buildingId).subscribe({
      next: (res) => this.floors.set(res.data || []),
      error: () => void 0
    });
  }

  onRoomBuildingChange(): void {
    const hid = this.auth.selectedHostelId();
    const bid = this.roomForm.controls.buildingId.value;
    if (hid && bid) {
      this.loadFloors(hid, bid);
    }
  }

  createBuilding(): void {
    const hid = this.auth.selectedHostelId();
    if (!hid || this.buildingForm.invalid) return;
    this.clearFeedback();
    this.api.createBuilding({ hostelId: hid, ...this.buildingForm.getRawValue() }).subscribe({
      next: () => {
        this.message.set('Building created');
        this.buildingForm.reset({ code: '', name: '', totalFloors: 1 });
        this.activeModal.set(null);
        this.loadAll(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to create building')
    });
  }

  createFloor(): void {
    const hid = this.auth.selectedHostelId();
    const v = this.floorForm.getRawValue();
    if (!hid || !v.buildingId || this.floorForm.invalid) return;
    this.clearFeedback();
    this.api.createFloor({
      hostelId: hid,
      buildingId: v.buildingId,
      floorNumber: v.floorNumber ?? 1,
      name: v.name || ''
    }).subscribe({
      next: () => {
        this.message.set('Floor created');
        this.activeModal.set(null);
        this.loadFloors(hid, v.buildingId!);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to create floor')
    });
  }

  createRoom(): void {
    const hid = this.auth.selectedHostelId();
    const v = this.roomForm.getRawValue();
    if (!hid || !v.buildingId || !v.floorId || this.roomForm.invalid) return;
    this.clearFeedback();
    this.api.createRoom({
      hostelId: hid,
      buildingId: v.buildingId,
      floorId: v.floorId,
      roomNumber: v.roomNumber || '',
      roomType: v.roomType || 'DOUBLE',
      capacity: v.capacity ?? 2,
      monthlyRent: v.monthlyRent ?? 0,
      acAvailable: false,
      attachedBath: true,
      autoCreateBeds: true
    }).subscribe({
      next: () => {
        this.message.set('Room and beds created');
        this.roomForm.patchValue({ roomNumber: '' });
        this.activeModal.set(null);
        this.loadAll(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to create room')
    });
  }

  toggleMaintenance(bedId: number, currentStatus: string): void {
    const next = currentStatus === 'MAINTENANCE' ? 'AVAILABLE' : 'MAINTENANCE';
    this.api.updateBedStatus(bedId, next).subscribe({
      next: () => {
        const hid = this.auth.selectedHostelId();
        if (hid) this.loadAll(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Cannot update bed status')
    });
  }

  statusBadge(status: string): string {
    if (status === 'AVAILABLE') return 'badge-success';
    if (status === 'OCCUPIED') return 'badge-info';
    if (status === 'MAINTENANCE') return 'badge-warning';
    return 'badge-neutral';
  }

  private clearFeedback(): void {
    this.message.set(null);
    this.error.set(null);
  }
}
