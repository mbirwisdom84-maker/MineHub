import axios, { AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { ApiResponse, PagedResponse } from '../types';

const API_BASE_URL = process.env.EXPO_PUBLIC_API_URL || 'http://10.0.2.2:8080/api/v1';

class ApiService {
  private client: AxiosInstance;

  constructor() {
    this.client = axios.create({
      baseURL: API_BASE_URL,
      timeout: 30000,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Request interceptor - attach JWT
    this.client.interceptors.request.use(
      async (config: InternalAxiosRequestConfig) => {
        const token = await AsyncStorage.getItem('auth_token');
        if (token && config.headers) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    // Response interceptor - handle errors
    this.client.interceptors.response.use(
      (response) => response,
      async (error) => {
        if (error.response?.status === 401) {
          await AsyncStorage.removeItem('auth_token');
          // Navigation to login would happen via event emitter
        }
        return Promise.reject(error);
      }
    );
  }

  // ==================== AUTH ====================

  async register(phone: string, password: string, role: string, displayName?: string) {
    const response = await this.client.post<ApiResponse<any>>('/auth/register', {
      phone,
      password,
      role,
      displayName,
    });
    return response.data;
  }

  async login(phone: string, password: string) {
    const response = await this.client.post<ApiResponse<any>>('/auth/login', {
      phone,
      password,
    });
    return response.data;
  }

  async verifyIdentity(phone: string, ghanaCardNumber: string) {
    const response = await this.client.post<ApiResponse<any>>('/auth/verify-identity', {
      phone,
      ghanaCardNumber,
    });
    return response.data;
  }

  // ==================== JOBS ====================

  async createJob(jobData: {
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
    preferredVehicleType?: string;
    notes?: string;
  }) {
    const response = await this.client.post<ApiResponse<any>>('/jobs', jobData);
    return response.data;
  }

  async getNearbyJobs(lat: number, lng: number, radius: number = 50, page: number = 0, size: number = 20) {
    const response = await this.client.get<ApiResponse<PagedResponse<any>>>('/jobs', {
      params: { lat, lng, radius, page, size },
    });
    return response.data;
  }

  async getJobById(jobId: string) {
    const response = await this.client.get<ApiResponse<any>>(`/jobs/${jobId}`);
    return response.data;
  }

  async getMyJobs(page: number = 0, size: number = 20) {
    const response = await this.client.get<ApiResponse<PagedResponse<any>>>('/jobs/mine', {
      params: { page, size },
    });
    return response.data;
  }

  // ==================== BIDS ====================

  async placeBid(jobId: string, amountGhes: number, message?: string) {
    const response = await this.client.post<ApiResponse<any>>(`/jobs/${jobId}/bids`, {
      amountGhes,
      message,
    });
    return response.data;
  }

  async getBidsForJob(jobId: string) {
    const response = await this.client.get<ApiResponse<any[]>>(`/jobs/${jobId}/bids`);
    return response.data;
  }

  async acceptBid(bidId: string) {
    const response = await this.client.post<ApiResponse<any>>(`/bids/${bidId}/accept`);
    return response.data;
  }

  // ==================== CONTRACTS & PAYMENTS ====================

  async releaseEscrow(contractId: string) {
    const response = await this.client.post<ApiResponse<any>>(`/escrow/${contractId}/release`);
    return response.data;
  }

  async getContractStatus(contractId: string) {
    const response = await this.client.get<ApiResponse<any>>(`/contracts/${contractId}`);
    return response.data;
  }

  // ==================== TRACKING ====================

  async sendLocationUpdate(contractId: string, lat: number, lng: number) {
    const response = await this.client.post<ApiResponse<any>>(`/tracking/${contractId}/locations`, {
      lat,
      lng,
    });
    return response.data;
  }

  async getTripLocations(contractId: string) {
    const response = await this.client.get<ApiResponse<any[]>>(`/tracking/${contractId}/locations`);
    return response.data;
  }

  async getShareLink(contractId: string) {
    const response = await this.client.get<ApiResponse<any>>(`/tracking/${contractId}/sharelink`);
    return response.data;
  }

  async getTripByShareLink(shareId: string) {
    const response = await this.client.get<ApiResponse<any>>(`/tracking/shared/${shareId}`);
    return response.data;
  }

  // ==================== CHAT ====================

  async sendVoiceNote(receiverId: string, voiceNoteUri: string, language: string = 'EN') {
    const formData = new FormData();
    formData.append('receiverId', receiverId);
    formData.append('language', language);
    formData.append('voiceNote', {
      uri: voiceNoteUri,
      type: 'audio/m4a',
      name: 'voice_note.m4a',
    } as any);

    const response = await this.client.post<ApiResponse<any>>('/chat/voice', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  }

  async getChatHistory(userId: string, page: number = 0, size: number = 50) {
    const response = await this.client.get<ApiResponse<any[]>>('/chat/history', {
      params: { userId, page, size },
    });
    return response.data;
  }

  // ==================== EQUIPMENT ====================

  async listEquipment(equipmentData: {
    name: string;
    description?: string;
    category: string;
    dailyRate: number;
    location: string;
  }) {
    const response = await this.client.post<ApiResponse<any>>('/equipment', equipmentData);
    return response.data;
  }

  async getAvailableEquipment(page: number = 0, size: number = 20) {
    const response = await this.client.get<ApiResponse<any[]>>('/equipment', {
      params: { page, size },
    });
    return response.data;
  }

  async bookEquipment(equipmentId: string, startDate: string, endDate: string) {
    const response = await this.client.post<ApiResponse<any>>('/rentals/book', {
      equipmentId,
      startDate,
      endDate,
    });
    return response.data;
  }

  // ==================== ADMIN ====================

  async getAdminAnalytics() {
    const response = await this.client.get<ApiResponse<any>>('/admin/analytics');
    return response.data;
  }

  async getFlaggedUsers() {
    const response = await this.client.get<ApiResponse<any[]>>('/admin/users/flagged');
    return response.data;
  }

  async getDisputes() {
    const response = await this.client.get<ApiResponse<any>>('/admin/disputes');
    return response.data;
  }
}

export const api = new ApiService();
export default api;

