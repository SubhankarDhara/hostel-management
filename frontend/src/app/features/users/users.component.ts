import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Hostel, RoleSummary, UserSummary } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Users &amp; Role Access</h1>
        <p class="page-subtitle">Create staff accounts and assign hostel-scoped roles</p>
      </div>
      @if (auth.isSuperAdmin()) {
        <button class="btn btn-lime" type="button" (click)="openCreate()">+ Create User</button>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    <div class="card mb">
      <h2 class="mb-sm">System Roles &amp; Permissions</h2>
      <div class="roles-list">
        @for (r of roles(); track r.id) {
          <div class="role-box">
            <strong>{{ r.name }} ({{ r.code }})</strong>
            <p>{{ r.description }}</p>
            <span class="perm-count">{{ r.permissions.length }} permissions granted</span>
          </div>
        }
      </div>
    </div>

    @if (auth.isSuperAdmin()) {
      <div class="card">
        <h2 class="mb-sm">All Users</h2>
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Username</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Scope</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              @for (u of users(); track u.id) {
                <tr>
                  <td>#{{ u.id }}</td>
                  <td><strong>{{ u.username }}</strong></td>
                  <td>{{ u.fullName }}</td>
                  <td>{{ u.email }}</td>
                  <td><span class="badge badge-info">{{ u.superAdmin ? 'SUPER ADMIN' : 'HOSTEL SCOPED' }}</span></td>
                  <td><span class="badge badge-success">{{ u.status }}</span></td>
                  <td>
                    <button
                      class="icon-btn"
                      type="button"
                      (click)="openEdit(u)"
                      title="Edit User"
                      aria-label="Edit User"
                    >
                      <svg viewBox="0 0 24 24"><path d="M12 20h9" /><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" /></svg>
                    </button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    }

    <app-modal [open]="modalOpen()" [title]="editingId() ? 'Edit User' : 'Create User with Hostel Role'" (close)="modalOpen.set(false)">
      <form [formGroup]="form" (ngSubmit)="saveUser()">
        <div class="form-grid">
          <div class="field"><label>Full Name</label><input class="input" formControlName="fullName" placeholder="Staff full name" /></div>
          @if (!editingId()) {
            <div class="field"><label>Username</label><input class="input" formControlName="username" placeholder="manager1" /></div>
          }
          <div class="field"><label>Email</label><input class="input" type="email" formControlName="email" placeholder="manager@hostelhub.local" /></div>
          @if (!editingId()) {
            <div class="field"><label>Password</label><input class="input" type="password" formControlName="password" placeholder="Min 6 chars" /></div>
            <div class="field">
              <label>Hostel</label>
              <select class="select" formControlName="initialHostelId">
                <option [ngValue]="null">Select hostel</option>
                @for (h of hostels(); track h.id) {
                  <option [ngValue]="h.id">{{ h.name }}</option>
                }
              </select>
            </div>
            <div class="field">
              <label>Role</label>
              <select class="select" formControlName="initialRoleCode">
                @for (r of roles(); track r.id) {
                  <option [value]="r.code">{{ r.name }} ({{ r.code }})</option>
                }
              </select>
            </div>
          } @else {
            <div class="field">
              <label>Status</label>
              <select class="select" formControlName="status">
                <option value="ACTIVE">Active</option>
                <option value="INACTIVE">Inactive</option>
              </select>
            </div>
          }
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="modalOpen.set(false)">Cancel</button>
          <button class="btn btn-lime" type="submit" [disabled]="form.invalid">{{ editingId() ? 'Update User' : 'Create User' }}</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .mb { margin-bottom: 16px; }
    .mb-sm { margin-bottom: 12px; }
    .roles-list { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; }
    .role-box { background: var(--bg-canvas); border-radius: var(--radius-md); padding: 12px; border: 1px solid var(--border-subtle); display: flex; flex-direction: column; gap: 5px; }
    .role-box p { font-size: var(--fs-xs); color: var(--text-secondary); }
    .perm-count { font-size: 11px; font-weight: 700; color: var(--accent-lavender-deep); }
  `]
})
export class UsersComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly users = signal<UserSummary[]>([]);
  readonly roles = signal<RoleSummary[]>([]);
  readonly hostels = signal<Hostel[]>([]);
  readonly modalOpen = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.group({
    fullName: ['', Validators.required],
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    initialHostelId: [null as number | null],
    initialRoleCode: ['HOSTEL_MANAGER'],
    status: ['ACTIVE']
  });

  ngOnInit(): void {
    this.api.listRoles().subscribe({ next: (res) => this.roles.set(res.data || []), error: () => void 0 });
    this.api.listHostels(0, 50).subscribe({ next: (res) => this.hostels.set(res.data?.content || []), error: () => void 0 });
    if (this.auth.isSuperAdmin()) {
      this.loadUsers();
    }
  }

  loadUsers(): void {
    this.api.listUsers(0, 50).subscribe({
      next: (res) => this.users.set(res.data?.content || []),
      error: () => void 0
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.controls.password.setValidators([Validators.required, Validators.minLength(6)]);
    this.form.controls.password.updateValueAndValidity();
    this.form.reset({
      fullName: '',
      username: '',
      email: '',
      password: '',
      initialHostelId: null,
      initialRoleCode: 'HOSTEL_MANAGER',
      status: 'ACTIVE'
    });
    this.modalOpen.set(true);
  }

  openEdit(u: UserSummary): void {
    this.editingId.set(u.id);
    this.form.controls.password.clearValidators();
    this.form.controls.password.updateValueAndValidity();
    this.form.reset({
      fullName: u.fullName,
      username: u.username,
      email: u.email,
      password: '',
      initialHostelId: null,
      initialRoleCode: 'HOSTEL_MANAGER',
      status: u.status
    });
    this.modalOpen.set(true);
  }

  saveUser(): void {
    if (this.form.invalid) return;
    this.error.set(null);
    this.message.set(null);

    const id = this.editingId();
    const raw = this.form.getRawValue();
    const obs = id
      ? this.api.updateUser(id, { fullName: raw.fullName, email: raw.email, status: raw.status })
      : this.api.createUser(raw);

    obs.subscribe({
      next: (res) => {
        this.message.set((id ? 'User updated: ' : 'User created: ') + res.data.username);
        this.modalOpen.set(false);
        this.loadUsers();
      },
      error: (err) => this.error.set(err?.error?.message || 'Failed to save user')
    });
  }
}
