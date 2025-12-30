# How to Run the JWT Application - Step by Step

## 🚀 Step 1: Start the Application

### Option A: Using Maven (Command Line)
```powershell
cd C:\javaPracties\JwtExample
mvn spring-boot:run
```

### Option B: Using IDE (Eclipse/IntelliJ/VS Code)
1. Open the project in your IDE
2. Find `JwtExampleApplication.java`
3. Right-click → **Run As** → **Java Application**
4. Wait for: `Started JwtExampleApplication` in console

### Option C: Build and Run JAR
```powershell
mvn clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**✅ Success Indicator:**
You should see in console:
```
Started JwtExampleApplication in X.XXX seconds
Tomcat started on port(s): 9090 (http)
```

---

## 🌐 Step 2: Access the Application

### Public Endpoints (No Authentication Required):

1. **Root Page:**
   ```
   http://localhost:9090/
   ```
   - Shows welcome page with login link

2. **Login API (Use This for JWT):**
   ```
   POST http://localhost:9090/api/auth/login
   ```
   - This is the API endpoint to get JWT token
   - **NOT** the `/login` page (that's for form login)

---

## 🔑 Step 3: Get JWT Token (Using Postman)

### Setup Postman Request:

1. **Create New Request**
   - Method: **POST**
   - URL: `http://localhost:9090/api/auth/login`

2. **Set Headers:**
   - Go to **Headers** tab
   - Add: `Content-Type: application/json`

3. **Set Body:**
   - Go to **Body** tab
   - Select **raw** and **JSON**
   - Enter:
   ```json
   {
       "username": "jane@example.com",
       "password": "password123"
   }
   ```

4. **Send Request:**
   - Click **Send**
   - You should get response:
   ```json
   {
       "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzM1NDkzNzE3LCJleHAiOjE3MzU1ODAxMTd9.xxxxx",
       "username": "jane@example.com"
   }
   ```

5. **Copy the Token:**
   - Copy the entire `token` value (long string with dots)

---

## 🔒 Step 4: Use Token for Protected Endpoints

### Access Protected Endpoint:

1. **Create New Request**
   - Method: **GET**
   - URL: `http://localhost:9090/home/user`

2. **Add Authorization:**
   - Go to **Authorization** tab
   - Type: **Bearer Token**
   - Token: Paste the token you copied in Step 3
   - **OR** manually in Headers tab:
     - Key: `Authorization`
     - Value: `Bearer <your-token-here>`

3. **Send Request:**
   - Click **Send**
   - You should get user list as JSON response ✅

---

## 📋 Test Credentials

```
Username: jane@example.com
Password: password123

OR

Username: john@example.com
Password: password123
```

---

## 🌍 Available Endpoints

### Public Endpoints (No Token Required):
```
GET  /                          → Welcome page
POST /api/auth/login            → Get JWT token
```

### Protected Endpoints (Token Required):
```
GET  /home                      → Home page (HTML)
GET  /home/user                 → Get users list (JSON)
```

---

## 🐛 Troubleshooting

### Issue 1: "Access Denied" on `/login`
**Solution:** 
- Don't use `/login` page directly
- Use the API: `POST /api/auth/login` to get token
- The `/login` endpoint is for Spring Security form login (not used in JWT flow)

### Issue 2: Port 9090 Already in Use
**Solution:**
```powershell
# Find process using port 9090
netstat -ano | findstr :9090

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=9091
```

### Issue 3: 401 Unauthorized
**Possible Causes:**
1. ❌ No token provided
2. ❌ Token expired (login again)
3. ❌ Wrong token format
4. ❌ Missing "Bearer " prefix

**Solution:**
- Login again to get fresh token
- Make sure token has 3 parts: `xxx.yyy.zzz`
- Check Authorization header: `Bearer <token>`

### Issue 4: Application Won't Start
**Check:**
1. Java 17 installed? `java -version`
2. Maven installed? `mvn -version`
3. Port 9090 available?
4. Check console for error messages

---

## 📝 Quick Test Script (PowerShell)

```powershell
# Step 1: Login and get token
$loginResponse = Invoke-RestMethod -Uri "http://localhost:9090/api/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body '{"username":"jane@example.com","password":"password123"}'

$token = $loginResponse.token
Write-Host "Token: $token"

# Step 2: Use token to access protected endpoint
$headers = @{
    "Authorization" = "Bearer $token"
}

$users = Invoke-RestMethod -Uri "http://localhost:9090/home/user" `
    -Method Get `
    -Headers $headers

Write-Host "Users:"
$users | ConvertTo-Json
```

---

## ✅ Success Checklist

- [ ] Application starts without errors
- [ ] Can access `http://localhost:9090/`
- [ ] Can login via `POST /api/auth/login`
- [ ] Receive token in response
- [ ] Can access `GET /home/user` with token
- [ ] Receive user list as JSON

---

## 🎯 Quick Reference

| Action | Endpoint | Method | Auth Required |
|--------|----------|--------|---------------|
| Welcome Page | `/` | GET | No |
| Login (Get Token) | `/api/auth/login` | POST | No |
| Home Page | `/home` | GET | Yes (Token) |
| Get Users | `/home/user` | GET | Yes (Token) |

---

## 💡 Important Notes

1. **JWT is Stateless**: No session cookies needed
2. **Token in Header**: Always use `Authorization: Bearer <token>`
3. **Token Expires**: Default 24 hours, login again if expired
4. **Use API Endpoints**: Use `/api/auth/login` not `/login` page

---

## 🎬 Complete Flow Example

```
1. Start Application
   ↓
2. POST /api/auth/login
   Body: {username, password}
   ↓
3. Receive Token
   Response: {token: "xxx.yyy.zzz", username: "..."}
   ↓
4. GET /home/user
   Header: Authorization: Bearer xxx.yyy.zzz
   ↓
5. Receive Data
   Response: [{user1}, {user2}]
```

---

**Need Help?** Check the server console logs for detailed error messages!

