# JWT Cheatsheet - Hướng dẫn Nhanh

## 🚀 Quick Start

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user1",
    "email": "user1@gmail.com",
    "password": "password123",
    "fullName": "Nguyen Van A"
  }'
```

### 2. Login & Get Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user1@gmail.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "role": "USER",
  "expiresIn": 86400000
}
```

### 3. Use Token in Requests
```bash
# Copy token từ response ở trên

curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
```

---

## 📁 Files Created

| File | Location | Purpose |
|------|----------|---------|
| **pom.xml** | Modified | Added JWT dependencies (jjwt) |
| **JwtUtil.java** | `security/` | Token generation & validation |
| **JwtAuthenticationFilter.java** | `security/` | Intercept & validate tokens |
| **SecurityConfig.java** | `security/` | Register JWT filter |
| **LoginRequest.java** | `dto/` | Login request body |
| **LoginResponse.java** | `dto/` | Login response body |
| **AuthController.java** | `controller/` | Login/verify/me endpoints |
| **application.properties** | `resources/` | JWT configuration |
| **JWT_GUIDE.md** | `doc/` | Detailed documentation |

---

## 🔌 API Endpoints

```
POST   /api/users                    → Register user
POST   /api/auth/login               → Login & get token (NEW!)
POST   /api/auth/verify              → Verify token (NEW!)
GET    /api/auth/me                  → Get current user (NEW!)

GET    /api/products                 → Get all products
GET    /api/users/{id}               → Get user by ID
... (other existing endpoints)
```

---

## 🎯 JWT Structure

```
eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJpdGhhY2siLCJ1c2VySWQiOjEsInJvbGUiOiJVU0VSIiwiaWF0IjoxNjc3MDAwMDAwLCJleHAiOjE2NzcwODY0MDB9.abc...
│                                    │                                                                                                                              │
└─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘
                                HEADER                                          PAYLOAD                                                SIGNATURE
```

### Decode at [jwt.io](https://jwt.io)

**Header (Base64):**
```json
{
  "alg": "HS512",
  "typ": "JWT"
}
```

**Payload (Base64):**
```json
{
  "sub": "user1",
  "userId": 1,
  "role": "USER",
  "iat": 1616000000,
  "exp": 1616086400
}
```

**Signature:** HMACSHA512(Header.Payload, secret_key)

---

## 💻 Frontend Usage (React)

### Setup Axios Interceptor
```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Add token to every request
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default api;
```

### Login Component
```javascript
import api from './api';

function Login() {
  const handleLogin = async (email, password) => {
    try {
      const response = await api.post('/api/auth/login', {
        email,
        password
      });
      
      // Save token
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('userId', response.data.userId);
      
      console.log('Login success:', response.data.username);
      // Redirect to home or dashboard
    } catch (error) {
      console.error('Login failed:', error.response?.data);
    }
  };

  return (
    <form onSubmit={(e) => {
      e.preventDefault();
      const email = e.target.email.value;
      const password = e.target.password.value;
      handleLogin(email, password);
    }}>
      <input type="email" name="email" placeholder="Email" required />
      <input type="password" name="password" placeholder="Password" required />
      <button type="submit">Login</button>
    </form>
  );
}
```

### Get Protected Data
```javascript
async function getProducts() {
  try {
    const response = await api.get('/api/products');
    return response.data;
  } catch (error) {
    if (error.response?.status === 401) {
      console.log('Token expired or invalid');
      // Redirect to login
    }
  }
}
```

---

## ⏰ Configuration

**application.properties:**
```properties
jwt.secret=mySecretKeyForJwtTokenGenerationAndValidationPurposeOnly123456789...
jwt.expiration=86400000  # 24 hours (milliseconds)
```

**Change in production!**
- Use environment variables
- Use strong, random secret key
- Reduce expiration time if needed

---

## ❌ Common Errors & Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| `401 Unauthorized` | Wrong email/password | Check credentials |
| `Missing token` | No Authorization header | Add token to request |
| `Invalid token` | Token expired/tampered | Login again to get new token |
| `Token not found` | Malformed Authorization header | Use: `Authorization: Bearer <token>` |

---

## 🔒 Security Checklist

- ✅ Password hashed with BCrypt
- ✅ Token signed with HS512
- ✅ Token validation on every request
- ✅ Token expiration after 24 hours
- ⚠️ TODO: Change jwt.secret in production
- ⚠️ TODO: Use HTTPS in production
- ⚠️ TODO: Implement token refresh
- ⚠️ TODO: Add logout endpoint

---

## 📊 Request/Response Examples

### Register
```http
POST /api/users HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "username": "user1",
  "email": "user1@gmail.com",
  "password": "pass123",
  "fullName": "User One"
}

---

HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "fullName": "User One",
  "role": "USER"
}
```

### Login
```http
POST /api/auth/login HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "email": "user1@gmail.com",
  "password": "pass123"
}

---

HTTP/1.1 200 OK
Content-Type: application/json

{
  "token": "eyJhbGc...",
  "type": "Bearer",
  "userId": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "role": "USER",
  "expiresIn": 86400000
}
```

### Verify Token
```http
POST /api/auth/verify HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGc...

---

HTTP/1.1 200 OK
Content-Type: application/json

true
```

### Get Current User
```http
GET /api/auth/me HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGc...

---

HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "fullName": "User One",
  "role": "USER"
}
```

---

## 🧪 Test Flow

```bash
# 1. Register
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","password":"pass123"}'

# Save ID from response (let's say id=999)

# 2. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'

# Copy token: eyJhbGc...

# 3. Use token
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGc..."

# ✅ Should return user info
```

---

## 📚 Further Reading

- [JWT Official Site](https://jwt.io)
- [Spring Security Docs](https://spring.io/projects/spring-security)
- [jjwt GitHub](https://github.com/jwtk/jjwt)
- Full guide: `doc/JWT_GUIDE.md`
- Implementation details: `doc/JWT_IMPLEMENTATION.md`
