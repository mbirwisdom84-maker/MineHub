# MineHaul – Project Implementation Plan

## Tech Stack
- **Backend**: Java 17 + Spring Boot 3.x + MongoDB (Spring Data MongoDB)
- **Frontend**: Expo (React Native) + React Navigation + MapLibre
- **Database**: MongoDB (document-based, geospatial via 2dsphere indexes)

## Architecture: Modular Monolith
Single Spring Boot JAR with logical module separation (packages). Spring events for inter-module communication.

---

## Phase 1: Project Scaffolding & Core Backend

### 1.1 Backend Setup
- `backend/pom.xml` – Spring Boot 3.2, dependencies: spring-boot-starter-web, spring-boot-starter-data-mongodb, spring-boot-starter-security, spring-boot-starter-validation, springdoc-openapi, lombok, jackson, mongodb-driver-sync
- `backend/src/main/resources/application.yml` – MongoDB connection, server config, JWT secrets
- `MineHaulApplication.java` – Main entry point
- `config/SecurityConfig.java` – JWT filter chain, role-based access (MINER, HAULER, EQUIPMENT_OWNER, ADMIN)
- `config/MongoConfig.java` – MongoDB mapping, geospatial config
- `config/WebConfig.java` – CORS, Jackson config

### 1.2 Common Layer
- `common/dto/ApiResponse.java` – Standard response wrapper
- `common/dto/PagedResponse.java` – Paginated response
- `common/exception/GlobalExceptionHandler.java` – @ControllerAdvice
- `common/exception/ResourceNotFoundException.java`, `BadRequestException.java`, `UnauthorizedException.java`
- `common/util/JwtUtil.java` – JWT generate/validate
- `common/util/PhoneUtil.java` – Ghana phone validation (+233)

### 1.3 Auth Module
- `auth/model/User.java` – MongoDB document (id, phone, ghanaCardHash, livenessVideoUrl, role, verified, createdAt)
- `auth/repository/UserRepository.java`
- `auth/dto/RegisterRequest.java`, `LoginRequest.java`, `AuthResponse.java`
- `auth/service/AuthService.java` – Register (BACE mock), login (OTP mock)
- `auth/controller/AuthController.java` – POST /api/v1/auth/register, POST /api/v1/auth/login

### 1.4 Job Module
- `job/model/Job.java` – MongoDB document with GeoJSON `pickup`, `dropoff` coordinates
- `job/repository/JobRepository.java` – `findNearbyJobs()` using `$nearSphere`
- `job/dto/JobRequest.java`, `JobResponse.java`
- `job/service/JobService.java` – CRUD, offline sync support
- `job/controller/JobController.java` – POST /api/v1/jobs, GET /api/v1/jobs?lat=&lng=&radius=

### 1.5 Bid Module
- `bid/model/Bid.java`
- `bid/repository/BidRepository.java`
- `bid/service/BidService.java`
- `bid/controller/BidController.java` – POST /api/v1/jobs/{id}/bids, POST /api/v1/bids/{id}/accept

### 1.6 Contract & Payment Module
- `contract/model/Contract.java` – termsHash for blockchain chain
- `contract/service/ContractService.java`
- `payment/model/EscrowTransaction.java`
- `payment/service/EscrowService.java` – Hubtel mock
- `payment/controller/PaymentController.java` – POST /api/v1/escrow/{contractId}/release

### 1.7 Tracking Module
- `tracking/model/TripSession.java`, `LocationPoint.java` – GeoJSON points with 2dsphere index
- `tracking/repository/TripSessionRepository.java`, `LocationPointRepository.java`
- `tracking/service/TrackingService.java`
- `tracking/controller/TrackingController.java` – POST locations, GET share link

### 1.8 Chat Module
- `chat/model/ChatMessage.java` – voiceNoteUrl, transcript, language
- `chat/repository/ChatMessageRepository.java`
- `chat/service/ChatService.java` – Voice note upload, auto-transcription mock
- `chat/controller/ChatController.java` – POST /api/v1/chat/voice

### 1.9 Equipment Module
- `equipment/model/Equipment.java`, `RentalBooking.java`
- `equipment/repository/EquipmentRepository.java`, `RentalBookingRepository.java`
- `equipment/service/EquipmentService.java`
- `equipment/controller/EquipmentController.java` – POST /api/v1/rentals/book

### 1.10 USSD Module
- `ussd/model/UssdSession.java`
- `ussd/service/UssdService.java` – Africa's Talking mock
- `ussd/controller/UssdController.java` – POST /api/v1/ussd/callback

### 1.11 Admin Module
- `admin/controller/AdminController.java` – GET /api/v1/admin/disputes, fraud flags, analytics
- `admin/service/AdminService.java`

---

## Phase 2: Frontend (Expo React Native)

### 2.1 Project Setup
- `frontend/package.json` – expo, react-native, react-navigation, mapbox, expo-sqlite, expo-location, etc.
- `frontend/App.tsx` – Navigation container + providers
- `frontend/src/navigation/AppNavigator.tsx` – Stack navigator (Auth, Miner, Hauler, EquipmentOwner, Admin)
- `frontend/src/services/api.ts` – Axios instance with JWT interceptor
- `frontend/src/services/storage.ts` – AsyncStorage for JWT + offline queue
- `frontend/src/store/AuthContext.tsx` – Auth state management
- `frontend/src/types/index.ts` – TypeScript interfaces

### 2.2 Auth Screens
- `src/screens/Auth/LoginScreen.tsx` – Phone + OTP
- `src/screens/Auth/RegisterScreen.tsx` – Phone + Ghana Card + Selfie (BACE mock)
- `src/screens/Auth/VerificationScreen.tsx` – Liveness video capture

### 2.3 Job Screens
- `src/screens/Jobs/PostJobScreen.tsx` – Voice/text input, pickup/dropoff map picker
- `src/screens/Jobs/JobListScreen.tsx` – Nearby jobs map + list view
- `src/screens/Jobs/JobDetailScreen.tsx` – Job details, bids list, place bid

### 2.4 Tracking Screen
- `src/screens/Tracking/TripTrackingScreen.tsx` – Real-time map with GPS, geofence alerts
- `src/screens/Tracking/TripWatchScreen.tsx` – Shareable link view-only map

### 2.5 Chat Screen
- `src/screens/Chat/ChatScreen.tsx` – Voice note recorder, transcript display, language selector

### 2.6 Equipment Screens
- `src/screens/Equipment/EquipmentListScreen.tsx` – Browse equipment
- `src/screens/Equipment/EquipmentDetailScreen.tsx` – Book with escrow

### 2.7 Admin Screen
- `src/screens/Admin/AdminDashboardScreen.tsx` – Disputes, fraud flags, analytics charts

### 2.8 Offline Support
- `src/services/offlineQueue.ts` – SQLite queue for offline job creation
- `src/hooks/useNetworkStatus.ts` – NetInfo listener
- Background sync worker logic

### 2.9 Voice & USSD
- `src/components/VoiceRecorder.tsx` – Expo Audio recorder
- `src/services/ussdSimulator.ts` – Simulates USSD *123# menu

---

## Phase 3: Integration & Testing

### 3.1 Docker Compose
- `docker-compose.yml` – MongoDB + Spring Boot + MinIO (local dev)

### 3.2 API Testing
- `backend/src/test/` – Unit + integration tests

### 3.3 Frontend Testing
- Component tests with Jest + React Native Testing Library

---

## Mongo Collections Overview

| Collection | Key Fields | Indexes |
|---|---|---|
| users | phone, ghanaCardHash, role, verified | unique: phone |
| jobs | minerId, pickup(GeoJSON), dropoff(GeoJSON), cargoType, weight, status | 2dsphere: pickup, dropoff |
| bids | jobId, haulerId, amountGhes, status | compound: jobId+haulerId |
| contracts | jobId, haulerId, termsHash, status | unique: termsHash |
| escrowTransactions | contractId, amountGhes, status | contractId |
| tripSessions | contractId, startTime, geofenceAlerts | contractId |
| locationPoints | tripSessionId, coord(GeoJSON), timestamp | 2dsphere: coord |
| chatMessages | senderId, receiverId, voiceNoteUrl, transcript, language | compound: sender+receiver |
| equipments | ownerId, name, dailyRate, available | ownerId |
| rentalBookings | equipmentId, renterId, startDate, escrowId | equipmentId |
| ussdSessions | phone, sessionId, menuState | phone |

