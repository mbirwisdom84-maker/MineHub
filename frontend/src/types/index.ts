export interface User {
  id: string;
  phone: string;
  displayName?: string;
  ghanaCardHash?: string;
  verified: boolean;
  role: 'MINER' | 'HAULER' | 'EQUIPMENT_OWNER' | 'ADMIN';
  profileImageUrl?: string;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Job {
  id: string;
  minerId: string;
  minerPhone: string;
  pickupAddress: string;
  pickupLat: number;
  pickupLng: number;
  dropoffAddress?: string;
  dropoffLat?: number;
  dropoffLng?: number;
  cargoType: string;
  cargoDescription?: string;
  weight?: number;
  offeredPrice: number;
  status: 'OPEN' | 'BIDDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  preferredVehicleType?: string;
  bidCount: number;
  createdAt: string;
  preferredPickupTime?: string;
  voiceNoteUrl?: string;
  notes?: string;
}

export interface Bid {
  id: string;
  jobId: string;
  haulerId: string;
  haulerName: string;
  amountGhes: number;
  message?: string;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';
  createdAt: string;
}

export interface Contract {
  id: string;
  jobId: string;
  haulerId: string;
  minerId: string;
  termsHash: string;
  amountGhes: number;
  status: 'ACTIVE' | 'COMPLETED' | 'DISPUTED' | 'CANCELLED';
  createdAt: string;
  completedAt?: string;
}

export interface EscrowTransaction {
  id: string;
  contractId: string;
  amountGhes: number;
  status: 'HELD' | 'RELEASED' | 'REFUNDED' | 'DISPUTED';
  reference: string;
  createdAt: string;
  releasedAt?: string;
}

export interface TripSession {
  id: string;
  contractId: string;
  startTime: string;
  endTime?: string;
  status: 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  geofenceAlerts: boolean;
  shareLink?: string;
}

export interface LocationPoint {
  id: string;
  tripSessionId: string;
  lat: number;
  lng: number;
  timestamp: string;
}

export interface ChatMessage {
  id: string;
  senderId: string;
  receiverId: string;
  text?: string;
  voiceNoteUrl?: string;
  transcript?: string;
  language: 'EN' | 'TW' | 'HA' | 'PI';
  createdAt: string;
}

export interface Equipment {
  id: string;
  ownerId: string;
  ownerName: string;
  ownerPhone: string;
  name: string;
  description?: string;
  category: string;
  dailyRate: number;
  available: boolean;
  location: string;
  imageUrl?: string;
  createdAt: string;
}

export interface RentalBooking {
  id: string;
  equipmentId: string;
  renterId: string;
  startDate: string;
  endDate: string;
  totalAmount: number;
  status: 'PENDING' | 'APPROVED' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  escrowId?: string;
  createdAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  error?: string;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

