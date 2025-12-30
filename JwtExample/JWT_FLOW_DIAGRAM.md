# JWT Authentication Flow - Visual Guide

## 🔄 Complete Request Flow

```
┌─────────────┐
│   Client    │
│  (Browser)  │
└──────┬──────┘
       │
       │ 1. POST /api/auth/login
       │    {username, password}
       ▼
┌─────────────────────┐
│   AuthController    │
└──────┬──────────────┘
       │
       │ 2. AuthenticationService.login()
       ▼
┌─────────────────────┐
│ AuthenticationManager│
│  - Validates credentials
└──────┬──────────────┘
       │
       │ 3. If valid → JwtHelper.generateToken()
       ▼
┌─────────────────────┐
│     JwtHelper       │
│  - Creates JWT token
│  - Signs with secret
└──────┬──────────────┘
       │
       │ 4. Return token to client
       ▼
┌─────────────┐
│   Client    │
│ Stores token│
└──────┬──────┘
       │
       │ 5. GET /home/user
       │    Authorization: Bearer <token>
       ▼
┌──────────────────────────┐
│ JwtAuthenticationFilter  │
│  - Extracts token        │
│  - Validates format      │
│  - Extracts username     │
└──────┬───────────────────┘
       │
       │ 6. JwtHelper.getUsernameFromToken()
       ▼
┌─────────────────────┐
│  UserDetailsService │
│  - Load user details │
└──────┬──────────────┘
       │
       │ 7. JwtHelper.validateToken()
       ▼
┌─────────────────────┐
│  SecurityContext    │
│  - Set authentication│
└──────┬──────────────┘
       │
       │ 8. Request proceeds
       ▼
┌─────────────────────┐
│  HomeController     │
│  - Returns data     │
└─────────────────────┘
```

## 🔐 Token Structure

```
┌─────────────────────────────────────────────────────────┐
│                    JWT Token                            │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Header.Payload.Signature                              │
│                                                         │
│  ┌──────────┐  ┌──────────────┐  ┌──────────────────┐ │
│  │ Header   │  │   Payload    │  │   Signature      │ │
│  │          │  │              │  │                  │ │
│  │ {        │  │ {            │  │ HMACSHA256(      │ │
│  │  "alg":  │  │  "sub":      │  │   header +       │ │
│  │  "HS256" │  │  "jane@...", │  │   payload,       │ │
│  │  "typ":  │  │  "iat":      │  │   secret        │ │
│  │  "JWT"   │  │  1234567890, │  │ )                │ │
│  │ }        │  │  "exp":      │  │                  │ │
│  │          │  │  1234654290  │  │                  │ │
│  │          │  │ }            │  │                  │ │
│  └──────────┘  └──────────────┘  └──────────────────┘ │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

## 🛡️ Security Layers

```
┌─────────────────────────────────────────┐
│         Security Layers                 │
├─────────────────────────────────────────┤
│                                         │
│  1. HTTPS (Transport Security)          │
│     ↓                                   │
│  2. Token Signature (Tamper-proof)      │
│     ↓                                   │
│  3. Token Expiration (Time-bound)       │
│     ↓                                   │
│  4. User Validation (Identity check)    │
│     ↓                                   │
│  5. Authorization (Permission check)    │
│                                         │
└─────────────────────────────────────────┘
```

## 📋 Component Responsibilities

```
┌─────────────────────────────────────────────────────┐
│              Component Map                          │
├─────────────────────────────────────────────────────┤
│                                                     │
│  AuthController                                     │
│  ├─ Receives login request                         │
│  └─ Returns JWT token                              │
│                                                     │
│  AuthenticationService                              │
│  ├─ Validates credentials                           │
│  └─ Calls JwtHelper to generate token              │
│                                                     │
│  JwtHelper                                          │
│  ├─ generateToken() → Creates JWT                  │
│  ├─ getUsernameFromToken() → Extracts user         │
│  ├─ validateToken() → Validates signature/exp      │
│  └─ isTokenExpired() → Checks expiration           │
│                                                     │
│  JwtAuthenticationFilter                           │
│  ├─ Intercepts every request                        │
│  ├─ Extracts token from header                      │
│  ├─ Validates token                                 │
│  └─ Sets SecurityContext                            │
│                                                     │
│  SecurityConfig                                     │
│  ├─ Configures filter chain                         │
│  ├─ Defines public/protected endpoints              │
│  └─ Sets up JWT filter                             │
│                                                     │
│  UserDetailsService                                 │
│  └─ Loads user details for validation               │
│                                                     │
└─────────────────────────────────────────────────────┘
```

## ⚡ Quick Reference

### Token Lifecycle
```
1. Generate → Login successful
2. Store → Client saves token
3. Send → Include in Authorization header
4. Validate → Server checks token
5. Use → Access protected resources
6. Expire → Token becomes invalid
7. Refresh → Get new token (if refresh token exists)
```

### Common Endpoints
```
POST /api/auth/login     → Get JWT token
GET  /home/user          → Protected endpoint (needs token)
GET  /home               → Protected endpoint (needs token)
GET  /                   → Public endpoint
```

### Headers Format
```
Authorization: Bearer <your-jwt-token-here>
```

### Token Validation Steps
```
1. Check if token has 3 parts (header.payload.signature)
2. Verify signature matches secret key
3. Check if token is expired
4. Extract username from token
5. Load user from UserDetailsService
6. Compare token username with loaded user
7. Set authentication if all checks pass
```

