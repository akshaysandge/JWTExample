# JWT Authentication - Testing Guide

## How to Run the Application

### Method 1: Using Maven (Command Line)
```powershell
cd C:\javaPracties\JwtExample
mvn spring-boot:run
```

### Method 2: Using IDE
1. Right-click on `JwtExampleApplication.java`
2. Select "Run As" → "Java Application"

### Method 3: Build and Run JAR
```powershell
mvn clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## Application Details
- **Server Port**: 9090
- **Base URL**: http://localhost:9090

## Test Credentials
- **Username**: `jane@example.com` or `john@example.com`
- **Password**: `password123`

## Testing the Login API

### 1. Login Endpoint
**POST** `http://localhost:9090/api/auth/login`

**Request Body (JSON):**
```json
{
    "username": "jane@example.com",
    "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqYW5lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzM1NDkzNzE3LCJleHAiOjE3MzU1ODAxMTd9...",
    "username": "jane@example.com"
}
```

**Error Response (401 Unauthorized):**
- Invalid credentials will return 401 status

### 2. Using the Token

Once you get the token, use it to access protected endpoints:

**Header:**
```
Authorization: Bearer <your-token-here>
```

### 3. Testing Protected Endpoints

**GET** `http://localhost:9090/home/user`

**Headers:**
```
Authorization: Bearer <your-token-here>
```

**Success Response:**
```json
[
    {
        "userid": "1",
        "name": "John Doe",
        "email": "john@example.com",
        "password": "$2a$10$..."
    },
    {
        "userid": "2",
        "name": "Jane Smith",
        "email": "jane@example.com",
        "password": "$2a$10$..."
    }
]
```

## Testing with cURL

### Login Request
```bash
curl -X POST http://localhost:9090/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"jane@example.com\",\"password\":\"password123\"}"
```

### Access Protected Endpoint
```bash
curl -X GET http://localhost:9090/home/user \
  -H "Authorization: Bearer <your-token-here>"
```

## Testing with Postman

1. **Create Login Request:**
   - Method: POST
   - URL: `http://localhost:9090/api/auth/login`
   - Headers: `Content-Type: application/json`
   - Body (raw JSON):
     ```json
     {
         "username": "jane@example.com",
         "password": "password123"
     }
     ```

2. **Copy the token** from the response

3. **Create Protected Request:**
   - Method: GET
   - URL: `http://localhost:9090/home/user`
   - Headers: 
     - `Authorization: Bearer <paste-token-here>`

## Testing with Browser (JavaScript Console)

```javascript
// Login
fetch('http://localhost:9090/api/auth/login', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json'
    },
    body: JSON.stringify({
        username: 'jane@example.com',
        password: 'password123'
    })
})
.then(response => response.json())
.then(data => {
    console.log('Token:', data.token);
    // Use token for protected requests
    fetch('http://localhost:9090/home/user', {
        headers: {
            'Authorization': 'Bearer ' + data.token
        }
    })
    .then(response => response.json())
    .then(data => console.log('Users:', data));
});
```

## Expected Behavior

✅ **Valid Credentials**: Returns JWT token
❌ **Invalid Credentials**: Returns 401 Unauthorized
✅ **Valid Token**: Access to protected endpoints
❌ **Invalid/Expired Token**: Returns 401 Unauthorized
❌ **No Token**: Returns 401 Unauthorized

## Troubleshooting

1. **Port Already in Use**: Change port in `application.properties`
2. **Compilation Errors**: Run `mvn clean compile`
3. **Token Not Working**: Check if token is in `Bearer <token>` format
4. **401 Errors**: Verify credentials or token expiration

