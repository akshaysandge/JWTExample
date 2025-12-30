# JWT Authentication - How It Works & Interview Questions

## 📚 How JWT Authentication Works in This Application

### Overview
JWT (JSON Web Token) is a stateless authentication mechanism. Instead of storing session data on the server, all authentication information is encoded in a token that the client sends with each request.

---

## 🔄 Complete Authentication Flow

### Step 1: User Login Request
```
POST /api/auth/login
Content-Type: application/json

{
    "username": "jane@example.com",
    "password": "password123"
}
```

**What Happens:**
1. `AuthController` receives the request
2. `AuthenticationService.login()` is called
3. `AuthenticationManager` validates credentials (username/password)
4. If valid, `JwtHelper.generateToken()` creates a JWT token
5. Token is returned to client

### Step 2: Token Generation (JwtHelper)
```java
JWT Token Structure: header.payload.signature
```

**Token Contains:**
- **Header**: Algorithm used (HS256)
- **Payload**: 
  - `sub` (subject): username
  - `iat` (issued at): timestamp
  - `exp` (expiration): timestamp
- **Signature**: HMAC SHA256 hash of header + payload + secret key

**Example Token:**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzM1NDkzNzE3LCJleHAiOjE3MzU1ODAxMTd9.xxxxx
```

### Step 3: Client Stores Token
- Client receives token in response
- Stores it (localStorage, sessionStorage, or memory)
- Includes it in subsequent requests

### Step 4: Protected Request
```
GET /home/user
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**What Happens:**
1. `JwtAuthenticationFilter` intercepts the request
2. Extracts token from `Authorization` header
3. Validates token format (3 parts separated by dots)
4. Extracts username from token using `JwtHelper.getUsernameFromToken()`
5. Loads user details from `UserDetailsService`
6. Validates token signature and expiration
7. Sets authentication in `SecurityContext`
8. Request proceeds to controller

### Step 5: Authorization Check
- Spring Security checks if user is authenticated
- If authenticated → request succeeds
- If not authenticated → `JwtAuthoniticationEntryPoint` returns 401

---

## 🏗️ Architecture Components

### 1. **JwtHelper** (Token Utility)
**Responsibilities:**
- Generate JWT tokens
- Extract claims (username, expiration)
- Validate token signature and expiration
- Parse token structure

**Key Methods:**
```java
generateToken(UserDetails) → Creates JWT
getUsernameFromToken(String) → Extracts username
validateToken(String, UserDetails) → Validates token
isTokenExpired(String) → Checks expiration
```

### 2. **JwtAuthenticationFilter** (Request Interceptor)
**Responsibilities:**
- Intercepts every HTTP request
- Extracts JWT from Authorization header
- Validates and authenticates user
- Sets SecurityContext

**Flow:**
```
Request → Filter → Extract Token → Validate → Set Authentication → Continue
```

### 3. **AuthenticationService** (Business Logic)
**Responsibilities:**
- Authenticate user credentials
- Generate JWT token after successful login
- Handle authentication exceptions

### 4. **SecurityConfig** (Configuration)
**Responsibilities:**
- Configure security filter chain
- Define public vs protected endpoints
- Set up JWT filter in the chain
- Configure stateless sessions

### 5. **JwtAuthoniticationEntryPoint** (Error Handler)
**Responsibilities:**
- Handle unauthorized access attempts
- Return 401 response with error message

---

## 🔐 Security Features

### 1. **Token Signing**
- Uses HMAC SHA256 algorithm
- Secret key stored in `application.properties`
- Signature prevents token tampering

### 2. **Token Expiration**
- Default: 24 hours (86400000 ms)
- Expired tokens are rejected
- Forces re-authentication

### 3. **Stateless Authentication**
- No server-side session storage
- All info in token
- Scalable across multiple servers

### 4. **Password Encryption**
- BCrypt password hashing
- Passwords never stored in plain text

---

## ❓ Common Interview Questions & Answers

### 1. **What is JWT and why use it?**

**Answer:**
JWT (JSON Web Token) is a compact, URL-safe token format for securely transmitting information between parties. It consists of three parts: header, payload, and signature.

**Why use JWT:**
- **Stateless**: No server-side session storage needed
- **Scalable**: Works across multiple servers without shared session store
- **Self-contained**: All user info in the token
- **Standard**: Industry-standard format (RFC 7519)
- **Flexible**: Can include custom claims

---

### 2. **Explain the three parts of a JWT token**

**Answer:**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIn0.xxxxx
   [Header]              [Payload]                    [Signature]
```

1. **Header**: Contains algorithm and token type
   ```json
   {
     "alg": "HS256",
     "typ": "JWT"
   }
   ```

2. **Payload**: Contains claims (user data)
   ```json
   {
     "sub": "jane@example.com",
     "iat": 1735493717,
     "exp": 1735580117
   }
   ```

3. **Signature**: HMAC SHA256 hash
   ```
   HMACSHA256(
     base64UrlEncode(header) + "." + base64UrlEncode(payload),
     secret
   )
   ```

---

### 3. **How does JWT authentication work in Spring Boot?**

**Answer:**
1. User logs in with credentials
2. Server validates credentials
3. Server generates JWT token with user info
4. Client stores token
5. Client sends token in `Authorization: Bearer <token>` header
6. `JwtAuthenticationFilter` intercepts request
7. Filter validates token and extracts user info
8. Sets authentication in `SecurityContext`
9. Request proceeds if authenticated

---

### 4. **What is the difference between authentication and authorization?**

**Answer:**
- **Authentication**: Verifying WHO you are (login)
  - Example: Username/password validation
  - In JWT: Token validation

- **Authorization**: Verifying WHAT you can do (permissions)
  - Example: Checking if user has ROLE_ADMIN
  - In Spring: `@PreAuthorize`, `hasRole()`

---

### 5. **How do you handle token expiration?**

**Answer:**
```java
// Check expiration
private Boolean isTokenExpired(String token) {
    Date expiration = getExpirationDateFromToken(token);
    return expiration.before(new Date());
}

// In filter
if (isTokenExpired(token)) {
    throw new TokenExpiredException();
}
```

**Client-side:**
- Check expiration before sending request
- Implement refresh token mechanism
- Redirect to login if expired

---

### 6. **What is a refresh token and why use it?**

**Answer:**
Refresh token is a long-lived token used to get new access tokens without re-authentication.

**Why:**
- Access tokens are short-lived (15-30 min)
- Refresh tokens are long-lived (7-30 days)
- Better security: If access token is stolen, it expires quickly
- Better UX: User doesn't need to login frequently

**Flow:**
```
1. Login → Get access token + refresh token
2. Access token expires
3. Use refresh token to get new access token
4. Continue using application
```

---

### 7. **How do you secure JWT tokens?**

**Answer:**
1. **HTTPS Only**: Always use HTTPS in production
2. **Strong Secret Key**: Use long, random secret (64+ characters)
3. **Token Expiration**: Set reasonable expiration times
4. **HttpOnly Cookies**: Store tokens in HttpOnly cookies (prevents XSS)
5. **Token Rotation**: Implement refresh token rotation
6. **Blacklisting**: Maintain blacklist for revoked tokens (if needed)
7. **Secure Storage**: Don't store in localStorage (XSS risk), use HttpOnly cookies

---

### 8. **What is the SecurityContext in Spring Security?**

**Answer:**
`SecurityContext` holds authentication information for the current request.

```java
// Get current user
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String username = auth.getName();

// Set authentication
SecurityContextHolder.getContext().setAuthentication(authentication);
```

**Thread-local storage**: Each thread has its own SecurityContext

---

### 9. **Explain the Spring Security Filter Chain**

**Answer:**
Spring Security uses a chain of filters to process requests:

```
Request → FilterChainProxy
  → JwtAuthenticationFilter (our custom filter)
  → UsernamePasswordAuthenticationFilter
  → AuthorizationFilter
  → Controller
```

**Order matters**: Filters execute in order
- JWT filter must run before authorization checks
- Configured in `SecurityConfig` with `addFilterBefore()`

---

### 10. **What happens if JWT token is stolen?**

**Answer:**
**Immediate Risks:**
- Attacker can impersonate user until token expires
- Access to user's resources

**Mitigation Strategies:**
1. **Short Expiration**: Limit token lifetime (15-30 min)
2. **Refresh Tokens**: Separate long-lived refresh tokens
3. **Token Blacklisting**: Maintain revoked token list
4. **HTTPS**: Prevent token interception
5. **Device Fingerprinting**: Track device/browser
6. **Rate Limiting**: Limit requests per token
7. **Audit Logging**: Log all token usage

---

### 11. **How do you implement logout with JWT?**

**Answer:**
Since JWT is stateless, logout is tricky:

**Option 1: Token Blacklist**
```java
// Store revoked tokens in Redis/cache
@PostMapping("/logout")
public void logout(@RequestHeader("Authorization") String token) {
    String jwt = extractToken(token);
    tokenBlacklist.add(jwt); // Add to blacklist
}

// In filter
if (tokenBlacklist.contains(token)) {
    throw new InvalidTokenException();
}
```

**Option 2: Short-lived Tokens**
- Use very short expiration (5-15 min)
- Client deletes token on logout
- Token expires naturally

**Option 3: Token Versioning**
- Store token version in database
- Increment version on logout
- Reject tokens with old version

---

### 12. **What is the difference between JWT and Session-based authentication?**

**Answer:**

| Feature | JWT | Session |
|---------|-----|---------|
| **Storage** | Client-side (token) | Server-side (session store) |
| **Scalability** | Excellent (stateless) | Requires shared session store |
| **Performance** | No DB lookup needed | DB lookup per request |
| **Mobile Support** | Excellent | Limited |
| **Token Size** | Larger (all data in token) | Small (just session ID) |
| **Revocation** | Difficult (stateless) | Easy (delete session) |
| **Security** | Depends on implementation | Server-controlled |

---

### 13. **How do you handle CORS with JWT?**

**Answer:**
```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setExposedHeaders(Arrays.asList("Authorization"));
        config.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

---

### 14. **What are JWT claims and standard claims?**

**Answer:**
Claims are key-value pairs in the JWT payload.

**Standard Claims (RFC 7519):**
- `iss` (issuer): Who issued the token
- `sub` (subject): User identifier
- `aud` (audience): Who the token is for
- `exp` (expiration): Token expiration time
- `iat` (issued at): When token was issued
- `nbf` (not before): Token not valid before this time
- `jti` (JWT ID): Unique token identifier

**Custom Claims:**
```java
Map<String, Object> claims = new HashMap<>();
claims.put("role", "ADMIN");
claims.put("department", "IT");
```

---

### 15. **How do you test JWT authentication?**

**Answer:**

**Unit Tests:**
```java
@Test
public void testTokenGeneration() {
    UserDetails user = userDetailsService.loadUserByUsername("jane@example.com");
    String token = jwtHelper.generateToken(user);
    assertNotNull(token);
    assertEquals(3, token.split("\\.").length);
}

@Test
public void testTokenValidation() {
    String token = jwtHelper.generateToken(user);
    assertTrue(jwtHelper.validateToken(token, user));
}
```

**Integration Tests:**
```java
@Test
public void testProtectedEndpoint() {
    String token = loginAndGetToken();
    
    mockMvc.perform(get("/home/user")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
}
```

---

## 🎯 Key Takeaways for Interviews

1. **Understand the Flow**: Login → Token Generation → Token Validation → Authorization
2. **Know the Components**: Filter, Helper, Service, Config
3. **Security Concerns**: Token expiration, HTTPS, storage, revocation
4. **Trade-offs**: Stateless vs Stateful, Scalability vs Control
5. **Best Practices**: Short-lived tokens, refresh tokens, secure storage

---

## 📝 Code Snippets to Remember

### Token Generation
```java
String token = Jwts.builder()
    .setSubject(username)
    .setIssuedAt(new Date())
    .setExpiration(new Date(System.currentTimeMillis() + expiration))
    .signWith(secretKey)
    .compact();
```

### Token Validation
```java
Claims claims = Jwts.parserBuilder()
    .setSigningKey(secretKey)
    .build()
    .parseClaimsJws(token)
    .getBody();
```

### Setting Authentication
```java
UsernamePasswordAuthenticationToken auth = 
    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
SecurityContextHolder.getContext().setAuthentication(auth);
```

---

## 🔗 Additional Resources

- **JWT.io**: https://jwt.io (Token decoder)
- **Spring Security Docs**: https://spring.io/projects/spring-security
- **RFC 7519**: JWT Specification

