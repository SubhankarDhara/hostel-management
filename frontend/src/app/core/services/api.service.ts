import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Admission,
  ApiResponse,
  Bed,
  Building,
  DashboardSummary,
  FeeType,
  Floor,
  Hostel,
  PageResponse,
  PaymentRecord,
  PortalSummary,
  RoleSummary,
  Room,
  RoomAllocation,
  Student,
  StudentFee,
  UserSummary
} from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  // Hostels
  listHostels(page = 0, size = 50): Observable<ApiResponse<PageResponse<Hostel>>> {
    return this.http.get<ApiResponse<PageResponse<Hostel>>>(`${this.base}/hostels`, {
      params: { page, size }
    });
  }

  createHostel(payload: Partial<Hostel>): Observable<ApiResponse<Hostel>> {
    return this.http.post<ApiResponse<Hostel>>(`${this.base}/hostels`, payload);
  }

  updateHostel(id: number, payload: Partial<Hostel>): Observable<ApiResponse<Hostel>> {
    return this.http.put<ApiResponse<Hostel>>(`${this.base}/hostels/${id}`, payload);
  }

  // Buildings & Floors
  listBuildings(hostelId: number): Observable<ApiResponse<Building[]>> {
    return this.http.get<ApiResponse<Building[]>>(`${this.base}/buildings`, { params: { hostelId } });
  }

  createBuilding(payload: { hostelId: number; code: string; name: string; totalFloors: number; description?: string }): Observable<ApiResponse<Building>> {
    return this.http.post<ApiResponse<Building>>(`${this.base}/buildings`, payload);
  }

  listFloors(hostelId: number, buildingId: number): Observable<ApiResponse<Floor[]>> {
    return this.http.get<ApiResponse<Floor[]>>(`${this.base}/floors`, { params: { hostelId, buildingId } });
  }

  createFloor(payload: { hostelId: number; buildingId: number; floorNumber: number; name: string }): Observable<ApiResponse<Floor>> {
    return this.http.post<ApiResponse<Floor>>(`${this.base}/floors`, payload);
  }

  // Rooms & Beds
  listRooms(hostelId: number, page = 0, size = 50): Observable<ApiResponse<PageResponse<Room>>> {
    return this.http.get<ApiResponse<PageResponse<Room>>>(`${this.base}/rooms`, { params: { hostelId, page, size } });
  }

  createRoom(payload: {
    hostelId: number;
    buildingId: number;
    floorId: number;
    roomNumber: string;
    roomType: string;
    capacity: number;
    monthlyRent: number;
    acAvailable: boolean;
    attachedBath: boolean;
    autoCreateBeds: boolean;
  }): Observable<ApiResponse<Room>> {
    return this.http.post<ApiResponse<Room>>(`${this.base}/rooms`, payload);
  }

  findAvailableBeds(hostelId: number): Observable<ApiResponse<Bed[]>> {
    return this.http.get<ApiResponse<Bed[]>>(`${this.base}/rooms/available-beds`, { params: { hostelId } });
  }

  updateBedStatus(bedId: number, status: string): Observable<ApiResponse<Bed>> {
    return this.http.patch<ApiResponse<Bed>>(`${this.base}/beds/${bedId}/status`, { status });
  }

  // Students
  listStudents(hostelId: number, q?: string, page = 0, size = 30): Observable<ApiResponse<PageResponse<Student>>> {
    let params = new HttpParams().set('hostelId', hostelId).set('page', page).set('size', size);
    if (q) params = params.set('q', q);
    return this.http.get<ApiResponse<PageResponse<Student>>>(`${this.base}/students`, { params });
  }

  createStudent(payload: Record<string, unknown>): Observable<ApiResponse<Student>> {
    return this.http.post<ApiResponse<Student>>(`${this.base}/students`, payload);
  }

  updateStudent(id: number, payload: Record<string, unknown>): Observable<ApiResponse<Student>> {
    return this.http.put<ApiResponse<Student>>(`${this.base}/students/${id}`, payload);
  }

  // Admissions
  listAdmissions(hostelId: number, status?: string, page = 0, size = 30): Observable<ApiResponse<PageResponse<Admission>>> {
    let params = new HttpParams().set('hostelId', hostelId).set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    return this.http.get<ApiResponse<PageResponse<Admission>>>(`${this.base}/admissions`, { params });
  }

  createAdmission(payload: Record<string, unknown>): Observable<ApiResponse<Admission>> {
    return this.http.post<ApiResponse<Admission>>(`${this.base}/admissions`, payload);
  }

  decideAdmission(id: number, decision: string, remarks?: string): Observable<ApiResponse<Admission>> {
    return this.http.post<ApiResponse<Admission>>(`${this.base}/admissions/${id}/decision`, { decision, remarks });
  }

  // Allocations
  listAllocations(hostelId: number, status?: string, page = 0, size = 30): Observable<ApiResponse<PageResponse<RoomAllocation>>> {
    let params = new HttpParams().set('hostelId', hostelId).set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    return this.http.get<ApiResponse<PageResponse<RoomAllocation>>>(`${this.base}/allocations`, { params });
  }

  allocateBed(payload: { hostelId: number; admissionId: number; bedId: number; checkInNow: boolean }): Observable<ApiResponse<RoomAllocation>> {
    return this.http.post<ApiResponse<RoomAllocation>>(`${this.base}/allocations`, payload);
  }

  transferBed(allocationId: number, payload: { newBedId: number; reason?: string }): Observable<ApiResponse<RoomAllocation>> {
    return this.http.post<ApiResponse<RoomAllocation>>(`${this.base}/allocations/${allocationId}/transfer`, payload);
  }

  checkoutAllocation(allocationId: number, remarks?: string): Observable<ApiResponse<RoomAllocation>> {
    return this.http.post<ApiResponse<RoomAllocation>>(`${this.base}/allocations/${allocationId}/checkout`, { remarks });
  }

  // Fees & Payments
  listFeeTypes(hostelId: number): Observable<ApiResponse<FeeType[]>> {
    return this.http.get<ApiResponse<FeeType[]>>(`${this.base}/fees/types`, { params: { hostelId } });
  }

  createFeeType(payload: { hostelId: number; code: string; name: string; category: string }): Observable<ApiResponse<FeeType>> {
    return this.http.post<ApiResponse<FeeType>>(`${this.base}/fees/types`, payload);
  }

  listStudentFees(hostelId: number, status?: string, page = 0, size = 30): Observable<ApiResponse<PageResponse<StudentFee>>> {
    let params = new HttpParams().set('hostelId', hostelId).set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    return this.http.get<ApiResponse<PageResponse<StudentFee>>>(`${this.base}/fees/student-dues`, { params });
  }

  createStudentFee(payload: Record<string, unknown>): Observable<ApiResponse<StudentFee>> {
    return this.http.post<ApiResponse<StudentFee>>(`${this.base}/fees/student-dues`, payload);
  }

  generateMonthlyFees(payload: { hostelId: number; feeTypeId: number; billingMonth: string; dueDate: string }): Observable<ApiResponse<Record<string, unknown>>> {
    return this.http.post<ApiResponse<Record<string, unknown>>>(`${this.base}/fees/generate-monthly`, payload);
  }

  listPayments(hostelId: number, page = 0, size = 30): Observable<ApiResponse<PageResponse<PaymentRecord>>> {
    return this.http.get<ApiResponse<PageResponse<PaymentRecord>>>(`${this.base}/payments`, { params: { hostelId, page, size } });
  }

  recordPayment(payload: { hostelId: number; studentFeeId: number; amount: number; paymentMethod: string; transactionReference?: string; remarks?: string }): Observable<ApiResponse<PaymentRecord>> {
    return this.http.post<ApiResponse<PaymentRecord>>(`${this.base}/payments`, payload);
  }

  // Dashboard & Portal
  getDashboardSummary(hostelId: number): Observable<ApiResponse<DashboardSummary>> {
    return this.http.get<ApiResponse<DashboardSummary>>(`${this.base}/dashboard/summary`, { params: { hostelId } });
  }

  getPortalSummary(): Observable<ApiResponse<PortalSummary>> {
    return this.http.get<ApiResponse<PortalSummary>>(`${this.base}/portal/my-summary`);
  }

  // Users & Roles
  listUsers(page = 0, size = 30): Observable<ApiResponse<PageResponse<UserSummary>>> {
    return this.http.get<ApiResponse<PageResponse<UserSummary>>>(`${this.base}/users`, { params: { page, size } });
  }

  createUser(payload: Record<string, unknown>): Observable<ApiResponse<UserSummary>> {
    return this.http.post<ApiResponse<UserSummary>>(`${this.base}/users`, payload);
  }

  updateUser(id: number, payload: Record<string, unknown>): Observable<ApiResponse<UserSummary>> {
    return this.http.put<ApiResponse<UserSummary>>(`${this.base}/users/${id}`, payload);
  }

  listRoles(): Observable<ApiResponse<RoleSummary[]>> {
    return this.http.get<ApiResponse<RoleSummary[]>>(`${this.base}/roles`);
  }

  assignHostelRole(userId: number, hostelId: number, roleCode: string): Observable<ApiResponse<unknown>> {
    return this.http.post<ApiResponse<unknown>>(`${this.base}/users/${userId}/hostel-roles`, { hostelId, roleCode });
  }
}
