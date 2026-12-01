export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface UserInfo {
  id: number;
  organizationId: number;
  username: string;
  fullName: string;
  superAdmin: boolean;
  hostelRoles: Record<string, string[]>;
  hostelPermissions: Record<string, string[]>;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserInfo;
}

export interface PublicHostelInfo {
  id: number;
  code: string;
  name: string;
  hostelType: 'BOYS' | 'GIRLS' | 'CO_ED';
  city?: string;
}

export interface Hostel {
  id: number;
  organizationId: number;
  code: string;
  name: string;
  hostelType: 'BOYS' | 'GIRLS' | 'CO_ED';
  address?: string;
  city?: string;
  state?: string;
  postalCode?: string;
  phone?: string;
  email?: string;
  facilities?: string;
  status: string;
}

export interface Building {
  id: number;
  hostelId: number;
  code: string;
  name: string;
  totalFloors: number;
  description?: string;
  status: string;
}

export interface Floor {
  id: number;
  hostelId: number;
  buildingId: number;
  floorNumber: number;
  name: string;
  status: string;
}

export interface Bed {
  id: number;
  hostelId: number;
  roomId: number;
  roomNumber?: string;
  roomType?: string;
  monthlyRent?: number;
  bedCode: string;
  status: 'AVAILABLE' | 'OCCUPIED' | 'RESERVED' | 'MAINTENANCE' | 'INACTIVE';
  remarks?: string;
}

export interface Room {
  id: number;
  hostelId: number;
  buildingId: number;
  floorId: number;
  roomNumber: string;
  roomType: 'SINGLE' | 'DOUBLE' | 'TRIPLE' | 'DORMITORY';
  capacity: number;
  monthlyRent: number;
  acAvailable: boolean;
  attachedBath: boolean;
  status: string;
  remarks?: string;
  beds: Bed[];
}

export interface Student {
  id: number;
  hostelId: number;
  userId?: number;
  studentCode: string;
  firstName: string;
  lastName: string;
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  email?: string;
  phone: string;
  institutionName?: string;
  courseName?: string;
  status: string;
}

export interface Admission {
  id: number;
  hostelId: number;
  studentId: number;
  admissionNumber: string;
  applicationDate: string;
  expectedCheckInDate?: string;
  securityDeposit: number;
  monthlyFee: number;
  agreementSigned: boolean;
  status: string;
  remarks?: string;
}

export interface RoomAllocation {
  id: number;
  hostelId: number;
  admissionId: number;
  studentId: number;
  roomId: number;
  bedId: number;
  startDate: string;
  endDate?: string;
  status: string;
  transferReason?: string;
}

export interface FeeType {
  id: number;
  hostelId: number;
  code: string;
  name: string;
  category: string;
  active: boolean;
}

export interface StudentFee {
  id: number;
  hostelId: number;
  studentId: number;
  admissionId?: number;
  feeTypeId: number;
  invoiceNumber: string;
  billingMonth?: string;
  dueDate: string;
  baseAmount: number;
  discountAmount: number;
  penaltyAmount: number;
  netAmount: number;
  paidAmount: number;
  balanceAmount: number;
  status: 'DUE' | 'PARTIALLY_PAID' | 'PAID' | 'WAIVED' | 'CANCELLED';
  remarks?: string;
}

export interface PaymentRecord {
  id: number;
  hostelId: number;
  studentId: number;
  studentFeeId: number;
  receiptNumber: string;
  amount: number;
  paymentMethod: string;
  transactionReference?: string;
  paymentDate: string;
  status: string;
  remarks?: string;
}

export interface DashboardSummary {
  hostelId: number;
  totalActiveStudents: number;
  totalRooms: number;
  totalBeds: number;
  availableBeds: number;
  occupiedBeds: number;
  reservedBeds: number;
  maintenanceBeds: number;
  occupancyRatePercent: number;
  monthlyCollections: number;
  totalOutstandingFees: number;
  pendingAdmissions: number;
}

export interface PortalSummary {
  linked: boolean;
  studentId?: number;
  studentCode?: string;
  fullName: string;
  username: string;
  hostelId?: number;
  hostelName?: string;
  roomNumber?: string;
  bedCode?: string;
  totalOutstanding: number;
  fees: Array<{
    id: number;
    invoiceNumber: string;
    billingMonth?: string;
    dueDate: string;
    netAmount: number;
    paidAmount: number;
    balanceAmount: number;
    status: string;
  }>;
  payments: Array<{
    id: number;
    receiptNumber: string;
    amount: number;
    paymentMethod: string;
    paymentDate: string;
    status: string;
  }>;
}

export interface UserSummary {
  id: number;
  organizationId: number;
  username: string;
  email: string;
  fullName: string;
  phone?: string;
  superAdmin: boolean;
  status: string;
}

export interface RoleSummary {
  id: number;
  code: string;
  name: string;
  description?: string;
  permissions: string[];
}
