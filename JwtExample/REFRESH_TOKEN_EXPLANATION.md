# Refresh Token - Complete Explanation

## 🔑 What is a Refresh Token?

A **Refresh Token** is a long-lived token used to obtain new **Access Tokens** without requiring the user to log in again.

### Key Differences

| Feature | Access Token | Refresh Token |
|---------|-------------|---------------|
| **Lifetime** | Short (15-30 minutes) | Long (7-30 days) |
| **Purpose** | Access protected resources | Get new access tokens |
| **Frequency** | Sent with every request | Used only when access token expires |
| **Storage** | Memory/localStorage | Secure storage (HttpOnly cookie) |
| **Revocation** | Expires naturally | Can be revoked on server |

---

## 🎯 Why Use Refresh Tokens?

### Problem with Only Access Tokens:
```
❌ Long-lived access token (24 hours):
   - If stolen, attacker has access for 24 hours
   - Cannot revoke easily (stateless)
   - Security risk

✅ Short-lived access token (15 min) + Refresh token:
   - If access token stolen → expires in 15 min
   - Refresh token stored securely
   - Can revoke refresh token on server
   - Better security + Better UX
```

### Benefits:
1. **Better Security**: Short-lived access tokens limit damage if stolen
2. **Revocable**: Can invalidate refresh token on logout/security breach
3. **Better UX**: User doesn't need to login frequently
4. **Granular Control**: Can track device/session separately

---

## 🔄 How Refresh Token Works

### Complete Flow:

```
┌─────────────────────────────────────────────────────────┐
│                    Initial Login                         │
└─────────────────────────────────────────────────────────┘

1. User logs in with credentials
   ↓
2. Server validates credentials
   ↓
3. Server generates:
   ├─ Access Token (short-lived: 15 min)
   └─ Refresh Token (long-lived: 7 days)
   ↓
4. Client receives both tokens
   ↓
5. Client stores:
   ├─ Access Token → Memory/localStorage (for API calls)
   └─ Refresh Token → HttpOnly Cookie (secure storage)

┌─────────────────────────────────────────────────────────┐
│              Using Access Token                          │
└─────────────────────────────────────────────────────────┘

6. Client makes API request with Access Token
   ↓
7. Server validates Access Token
   ↓
8. If valid → Request succeeds ✅
   If expired → Go to step 9

┌─────────────────────────────────────────────────────────┐
│           Access Token Expired                          │
└─────────────────────────────────────────────────────────┘

9. Client detects Access Token expired (401 response)
   ↓
10. Client automatically calls Refresh Token endpoint
    POST /api/auth/refresh
    {
      "refreshToken": "xxx..."
    }
    ↓
11. Server validates Refresh Token:
    ├─ Check if token exists in database
    ├─ Check if token is not revoked
    ├─ Check if token is not expired
    └─ Check if token matches user
    ↓
12. If valid:
    ├─ Generate new Access Token
    ├─ Optionally rotate Refresh Token (security best practice)
    └─ Return new tokens
    ↓
13. Client updates Access Token
    ↓
14. Retry original request with new Access Token ✅
```

---

## 🏗️ Implementation Architecture

### Database Schema (for Refresh Tokens)

```sql
CREATE TABLE refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(255) NOT NULL,
    token VARCHAR(500) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_token (token)
);
```

### Components Needed:

1. **RefreshToken Entity/Model**
2. **RefreshTokenRepository**
3. **RefreshTokenService**
4. **RefreshTokenController** (endpoint)
5. **Updated AuthenticationService** (returns both tokens)
6. **Token Refresh Logic**

---

## 📝 Step-by-Step Implementation

### Step 1: Create RefreshToken Model

```java
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String token;
    
    @Column(nullable = false)
    private String username;
    
    @Column(nullable = false)
    private Date expiryDate;
    
    private boolean revoked = false;
    
    // Getters, Setters, Constructors
}
```

### Step 2: Create RefreshTokenService

```java
@Service
public class RefreshTokenService {
    
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    
    @Value("${jwt.refresh.expiration}")
    private Long refreshTokenExpiration;
    
    // Generate refresh token
    public RefreshToken generateRefreshToken(String username) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUsername(username);
        refreshToken.setExpiryDate(new Date(
            System.currentTimeMillis() + refreshTokenExpiration
        ));
        refreshToken.setRevoked(false);
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    // Validate refresh token
    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository
            .findByToken(token)
            .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        
        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }
        
        if (refreshToken.getExpiryDate().before(new Date())) {
            throw new RuntimeException("Refresh token has expired");
        }
        
        return refreshToken;
    }
    
    // Revoke refresh token (on logout)
    public void revokeRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository
            .findByToken(token)
            .orElseThrow(() -> new RuntimeException("Token not found"));
        
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
    
    // Revoke all tokens for a user (on password change, etc.)
    public void revokeAllUserTokens(String username) {
        List<RefreshToken> tokens = refreshTokenRepository
            .findByUsername(username);
        
        tokens.forEach(token -> {
            token.setRevoked(true);
        });
        
        refreshTokenRepository.saveAll(tokens);
    }
}
```

### Step 3: Update JWTResponse DTO

```java
public class JWTResponse {
    private String accessToken;
    private String refreshToken;  // Add this
    private String username;
    private String tokenType = "Bearer";
    
    // Constructors, Getters, Setters
}
```

### Step 4: Update AuthenticationService

```java
@Service
public class AuthenticationService {
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    public JWTResponse login(JWTRequest request) {
        // Authenticate user
        doAuthenticate(request.getUsername(), request.getPassword());
        
        // Load user details
        UserDetails userDetails = userDetailsService
            .loadUserByUsername(request.getUsername());
        
        // Generate access token
        String accessToken = jwtHelper.generateToken(userDetails);
        
        // Generate refresh token
        RefreshToken refreshToken = refreshTokenService
            .generateRefreshToken(userDetails.getUsername());
        
        // Return both tokens
        return new JWTResponse(
            accessToken,
            refreshToken.getToken(),
            userDetails.getUsername()
        );
    }
}
```

### Step 5: Create Refresh Token Endpoint

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Autowired
    private JwtHelper jwtHelper;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @PostMapping("/refresh")
    public ResponseEntity<JWTResponse> refreshToken(
            @RequestBody RefreshTokenRequest request) {
        
        try {
            // Validate refresh token
            RefreshToken refreshToken = refreshTokenService
                .validateRefreshToken(request.getRefreshToken());
            
            // Get user details
            UserDetails userDetails = userDetailsService
                .loadUserByUsername(refreshToken.getUsername());
            
            // Generate new access token
            String newAccessToken = jwtHelper.generateToken(userDetails);
            
            // Optionally rotate refresh token (security best practice)
            refreshTokenService.revokeRefreshToken(request.getRefreshToken());
            RefreshToken newRefreshToken = refreshTokenService
                .generateRefreshToken(refreshToken.getUsername());
            
            // Return new tokens
            JWTResponse response = new JWTResponse(
                newAccessToken,
                newRefreshToken.getToken(),
                userDetails.getUsername()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
```

### Step 6: Update SecurityConfig

```java
// Add refresh endpoint to public endpoints
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/", "/login", "/api/auth/**").permitAll()
    // ... rest of config
)
```

---

## 🔐 Security Best Practices

### 1. **Token Rotation**
```java
// When refreshing, revoke old token and issue new one
refreshTokenService.revokeRefreshToken(oldToken);
RefreshToken newToken = refreshTokenService.generateRefreshToken(username);
```

**Why**: If refresh token is stolen, old one becomes invalid

### 2. **Secure Storage**
```javascript
// ❌ BAD: Store in localStorage
localStorage.setItem('refreshToken', token); // XSS vulnerable

// ✅ GOOD: Store in HttpOnly Cookie
// Set-Cookie: refreshToken=xxx; HttpOnly; Secure; SameSite=Strict
```

### 3. **Token Expiration**
```properties
# application.properties
jwt.expiration=900000          # Access token: 15 minutes
jwt.refresh.expiration=604800000  # Refresh token: 7 days
```

### 4. **Revocation on Security Events**
```java
// On password change
refreshTokenService.revokeAllUserTokens(username);

// On logout
refreshTokenService.revokeRefreshToken(token);

// On suspicious activity
refreshTokenService.revokeAllUserTokens(username);
```

### 5. **Rate Limiting**
```java
// Limit refresh token requests
@RateLimiter(name = "refreshToken")
public ResponseEntity<JWTResponse> refreshToken(...) {
    // ...
}
```

---

## 📊 Complete Flow Diagram

```
┌─────────────────────────────────────────────────────────┐
│                    Login Flow                           │
└─────────────────────────────────────────────────────────┘

User Login
    ↓
Server Validates
    ↓
Generate:
├─ Access Token (15 min)
└─ Refresh Token (7 days) → Save to DB
    ↓
Return Both Tokens
    ↓
Client Stores:
├─ Access Token → Memory
└─ Refresh Token → HttpOnly Cookie

┌─────────────────────────────────────────────────────────┐
│                 Normal API Request                      │
└─────────────────────────────────────────────────────────┘

API Request with Access Token
    ↓
Token Valid? 
    ├─ Yes → Request Succeeds ✅
    └─ No (Expired) → 401 Unauthorized

┌─────────────────────────────────────────────────────────┐
│              Token Refresh Flow                         │
└─────────────────────────────────────────────────────────┘

401 Response (Token Expired)
    ↓
Client Calls /api/auth/refresh
    ↓
Server Validates Refresh Token:
├─ Exists in DB?
├─ Not revoked?
├─ Not expired?
└─ Matches user?
    ↓
If Valid:
├─ Revoke old refresh token
├─ Generate new access token
├─ Generate new refresh token
└─ Return new tokens
    ↓
Client Updates Tokens
    ↓
Retry Original Request ✅
```

---

## 🎯 Interview Questions on Refresh Tokens

### Q1: Why do we need refresh tokens when we have access tokens?

**Answer:**
- **Security**: Access tokens are short-lived (15-30 min). If stolen, damage is limited.
- **Revocability**: Refresh tokens can be stored in DB and revoked (logout, security breach).
- **UX**: Users don't need to login frequently.
- **Granular Control**: Can track sessions/devices separately.

### Q2: Where should refresh tokens be stored?

**Answer:**
- **Server-side**: Database (for revocation)
- **Client-side**: HttpOnly Cookie (most secure)
  - Prevents XSS attacks
  - Automatically sent with requests
  - Cannot be accessed via JavaScript

**NOT in:**
- ❌ localStorage (XSS vulnerable)
- ❌ sessionStorage (cleared on tab close)
- ❌ Regular cookie (accessible via JavaScript)

### Q3: What is token rotation?

**Answer:**
When refreshing tokens, revoke the old refresh token and issue a new one.

**Benefits:**
- If refresh token is stolen, old one becomes invalid
- Limits window of attack
- Better security

**Implementation:**
```java
// Revoke old token
refreshTokenService.revokeRefreshToken(oldToken);

// Generate new token
RefreshToken newToken = refreshTokenService.generateRefreshToken(username);
```

### Q4: How do you handle refresh token expiration?

**Answer:**
1. **Client-side**: Check expiration before using
2. **Server-side**: Validate expiration in refresh endpoint
3. **If expired**: Force user to login again
4. **UX**: Show "Session expired, please login" message

```java
if (refreshToken.getExpiryDate().before(new Date())) {
    throw new TokenExpiredException("Refresh token expired");
    // Force user to login
}
```

### Q5: What happens on logout with refresh tokens?

**Answer:**
1. **Revoke refresh token** in database
2. **Delete token** from client storage
3. **Access token** expires naturally (short-lived)

```java
@PostMapping("/logout")
public void logout(@CookieValue("refreshToken") String token) {
    refreshTokenService.revokeRefreshToken(token);
    // Client deletes access token
}
```

### Q6: How do you prevent refresh token reuse?

**Answer:**
**Token Rotation**: Always issue new refresh token and revoke old one.

```java
// On refresh
1. Validate old refresh token
2. Revoke old refresh token
3. Generate new refresh token
4. Return new tokens
```

If old token is reused → Already revoked → Rejected

---

## 💡 Key Takeaways

1. **Access Token**: Short-lived, used for API calls
2. **Refresh Token**: Long-lived, used to get new access tokens
3. **Storage**: Refresh token in HttpOnly cookie + Database
4. **Rotation**: Always rotate refresh tokens on use
5. **Revocation**: Can revoke refresh tokens (unlike stateless access tokens)
6. **Security**: Better than long-lived access tokens alone

---

## 🔗 Next Steps

Would you like me to implement the refresh token mechanism in your codebase? I can:
1. Create RefreshToken entity
2. Add database support
3. Implement refresh token service
4. Add refresh endpoint
5. Update login to return both tokens

