# JWT Authentication Implementation - Hướng dẫn Chi tiết

## 🔐 JWT là gì?

**JWT (JSON Web Token)** là một chuỗi token mã hóa được sử dụng để xác thực người dùng trong ứng dụng web.

Cấu trúc: `Header.Payload.Signature`

Ví dụ:
```
eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMSIsInVzZXJJZCI6MSwiYWRkIjoiMiJ9.xyz...
```

### Các phần của JWT:

1. **Header** (Base64 URL encoded)
```json
{
  "alg": "HS512",
  "typ": "JWT"
}
```

2. **Payload** (Base64 URL encoded)
```json
{
  "sub": "user1",
  "userId": 1,
  "role": "USER",
  "iat": 1234567890,
  "exp": 1234654290
}
```

3. **Signature** (HMAC-SHA512)
```
HMACSHA512(
  Base64URL(Header) + "." + Base64URL(Payload),
  secret_key
)
```

---

## 🎯 Quy trình hoạt động

```
┌─────────────────────────────────────────────────────────────┐
│                        AUTHENTICATION FLOW                  │
└─────────────────────────────────────────────────────────────┘

1. USER REGISTRATION
   POST /api/users
   {
     "username": "user1",
     "email": "user1@gmail.com",
     "password": "plaintext123"
   }
   ↓
   Backend: Mã hóa password với BCryptPasswordEncoder
   ✅ User được lưu vào database

2. USER LOGIN
   POST /api/auth/login
   {
     "email": "user1@gmail.com",
     "password": "plaintext123"
   }
   ↓
   Backend:
   - Tìm user theo email
   - So sánh password với hashed password (BCrypt)
   - Nếu đúng → Tạo JWT token
   ✅ Trả token cho frontend

3. JWT TOKEN GENERATION (Bên trong JwtUtil.generateToken)
   {
     "sub": "user1",
     "userId": 1,
     "role": "USER",
     "iat": 1616000000,
     "exp": 1616086400  // Hết hạn sau 24h
   }
   ↓
   Ký với SECRET KEY bằng HS512 algorithm
   ✅ Trả JWT token: "eyJhbGc..."

4. FRONTEND LƯỚI TOKEN
   - localStorage.setItem('token', response.token)
   - hoặc sessionStorage.setItem('token', response.token)

5. SEND REQUEST VỚI TOKEN
   GET /api/users
   Headers: {
     "Authorization": "Bearer eyJhbGc..."
   }
   ↓
   JwtAuthenticationFilter nhận được request

6. JWT VALIDATION (JwtAuthenticationFilter)
   - Trích token từ "Authorization: Bearer <token>"
   - Kiểm tra chữ ký (HMAC-SHA512)
   - Kiểm tra token còn hạn không
   - Nếu hợp lệ → Lấy userId, username, role từ payload
   - Attach vào request attributes

7. CONTROLLER PROCESS
   - Đọc userId từ request attributes
   - Thực hiện logic business
   - Trả response

8. RESPONSE HANDLER
   - Frontend nhận response
   - Client có thể lấy user info từ token decoded
```

---

## 📋 API Endpoints

### 1. Register (Tạo tài khoản)
```bash
POST /api/users
Content-Type: application/json

{
  "username": "user1",
  "email": "user1@gmail.com",
  "password": "plaintext123",
  "fullName": "Nguyen Van A",
  "phone": "0900000001",
  "address": "Hue"
}
```

Response (201 Created):
```json
{
  "id": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "password": "$2a$10$...", // Hashed password
  "fullName": "Nguyen Van A",
  "phone": "0900000001",
  "address": "Hue",
  "role": "USER"
}
```

---

### 2. Login (Đăng nhập)
```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "user1@gmail.com",
  "password": "plaintext123"
}
```

Response (200 OK):
```json
{
  "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMSIsInVzZXJJZCI6MSwiYWRkIjoiVVNFUiJ9.xyz...",
  "type": "Bearer",
  "userId": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "role": "USER",
  "expiresIn": 86400000
}
```

---

### 3. Verify Token (Kiểm tra token)
```bash
POST /api/auth/verify
Authorization: Bearer eyJhbGc...
```

Response (200 OK):
```json
true
```

---

### 4. Get Current User (Lấy thông tin user từ token)
```bash
GET /api/auth/me
Authorization: Bearer eyJhbGc...
```

Response (200 OK):
```json
{
  "id": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "fullName": "Nguyen Van A",
  "phone": "0900000001",
  "address": "Hue",
  "role": "USER"
}
```

---

## 🛠️ File Structure

```
backend/
├── security/
│   ├── SecurityConfig.java         # Cấu hình security
│   ├── JwtUtil.java                # Tạo & xác thực JWT token
│   └── JwtAuthenticationFilter.java # Filter kiểm tra token
├── controller/
│   └── AuthController.java         # Login, verify, get me
├── dto/
│   ├── LoginRequest.java           # Login request body
│   └── LoginResponse.java          # Login response body
└── resources/
    └── application.properties      # JWT configuration
```

---

## 🔑 Key Classes

### JwtUtil.java
- `generateToken(userId, username, role)` - Tạo JWT token
- `isTokenValid(token)` - Kiểm tra token hợp lệ
- `getUserIdFromToken(token)` - Lấy userId
- `getRoleFromToken(token)` - Lấy role
- `getClaimsFromToken(token)` - Lấy toàn bộ claims

### JwtAuthenticationFilter.java
- `doFilterInternal()` - Kiểm tra token trên mỗi request
- `extractTokenFromRequest()` - Trích token từ Authorization header

### AuthController.java
- `login()` - POST /api/auth/login → Tạo JWT token
- `verifyToken()` - POST /api/auth/verify → Kiểm tra token
- `getCurrentUser()` - GET /api/auth/me → Lấy user info

---

## 🔐 Configuration (application.properties)

```properties
# JWT Secret Key (Thay đổi value này trong production!)
jwt.secret=mySecretKeyForJwtTokenGenerationAndValidationPurposeOnly123456789ThisIsALongKeyForHS512Algorithm

# JWT Expiration Time (86400000 ms = 24 giờ)
jwt.expiration=86400000
```

⚠️ **QUAN TRỌNG**: Trong production, thay đổi `jwt.secret` thành một key dài và bảo mật!

---

## 📱 Frontend Usage (React)

### 1. Save token sau khi login
```javascript
// Login
const response = await axios.post('http://localhost:8080/api/auth/login', {
  email: 'user1@gmail.com',
  password: 'plaintext123'
});

// Lưu token
localStorage.setItem('token', response.data.token);
```

### 2. Send request với token
```javascript
// Set token vào header
const token = localStorage.getItem('token');
const config = {
  headers: {
    'Authorization': `Bearer ${token}`
  }
};

// Gửi request
const products = await axios.get('http://localhost:8080/api/products', config);
```

### 3. Interceptor để tự động attach token
```javascript
// axios.js
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080'
});

// Request interceptor
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

export default api;
```

---

## 🧪 Test với Postman

### Test 1: Register
```
POST http://localhost:8080/api/users
Body (JSON):
{
  "username": "testuser",
  "email": "test@gmail.com",
  "password": "password123"
}
```

### Test 2: Login
```
POST http://localhost:8080/api/auth/login
Body (JSON):
{
  "email": "test@gmail.com",
  "password": "password123"
}
```

Copy token từ response

### Test 3: Verify Token
```
POST http://localhost:8080/api/auth/verify
Headers:
  Authorization: Bearer <paste_token_here>
```

### Test 4: Get Current User
```
GET http://localhost:8080/api/auth/me
Headers:
  Authorization: Bearer <paste_token_here>
```

---

## ⚠️ Error Responses

### Invalid Email/Password
```json
{
  "timestamp": "2024-03-22T10:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid email or password"
}
```

### Missing Token
```json
{
  "timestamp": "2024-03-22T10:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing token"
}
```

### Invalid Token
```json
{
  "timestamp": "2024-03-22T10:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid token"
}
```

---

## 🔄 Token Lifecycle

1. **Creation** - User login thành công
2. **Assignment** - JWT token được trả về cho client
3. **Storage** - Client lưu token (localStorage/sessionStorage)
4. **Validation** - Mỗi request gửi token trong Authorization header
5. **Attack** - JwtAuthenticationFilter kiểm tra token
6. **Usage** - Controller sử dụng user info từ token
7. **Expiration** - Token hết hạn sau 24 giờ
8. **Refresh** - User phải login lại để lấy token mới

---

## 🛡️ Security Best Practices

✅ **DO:**
- Sử dụng HTTPS trong production
- Lưu token trong secure storage (HttpOnly cookie tốt hơn localStorage)
- Xác thực token trên backend
- Đặt thời hạn ngắn cho token (1-24 giờ)
- Thay đổi secret key trong production
- Implement token refresh mechanism

❌ **DON'T:**
- Lưu mật khẩu trong token
- Lưu thông tin nhạy cảm trong token
- Sử dụng token cho offline requests
- Để token expire quá lâu
- Chia sẻ secret key
- Sử dụng HS256 với key yếu

---

## 📚 Tài liệu tham khảo

- [JWT.io](https://jwt.io) - Decode & validate JWT
- [Spring Security](https://spring.io/projects/spring-security)
- [jjwt Library](https://github.com/jwtk/jjwt)
