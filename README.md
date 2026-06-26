# Laundro: Real-Time On-Demand Laundry Marketplace

Laundro is a production-ready architectural blueprint and codebase scaffolding for a hyper-local laundry marketplace. Modeled after Uber's dispatch and lifecycle tracking system, it leverages a multi-persona ecosystem to connect Customers, Drivers, and Laundromats (Servicers) in real-time.

## 🏗 System Architecture

Laundro is built on a distributed microservices architecture designed for high availability and real-time responsiveness.

### Backend Stack
- **Framework:** Spring Boot & Spring Cloud
- **Service Discovery:** Netflix Eureka
- **Persistence:** MySQL Cluster with Spring Data JPA
- **Real-Time Sync Engine:** Spring WebSocket (STOMP protocol) / Server-Sent Events (SSE) for instant state-change broadcasts.
- **Messaging:** Centralized message broker pattern for inter-app communication.

### Frontend & Mobile
- **Android App:** Native Kotlin with Jetpack Compose. Multi-persona architecture (Customer & Driver roles).
- **Web Workspace:** React-based unified dashboard for Customers, Vendors (Servicers), and Admins.
- **Design System:** Modern, state-driven UI with full Dark Mode support.

---

## 🔄 Micro-App Workflows

### 📱 Laundro Customer App (Android/Web)
*   **Passwordless Auth:** Secure 6-digit email OTP verification.
*   **Uber-Style Dispatch:** 
    *   Service Tiers: $60 (Wash Only) or $100 (Wash & Fold).
    *   Fixed Operational Windows: 7:00 AM – 8:00 AM (Pickup) | 6:00 PM – 10:00 PM (Delivery).
*   **Hard Boundaries:** Strict 20 lbs weight limit disclaimer; 10:00 PM cutoff for next-day orders.
*   **Live Tracking:** Persistent real-time timeline driven by WebSocket events.

### 🚛 Laundro Driver App (Android Native)
*   **Compliance Gateway:** Onboarding checklist with Government ID upload (CameraX) and luggage scale acknowledgement.
*   **Active Job Pool:** Real-time rolling feed of unassigned pickups within operational windows.
*   **On-Site Verification:** 
    *   Weight verification switch (< 20 lbs).
    *   **10-Minute Door-Wait Timer:** Automatically triggers a $10 penalty/bonus if the timer expires.

### 🧺 Laundro Servicer App (Web/SMS)
*   **Asynchronous Alerts:** Simulated Twilio SMS webhooks for incoming payloads.
*   **SMS "YES" to Accept:** Instant job claiming via text-back integration.
*   **Fulfillment Kanban:** Web-based queue management (IN_PROGRESS_AT_LAUNDROMAT) with single-click "Ready for Delivery" notification.

### 🛡 Central Admin Dashboard
*   **URL:** `admin.laundro.com` (Root Access: `admin@laundro.com`).
*   **Global Auditing:** Live event stream monitor for system-wide application logs.
*   **Marketplace Moderation:** Tools to terminate abusive accounts, suspend non-compliant drivers, and manage service center directories.

---

## 💳 Integrated Dummy Banking Ledger
An isolated `PaymentGateway-Service` manages an immutable double-entry bookkeeping system:
*   **Authorization:** Funds held upon order request.
*   **Settlement:** Deterministic split payout to Driver, Servicer, and Platform upon completion.
*   **Exception Ledger:** Automated $10 capture/payout for wait-time violations.
*   **Admin Overrides:** Manual adjustments and partial refund capabilities.

---

## 📈 Order Lifecycle States
The system enforces a strict state machine to ensure data integrity across all clients:
1. `PENDING`
2. `DRIVER_ASSIGNED`
3. `PICKED_UP`
4. `IN_PROGRESS_AT_LAUNDROMAT`
5. `OUT_FOR_DELIVERY`
6. `COMPLETED`

---

## 📁 Project Structure

```text
laundry/
├── android/          # Kotlin / Jetpack Compose Mobile App
├── backend/          # Spring Boot Microservices (Discovery, Order, Payment, Notification)
├── web/              # React Unified Workspace (Customer, Servicer, Admin)
├── infra/            # Docker Compose & MySQL Initialization
└── docs/             # API Documentation & Architectural Diagrams
```

## 🚀 Getting Started

1.  **Environment:** Ensure Docker, JDK 17, and Node.js are installed.
2.  **Infrastructure:** Run `docker-compose up -d` in the `infra/` directory to start MySQL and Eureka.
3.  **Backend:** Navigate to `backend/` and run `./mvnw spring-boot:run` for each microservice.
4.  **Web:** Navigate to `web/`, run `npm install` and `npm start`.
5.  **Android:** Open the `android/` folder in Android Studio and sync Gradle.

## 📄 License
Internal Architectural Blueprint - Confidential.
