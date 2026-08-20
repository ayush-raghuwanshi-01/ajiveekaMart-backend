# Aajeevika Mart — Login 2FA Integration Guide
## For Flutter / Mobile Developers

**Document version:** 1.0  
**Date:** 18 August 2026  
**Backend:** Spring Boot (`aajiveekamart`)  
**Web reference:** React (`aajiveekamart-web`)  
**Audience:** Flutter / mobile team

---

## 1. Purpose

This document explains:

- How login worked **before** 2FA (old behaviour)
- How login works **now** with 2FA (current behaviour)
- What changes were made on the **React web app**
- What the **Flutter app** must implement (same APIs, same flow)
- All API endpoints, request/response formats, and error codes

**Important:** Backend APIs are already live. Mobile app only needs client-side flow and UI changes. No new backend work is required for mobile.

---

## 2. Executive Summary

| Flow | Before 2FA | After 2FA |
|------|------------|-----------|
| Normal login | 1 API call → token → home | 2 steps: login → OTP screen → verify → token → home |
| Forgot password | OTP via old API → login | Same old OTP APIs + login with `forgotPasswordFlow: "true"` (no second 2FA) |
| Token storage | Save immediately on login | Save only when `status == "SUCCESS"` (not on `PENDING_2FA`) |

---

## 3. Flow A — Normal Login (Before vs After)

### 3.1 BEFORE (Old Behaviour)

```
User enters username + password
        ↓
POST /api/auth/user-login
        ↓
Response: status = "SUCCESS"
          token = "eyJ..."
        ↓
App saves token → navigates to Home
```

**Single step. One API. Token immediately available.**

### 3.2 AFTER (Current Behaviour with 2FA)

```
User enters username + password
        ↓
POST /api/auth/user-login
        ↓
Response: status = "PENDING_2FA"   ← NO TOKEN YET
          username, userId, role, message
        ↓
App shows OTP screen (new screen)
SMS sent to registered mobile (prod: all users; staging/local: customer only)
        ↓
User enters OTP
        ↓
POST /api/auth/verify-2fa  { username, otp }
        ↓
Response: status = "SUCCESS"
          token = "eyJ..."
        ↓
App saves token → navigates to Home
```

**Two steps. Two APIs. Token only after OTP verification.**

### 3.3 Sequence Diagram (Normal Login)

```
┌────────┐          ┌─────────┐          ┌──────────┐
│ Mobile │          │ Backend │          │ SMS Gate │
└───┬────┘          └────┬────┘          └────┬─────┘
    │  user-login        │                    │
    │───────────────────>│                    │
    │                    │ create OTP in DB   │
    │                    │───────────────────>│ send SMS
    │  PENDING_2FA       │                    │
    │<───────────────────│                    │
    │  (no token)        │                    │
    │                    │                    │
    │  verify-2fa        │                    │
    │───────────────────>│                    │
    │  SUCCESS + token   │                    │
    │<───────────────────│                    │
    │  save token        │                    │
```

---

## 4. Flow B — Forgot Password (Before vs After)

### 4.1 BEFORE

Forgot password used a **separate OTP system** (not login 2FA):

1. `GET /mpmartv/getUsersByMobile?mobile=...`
2. `GET /mpmartv/generateOtpForLogin?userId=...`
3. User enters OTP
4. Login with OTP as password → direct SUCCESS + token

### 4.2 AFTER (Current — with 2FA on normal login)

Forgot password flow is **unchanged in APIs**, but login call must include a flag to **skip 2FA**:

```
GET /mpmartv/getUsersByMobile?mobile=9876543210
        ↓
User selects account from list
        ↓
GET /mpmartv/generateOtpForLogin?userId=123
        ↓
User enters OTP received on mobile
        ↓
POST /api/auth/user-login
{
  "username": "9174224599",
  "password": "123456",              ← OTP goes in password field
  "forgotPasswordFlow": "true"       ← MUST send this flag
}
        ↓
Response: status = "SUCCESS" + token  (PENDING_2FA will NOT come)
        ↓
Navigate to Change Password screen
```

**Why the flag?**  
Without `forgotPasswordFlow: "true"`, backend treats it as normal login and sends a **second OTP** (2FA). The flag tells backend: OTP was already verified — issue token directly.

---

## 5. React Web — Files Changed (Reference for Flutter)

Use this as a checklist. Flutter should mirror the same logic.

| # | React File | What Changed |
|---|------------|--------------|
| 1 | `src/services/authService.js` | Added `verifyLogin2fa()`, `resendLogin2fa()`. Updated `login()` to accept `isForgotPassword` and send `forgotPasswordFlow: "true"`. Token saved only on `SUCCESS`. |
| 2 | `src/pages/Login/Login.js` | Added 2FA step UI: OTP input, verify button, resend with 30s timer, back to login. Handles `PENDING_2FA` response. |
| 3 | `src/pages/Login/LoginWithOTP.js` | Forgot password: calls `login(username, otp, true)` with third param `true`. |

### 5.1 React — authService.js (Key Logic)

```javascript
// Normal login
login(username, password)           → no forgotPasswordFlow

// Forgot password
login(username, otp, true)          → adds forgotPasswordFlow: "true"

// After 2FA
verifyLogin2fa(username, otp)       → POST /api/auth/verify-2fa

// Resend
resendLogin2fa(username)              → POST /api/auth/resend-2fa

// Token rule
if (data.status === "SUCCESS") { save token }
// Do NOT save token when status === "PENDING_2FA"
```

### 5.2 React — Login.js (Key Logic)

```javascript
const res = await login(username, password);

if (res?.status === "PENDING_2FA") {
  setPendingUsername(res.username);
  setPending2fa(true);        // show OTP screen
  setResendTimer(30);
  return;
}

if (res?.status === "SUCCESS") {
  completeLogin(res);         // save token, navigate
}
```

---

## 6. API Reference

**Base URL:** `{API_BASE}/aajiveekamart` (same as existing mobile config)

**Headers (all requests):**
```
Content-Type: application/json
Authorization: Bearer {token}   ← only for authenticated APIs (not login/verify/resend)
```

---

### 6.1 POST `/api/auth/user-login`

**Purpose:** Authenticate user. Normal login returns `PENDING_2FA`. Forgot-password flow returns direct `SUCCESS`.

#### Request — Normal Login

```json
{
  "username": "9174224599",
  "password": "MyPassword123"
}
```

#### Request — Forgot Password Flow

```json
{
  "username": "9174224599",
  "password": "482910",
  "forgotPasswordFlow": "true"
}
```

| Field | Type | Required | Notes |
|-------|------|----------|-------|
| username | string | Yes | Username or mobile as registered |
| password | string | Yes | Real password OR OTP (forgot flow) |
| forgotPasswordFlow | string | No | Send `"true"` to skip 2FA |

#### Response — PENDING_2FA (Normal login, password correct)

**HTTP 200**

```json
{
  "username": "9174224599",
  "userId": 20450,
  "role": "ROLE_CUSTOMER",
  "status": "PENDING_2FA",
  "message": "OTP sent to registered mobile number. Please verify to complete login.",
  "demography": "123",
  "otp": "1804"
}
```

| Field | Always present? | Notes |
|-------|-----------------|-------|
| status | Yes | `PENDING_2FA` |
| username | Yes | Use for verify-2fa |
| userId | Yes | |
| role | Yes | Comma-separated if multiple |
| message | Yes | Show to user |
| demography | Optional | District ID |
| token | **No** | Not sent on PENDING_2FA |
| otp | **Only local/staging** | Fixed OTP for testing. **Never in prod.** |

#### Response — SUCCESS (Forgot password flow OR legacy direct login)

**HTTP 200**

```json
{
  "username": "9174224599",
  "userId": 20450,
  "role": "ROLE_CUSTOMER",
  "status": "SUCCESS",
  "message": "Login Successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "demography": "123"
}
```

**Also check response header:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```
Token may be in body **or** header. React checks both.

#### Response — FAIL (Wrong password)

**HTTP 401**

```json
{
  "messageCode": "LOGIN_FAILED",
  "status": "FAIL",
  "message": "Invalid username or password"
}
```

#### Response — FAIL (Invalid JSON body)

**HTTP 400**

```json
{
  "messageCode": "INVALID_PAYLOAD",
  "status": "FAIL",
  "message": "Invalid login payload"
}
```

#### Response — FAIL (No mobile registered — 2FA cannot start)

**HTTP 200** (authentication succeeded but 2FA blocked)

```json
{
  "username": "admin_user",
  "userId": 100,
  "role": "ROLE_ADMIN",
  "status": "FAIL",
  "message": "Mobile number not registered. Cannot complete 2FA login."
}
```

#### Response — FAIL (OTP send error)

**HTTP 200**

```json
{
  "username": "9174224599",
  "userId": 20450,
  "role": "ROLE_CUSTOMER",
  "status": "FAIL",
  "message": "Unable to send login OTP. Please try again."
}
```

---

### 6.2 POST `/api/auth/verify-2fa`

**Purpose:** Complete login after 2FA OTP entry.

**Auth required:** No (public endpoint)

#### Request

```json
{
  "username": "9174224599",
  "otp": "482910"
}
```

| Field | Type | Required |
|-------|------|----------|
| username | string | Yes — same as login response |
| otp | string | Yes — 4–6 digits |

#### Response — SUCCESS

**HTTP 200**

```json
{
  "username": "9174224599",
  "userId": 20450,
  "role": "ROLE_CUSTOMER",
  "status": "SUCCESS",
  "message": "Login Successful",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "demography": "123"
}
```

Header: `Authorization: Bearer {token}`

#### Response — FAIL (Wrong OTP)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "INVALID_OTP",
  "message": "Invalid OTP. Please try again."
}
```

#### Response — FAIL (OTP Expired)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "OTP_EXPIRED",
  "message": "OTP has expired. Please resend OTP."
}
```

#### Response — FAIL (Too Many Wrong Attempts)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "TOO_MANY_ATTEMPTS",
  "message": "Too many invalid attempts. Please resend OTP."
}
```

> After 5 wrong attempts user must call **resend-2fa** and login again if session invalid.

#### Response — FAIL (No pending OTP / session expired)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "INVALID_USERNAME",
  "message": "Invalid or expired login session. Please login again."
}
```

#### Response — FAIL (Server error)

**HTTP 500**

```json
{
  "status": "FAIL",
  "message": "Unable to verify OTP. Please try again."
}
```

---

### 6.3 POST `/api/auth/resend-2fa`

**Purpose:** Send a new 2FA OTP for pending login.

**Auth required:** No

**Cooldown:** 30 seconds between resends

#### Request

```json
{
  "username": "9174224599"
}
```

#### Response — SUCCESS

**HTTP 200**

```json
{
  "status": "SUCCESS",
  "message": "OTP resent successfully",
  "username": "9174224599",
  "otp": "1804"
}
```

| Field | Notes |
|-------|-------|
| otp | Only in local/staging (fixed OTP mode). Not in prod. |

#### Response — FAIL (Resend too soon)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "RESEND_COOLDOWN",
  "message": "Please wait before requesting another OTP."
}
```

#### Response — FAIL (No pending login)

**HTTP 400**

```json
{
  "status": "FAIL",
  "messageCode": "INVALID_USERNAME",
  "message": "Invalid or expired login session. Please login again."
}
```

#### Response — FAIL (Server error)

**HTTP 500**

```json
{
  "status": "FAIL",
  "message": "Unable to resend OTP. Please try again."
}
```

---

### 6.4 Forgot Password APIs (Unchanged — Still Required)

#### GET `/mpmartv/getUsersByMobile?mobile={10-digit}`

**Response — Success:**
```json
{
  "status": true,
  "users": [
    {
      "userId": 20450,
      "username": "9174224599",
      "role": "Customer"
    }
  ]
}
```

#### GET `/mpmartv/generateOtpForLogin?userId={id}`

**Response — Success:**
```json
{
  "status": true,
  "message": "OTP sent successfully",
  "userName": "9174224599",
  "userId": 20450,
  "otp": "1111"
}
```

> This OTP is **different** from login 2FA OTP. It uses the old OTP table/logic.

Then call **user-login** with `forgotPasswordFlow: "true"` and OTP as password.

---

## 7. OTP & SMS Rules by Environment

| Environment | OTP Value | SMS Sent To | OTP in API Response |
|-------------|-----------|-------------|---------------------|
| **Production** | Random 6-digit | All users with mobile | No |
| **Local / Staging** | Fixed `1804` (config) | **ROLE_CUSTOMER only** | Yes (`otp: "1804"`) |
| **Local / Staging** | Fixed `1804` | Admin/Staff — **no SMS** | Yes (use for testing) |

**Backend property (server-side, not mobile):**
```properties
# Local/staging only
login.2fa.fixed-otp-value=1804

# Production — do not set
```

**Mobile app:** Do not hardcode `1804`. Read `otp` from response only if present (dev/staging). In prod, user gets OTP via SMS only.

---

## 8. Error Code Reference (Quick Table)

| messageCode | API | User Action |
|-------------|-----|-------------|
| `LOGIN_FAILED` | user-login | Check username/password |
| `INVALID_PAYLOAD` | user-login | Fix request format |
| `INVALID_OTP` | verify-2fa | Re-enter OTP |
| `OTP_EXPIRED` | verify-2fa | Tap Resend OTP |
| `TOO_MANY_ATTEMPTS` | verify-2fa | Resend OTP, try again |
| `INVALID_USERNAME` | verify/resend | Go back to login |
| `RESEND_COOLDOWN` | resend-2fa | Wait 30 seconds |

---

## 9. Token Handling Rules (Critical)

| Situation | Save Token? |
|-----------|-------------|
| `user-login` → `PENDING_2FA` | **NO** |
| `user-login` → `SUCCESS` (forgot password) | **YES** |
| `verify-2fa` → `SUCCESS` | **YES** |
| Any `FAIL` response | **NO** |

Store token in secure storage (Flutter: `flutter_secure_storage` recommended).

Use token in header for all authenticated APIs:
```
Authorization: Bearer {token}
```

---

## 10. UI Requirements (Flutter)

### 10.1 Login Screen
- Username + password fields (existing)
- On submit: call `user-login`
- If `PENDING_2FA`: navigate to OTP screen with `username`
- If `SUCCESS`: save token, go home
- If `FAIL`: show `message`

### 10.2 OTP Verification Screen (NEW)
- Show message: "OTP sent to registered mobile number"
- 6-digit OTP input
- Verify button → `verify-2fa`
- Resend button → `resend-2fa` (disable 30 sec after send/resend)
- Back to login (clears pending state)

### 10.3 Forgot Password Screen
- Existing flow: mobile → fetch users → send OTP → verify
- **Change only verify step:** call login with `forgotPasswordFlow: "true"`
- Do **not** show 2FA OTP screen after this

---

## 11. Testing Checklist (Flutter)

- [ ] Normal login → OTP screen appears (not home)
- [ ] Token NOT saved until OTP verified
- [ ] Correct OTP → SUCCESS → home
- [ ] Wrong OTP → error message, stay on OTP screen
- [ ] 5 wrong OTPs → TOO_MANY_ATTEMPTS → resend required
- [ ] Resend works after 30 sec
- [ ] Resend within 30 sec → RESEND_COOLDOWN error
- [ ] Forgot password → direct SUCCESS (no second OTP)
- [ ] Wrong password → LOGIN_FAILED (401)
- [ ] Prod build: do not rely on `otp` field in response

---

## 12. Backend Files (Reference Only — No Mobile Changes)

| File | Role |
|------|------|
| `JsonUsernamePasswordAuthenticationFilter.java` | Reads `forgotPasswordFlow` from login body |
| `JsonAuthenticationSuccessHandler.java` | Returns PENDING_2FA or SUCCESS |
| `Auth2faController.java` | verify-2fa, resend-2fa endpoints |
| `Login2faServiceImpl.java` | OTP generate, SMS rules, verify logic |
| `login_2fa_otp` table | Stores pending 2FA OTPs |

---

*End of document*
