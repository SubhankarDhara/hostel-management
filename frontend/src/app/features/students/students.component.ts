import { Component, effect, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Student } from '../../core/models/api.models';
import { ModalComponent } from '../../shared/components/modal/modal.component';

@Component({
  selector: 'app-students',
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, ModalComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Students</h1>
        <p class="page-subtitle">Student directory, guardian contacts, and hostel registration</p>
      </div>
      @if (auth.hasPermission('STUDENT:CREATE')) {
        <button class="btn btn-lime" type="button" (click)="openCreate()">+ Register Student</button>
      }
    </div>

    @if (message()) { <div class="alert alert-success">{{ message() }}</div> }
    @if (error()) { <div class="alert alert-error">{{ error() }}</div> }

    <div class="card">
      <div class="filter-bar">
        <input class="input filter-input" [(ngModel)]="query" placeholder="Search by name, code, or phone..." (keyup.enter)="reload()" />
        <button class="btn btn-outline" type="button" (click)="reload()">Search</button>
      </div>

      @if (students().length === 0) {
        <div class="empty-state">No students found in this hostel.</div>
      } @else {
        <div class="table-wrap">
          <table class="hh-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Code</th>
                <th>Name</th>
                <th>Gender</th>
                <th>Phone</th>
                <th>Institution</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              @for (s of students(); track s.id) {
                <tr>
                  <td>#{{ s.id }}</td>
                  <td><strong>{{ s.studentCode }}</strong></td>
                  <td>{{ s.firstName }} {{ s.lastName }}</td>
                  <td>{{ s.gender }}</td>
                  <td>{{ s.phone }}</td>
                  <td>{{ s.institutionName || '-' }}</td>
                  <td><span class="badge badge-success">{{ s.status }}</span></td>
                  <td>
                    @if (auth.hasPermission('STUDENT:EDIT')) {
                      <button
                        class="icon-btn"
                        type="button"
                        (click)="openEdit(s)"
                        title="Edit Student"
                        aria-label="Edit Student"
                      >
                        <svg viewBox="0 0 24 24"><path d="M12 20h9" /><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" /></svg>
                      </button>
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

    <app-modal [open]="modalOpen()" [title]="editingId() ? 'Edit Student' : 'Register Student'" (close)="modalOpen.set(false)">
      <form [formGroup]="form" (ngSubmit)="save()">
        <div class="form-grid">
          <div class="field">
            <label>Student Code</label>
            <input class="input" formControlName="studentCode" placeholder="STU-101" [readonly]="!!editingId()" />
          </div>
          <div class="field"><label>First Name</label><input class="input" formControlName="firstName" placeholder="First name" /></div>
          <div class="field"><label>Last Name</label><input class="input" formControlName="lastName" placeholder="Last name" /></div>
          @if (!editingId()) {
            <div class="field">
              <label>Gender</label>
              <select class="select" formControlName="gender">
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>
          }
          <div class="field"><label>Phone</label><input class="input" formControlName="phone" placeholder="Phone number" /></div>
          <div class="field"><label>Email</label><input class="input" formControlName="email" placeholder="student@example.com" /></div>
          <div class="field"><label>Institution</label><input class="input" formControlName="institutionName" placeholder="College / University" /></div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" type="button" (click)="modalOpen.set(false)">Cancel</button>
          <button class="btn btn-primary" type="submit" [disabled]="form.invalid">{{ editingId() ? 'Update Student' : 'Save Student' }}</button>
        </div>
      </form>
    </app-modal>
  `,
  styles: [`
    .filter-bar { display: flex; gap: 10px; margin-bottom: 14px; flex-wrap: wrap; align-items: center; }
    .filter-input { max-width: 320px; }
  `]
})
export class StudentsComponent {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly students = signal<Student[]>([]);
  readonly modalOpen = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  query = '';

  readonly form = this.fb.nonNullable.group({
    studentCode: ['', Validators.required],
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    gender: ['MALE' as 'MALE' | 'FEMALE' | 'OTHER', Validators.required],
    phone: ['', Validators.required],
    email: [''],
    institutionName: ['']
  });

  constructor() {
    effect(() => {
      const hid = this.auth.selectedHostelId();
      if (hid) this.load(hid);
    });
  }

  reload(): void {
    const hid = this.auth.selectedHostelId();
    if (hid) this.load(hid);
  }

  load(hostelId: number): void {
    this.api.listStudents(hostelId, this.query || undefined).subscribe({
      next: (res) => this.students.set(res.data?.content || []),
      error: (err) => this.error.set(err?.error?.message || 'Failed to load students')
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({ studentCode: '', firstName: '', lastName: '', gender: 'MALE', phone: '', email: '', institutionName: '' });
    this.modalOpen.set(true);
  }

  openEdit(s: Student): void {
    this.editingId.set(s.id);
    this.form.reset({
      studentCode: s.studentCode,
      firstName: s.firstName,
      lastName: s.lastName,
      gender: s.gender,
      phone: s.phone,
      email: s.email || '',
      institutionName: s.institutionName || ''
    });
    this.modalOpen.set(true);
  }

  save(): void {
    const hid = this.auth.selectedHostelId();
    if (!hid || this.form.invalid) return;
    this.error.set(null);
    this.message.set(null);

    const id = this.editingId();
    const raw = this.form.getRawValue();
    const obs = id
      ? this.api.updateStudent(id, {
          firstName: raw.firstName,
          lastName: raw.lastName,
          phone: raw.phone,
          email: raw.email || undefined,
          institutionName: raw.institutionName || undefined
        })
      : this.api.createStudent({ hostelId: hid, ...raw });

    obs.subscribe({
      next: (res) => {
        this.message.set((id ? 'Updated student ' : 'Registered student ') + res.data.studentCode);
        this.modalOpen.set(false);
        this.load(hid);
      },
      error: (err) => this.error.set(err?.error?.message || 'Could not save student')
    });
  }
}
