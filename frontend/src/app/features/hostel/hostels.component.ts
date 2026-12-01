import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Hostel } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-hostels',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Hostel Branches</h1>
        <p class="page-subtitle">Manage boys', girls', and co-ed hostel branches across your organization</p>
      </div>
      @if (auth.isSuperAdmin()) {
        <button class="btn btn-lime" type="button" (click)="openCreate()">+ New Hostel</button>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    <div class="card">
      @if (hostels().length === 0) {
        <div class="empty-state">No hostels found.</div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Type</th>
                <th>City</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (h of hostels(); track h.id) {
                <tr>
                  <td><strong>{{ h.code }}</strong></td>
                  <td>{{ h.name }}</td>
                  <td><span class="badge badge-info">{{ h.hostelType }}</span></td>
                  <td>{{ h.city || '-' }}</td>
                  <td>{{ h.phone || '-' }}</td>
                  <td><span class="badge badge-success">{{ h.status }}</span></td>
                  <td>
                    <div class="row-actions">
                      <button
                        type="button"
                        class="icon-btn"
                        [class.icon-btn-accent]="auth.selectedHostelId() === h.id"
                        (click)="auth.setSelectedHostelId(h.id)"
                        [title]="auth.selectedHostelId() === h.id ? 'Selected Hostel' : 'Select Hostel'"
                        [attr.aria-label]="auth.selectedHostelId() === h.id ? 'Selected Hostel' : 'Select Hostel'"
                      >
                        <svg viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12" /></svg>
                      </button>
                      @if (auth.hasPermission('HOSTEL:EDIT')) {
                        <button
                          type="button"
                          class="icon-btn"
                          (click)="openEdit(h)"
                          title="Edit Hostel"
                          aria-label="Edit Hostel"
                        >
                          <svg viewBox="0 0 24 24"><path d="M12 20h9" /><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" /></svg>
                        </button>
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

    <app-modal [open]="modalOpen()" [title]="editingId() ? 'Edit Hostel Branch' : 'Create Hostel Branch'" (close)="closeModal()">
      <form [formGroup]="form" (ngSubmit)="save()">
        <div class="form-grid">
          <div class="field">
            <label>Hostel Code</label>
            <input class="input" formControlName="code" placeholder="e.g. BH-01" [readonly]="!!editingId()" />
          </div>
          <div class="field">
            <label>Hostel Name</label>
            <input class="input" formControlName="name" placeholder="e.g. North Boys Hostel" />
          </div>
          <div class="field">
            <label>Hostel Type</label>
            <select class="select" formControlName="hostelType">
              <option value="BOYS">Boys Hostel</option>
              <option value="GIRLS">Girls Hostel</option>
              <option value="CO_ED">Co-Ed Hostel</option>
            </select>
          </div>
          <div class="field">
            <label>City</label>
            <input class="input" formControlName="city" placeholder="City" />
          </div>
          <div class="field">
            <label>Phone</label>
            <input class="input" formControlName="phone" placeholder="Contact phone" />
          </div>
          <div class="field">
            <label>Email</label>
            <input class="input" formControlName="email" placeholder="branch@hostelhub.local" />
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="closeModal()">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="form.invalid">{{ editingId() ? 'Update Hostel' : 'Save Hostel' }}</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .row-actions { display: flex; gap: 6px; align-items: center; }
  `]
})
export class HostelsComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly hostels = signal<Hostel[]>([]);
  readonly modalOpen = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    code: ['', Validators.required],
    name: ['', Validators.required],
    hostelType: ['BOYS' as 'BOYS' | 'GIRLS' | 'CO_ED', Validators.required],
    city: [''],
    phone: [''],
    email: ['']
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.listHostels(0, 50).subscribe({
      next: (res) => this.hostels.set(res.data?.content || []),
      error: (err) => this.error.set(err?.error?.message || 'Failed to load hostels')
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({ code: '', name: '', hostelType: 'BOYS', city: '', phone: '', email: '' });
    this.modalOpen.set(true);
  }

  openEdit(h: Hostel): void {
    this.editingId.set(h.id);
    this.form.reset({
      code: h.code,
      name: h.name,
      hostelType: h.hostelType,
      city: h.city || '',
      phone: h.phone || '',
      email: h.email || ''
    });
    this.modalOpen.set(true);
  }

  closeModal(): void {
    this.modalOpen.set(false);
  }

  save(): void {
    if (this.form.invalid) return;
    this.error.set(null);
    this.message.set(null);

    const id = this.editingId();
    const raw = this.form.getRawValue();
    const obs = id ? this.api.updateHostel(id, raw) : this.api.createHostel(raw);

    obs.subscribe({
      next: (res) => {
        this.message.set((id ? 'Hostel updated: ' : 'Hostel created: ') + res.data.name);
        this.modalOpen.set(false);
        if (!id) this.auth.setSelectedHostelId(res.data.id);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.message || 'Could not save hostel')
    });
  }
}
