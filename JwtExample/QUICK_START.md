# Quick Start Guide - JWT Authentication

## ⚠️ Important: Get Token First!

You **MUST** get a valid JWT token from the login endpoint before accessing protected endpoints.

## Step-by-Step Instructions

### Step 1: Login to Get JWT Token

**Request:**
```
POST http://localhost:9090/api/auth/login
Content-Type: application/json
```

**Body:**
```json
{
    "username": "jane@example.com",
    "password": "password123"
}
```

**Expected Response (200 OK):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzM1NDkzNzE3LCJleHAiOjE3MzU1ODAxMTd9.xxxxx",
    "username": "jane@example.com"
}
```

**⚠️ Note:** The token should look like: `eyJhbGci...xxxxx.yyyyy.zzzzz` (three parts separated by dots)

### Step 2: Copy the Token

Copy the entire `token` value from the response. It will be a long string with dots.

### Step 3: Use Token for Protected Endpoints

**Request:**
```
GET http://localhost:9090/home/user
Authorization: Bearer <paste-the-full-token-here>
```

**Important:** 
- Include the word "Bearer" followed by a space
- Then paste the complete token (all three parts with dots)

## Common Issues

### ❌ Error: 401 Unauthorized

**Possible Causes:**
1. **No token provided** - You need to login first
2. **Invalid token format** - Token should have 3 parts: `xxx.yyy.zzz`
3. **Token expired** - Login again to get a new token
4. **Wrong Authorization header format** - Must be: `Bearer <token>`

### ✅ Correct Token Format

A valid JWT token looks like this:
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzM1NDkzNzE3LCJleHAiOjE3MzU1ODAxMTd9.xxxxx
```

It has **three parts separated by dots (.)**

### ❌ Wrong Token Format

This is NOT a valid JWT:
```
JSPxGcgmBEV-B9NcAOFPAYzLbGOg
```

## Testing in Postman

### 1. Create Login Request
- **Method:** POST
- **URL:** `http://localhost:9090/api/auth/login`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (raw JSON):**
  ```json
  {
      "username": "jane@example.com",
      "password": "password123"
  }
  ```
- **Click Send**
- **Copy the token** from the response

### 2. Create Protected Request
- **Method:** GET
- **URL:** `http://localhost:9090/home/user`
- **Go to Authorization tab**
- **Type:** Bearer Token
- **Token:** Paste the FULL token (the long string with dots)
- **Click Send**

## Test Credentials

- **Username:** `jane@example.com` or `john@example.com`
- **Password:** `password123`

## Example cURL Commands

```bash
# Step 1: Login and save token
TOKEN=$(curl -X POST http://localhost:9090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"jane@example.com","password":"password123"}' \
  | jq -r '.token')

# Step 2: Use token
curl -X GET http://localhost:9090/home/user \
  -H "Authorization: Bearer $TOKEN"
```

## Still Getting 401?

1. ✅ Make sure the application is running on port 9090
2. ✅ Login first to get a valid token
3. ✅ Use the complete token (all parts with dots)
4. ✅ Include "Bearer " before the token in Authorization header
5. ✅ Check server logs for error messages

