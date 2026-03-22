# JWT Implementation Summary - Tóm tắt các file tạo mới

## 📦 Dependencies Added (pom.xml)

```xml
<!-- JWT Libraries -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

---

## 🔐 Security Classes

### 1. **JwtUtil.java** (Utility)
📁 Location: `backend/src/main/java/com/dat/ecommerce/security/JwtUtil.java`

**Chức năng:**
- `generateToken()` - Tạo JWT token từ userId, username, role
- `getClaimsFromToken()` - Lấy dữ liệu từ token
- `getUserIdFromToken()` - Extract userId
- `getUsernameFromToken()` - Extract username
- `getRoleFromToken()` - Extract role
- `isTokenValid()` - Kiểm tra token hợp lệ
- `isTokenExpired()` - Kiểm tra token hết hạn

**Ví dụ sử dụng:**
```java
String token = jwtUtil.generateToken(1L, "user1", "USER");
Long userId = jwtUtil.getUserIdFromToken(token);
boolean valid = jwtUtil.isTokenValid(token);
```

---

### 2. **JwtAuthenticationFilter.java** (Filter)
📁 Location: `backend/src/main/java/com/dat/ecommerce/security/JwtAuthenticationFilter.java`

**Chức năng:**
- Intercept tất cả HTTP requests
- Trích token từ Authorization header
- Validate token
- Attach user info vào request attributes

**Quy trình:**
```
Request đến → JwtAuthenticationFilter
  ↓
Trích "Authorization: Bearer <token>"
  ↓
Validate token với JwtUtil
  ↓
Nếu hợp lệ → Lưu vào request.setAttribute("userId", ...)
  ↓
Pass request vào controller
```

---

### 3. **SecurityConfig.java** (Configuration)
📁 Location: `backend/src/main/java/com/dat/ecommerce/security/SecurityConfig.java`

**Cập nhật:**
- Thêm `@Bean jwtAuthenticationFilter()`
- Giữ `@Bean passwordEncoder()` (dùng cho login)

---

## 📨 DTO Classes

### 4. **LoginRequest.java**
📁 Location: `backend/src/main/java/com/dat/ecommerce/dto/LoginRequest.java`

```json
{
  "email": "user1@gmail.com",
  "password": "plaintext123"
}
```

---

### 5. **LoginResponse.java**
📁 Location: `backend/src/main/java/com/dat/ecommerce/dto/LoginResponse.java`

```json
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

---

## 🔓 Authentication Controller

### 6. **AuthController.java** (REST API)
📁 Location: `backend/src/main/java/com/dat/ecommerce/controller/AuthController.java`

**Endpoints:**

| Method | URL | Chức năng |
|--------|-----|----------|
| POST | `/api/auth/login` | Đăng nhập, tạo JWT token |
| POST | `/api/auth/verify` | Kiểm tra token hợp lệ |
| GET | `/api/auth/me` | Lấy thông tin user từ token |

**Ví dụ:**

```bash
# 1. LOGIN
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@gmail.com","password":"plaintext123"}'

Response:
{
  "token": "eyJhbGc...",
  "userId": 1,
  "username": "user1",
  "role": "USER"
}

# 2. GET CURRENT USER
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGc..."

Response:
{
  "id": 1,
  "username": "user1",
  "email": "user1@gmail.com",
  "role": "USER"
}
```

---

## ⚙️ Configuration

### 7. **application.properties** (Updated)
📁 Location: `backend/src/main/resources/application.properties`

```properties
# JWT Configuration
jwt.secret=mySecretKeyForJwtTokenGenerationAndValidationPurposeOnly123456789...
jwt.expiration=86400000  # 24 hours in milliseconds
```

---

## 🔄 How It Works (Chi tiết)

### Step 1: User Registration
```
User POST /api/users với { email, password }
  ↓
Backend: BCryptPasswordEncoder.encode(password)
  ↓
Lưu user vào database
```

### Step 2: User Login
```
User POST /api/auth/login với { email, password }
  ↓
AuthController.login():
  - Tìm user theo email
  - Kiểm tra password: passwordEncoder.matches(inputPassword, hashedPassword)
  - Nếu đúng → JwtUtil.generateToken()
  - Trả JWT token
```

### Step 3: Send Request with Token
```
Frontend gửi:
  GET /api/products
  Headers: Authorization: Bearer <JWT_TOKEN>
  ↓
JwtAuthenticationFilter.doFilterInternal():
  - Trích token từ header
  - Validate token signature
  - Lấy userId, username, role
  - request.setAttribute("userId", ...)
  ↓
Controller nhận request với user info
```

---

## 📊 Database Impact

**Không thay đổi database schema** - JWT hoàn toàn stateless

Chỉ sử dụng bảng `users` hiện tại:
- Lấy user info để xác thực password
- Sign token với user data
- Không cần bảng riêng để lưu token

---

## ✅ Workflows

### Workflow 1: Register → Login → Access Protected Resource

```
1️⃣  Register
    POST /api/users
    { username, email, password }
    → User saved with hashed password

2️⃣  Login
    POST /api/auth/login
    { email, password }
    → JWT token returned

3️⃣  Store Token
    localStorage.setItem('token', response.token)

4️⃣  Make Request
    GET /api/products
    Headers: { Authorization: Bearer <token> }
    → Request processed with user info
```

### Workflow 2: Token Validation

```
Request arrives
    ↓
JwtAuthenticationFilter intercepts
    ↓
Extract token from Authorization header
    ↓
JwtUtil.isTokenValid():
    - Verify HMAC-SHA512 signature
    - Check expiration date
    ↓
If valid:
    - Extract user claims
    - Allow request to proceed
If invalid:
    - Still allow (no authentication required routes)
    - Request proceeds without user info
```

---

## 🧪 Testing

### Test dengan Postman/cURL:

```bash
# 1. Create a test user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@gmail.com",
    "password": "Test123!",
    "fullName": "Test User"
  }'

# 2. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@gmail.com",
    "password": "Test123!"
  }'

# Copy token from response: "token": "eyJhbGc..."

# 3. Verify token
curl -X POST http://localhost:8080/api/auth/verify \
  -H "Authorization: Bearer eyJhbGc..."

# 4. Get current user
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer eyJhbGc..."

# 5. Access protected route
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer eyJhbGc..."
```

---

## 📝 Frontend Integration (React Example)

```javascript
// 1. Login and save token
const handleLogin = async (email, password) => {
  const response = await axios.post('http://localhost:8080/api/auth/login', {
    email,
    password
  });
  
  localStorage.setItem('token', response.data.token);
  console.log('Logged in as:', response.data.username);
};

// 2. Setup axios interceptor
const api = axios.create({ baseURL: 'http://localhost:8080' });

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 3. Use in components
const getProducts = async () => {
  const response = await api.get('/api/products');
  return response.data;
};

// 4. Get user info
const getCurrentUser = async () => {
  const response = await api.get('/api/auth/me');
  return response.data;
};
```

---

## 🔒 Security Notes

✅ **Implemented:**
- BCryptPasswordEncoder for password hashing
- HS512 algorithm for JWT signature
- Token expiration (24 hours)
- Token validation on every request

⚠️ **Production Checklist:**
- [ ] Change `jwt.secret` to environment variable
- [ ] Use HTTPS only
- [ ] Implement token refresh mechanism
- [ ] Add rate limiting for login endpoint
- [ ] Use HttpOnly cookies instead of localStorage
- [ ] Add logout endpoint to invalidate tokens
- [ ] Implement CORS correctly

---

## 📚 Tài liệu bổ sung

Xem chi tiết tại: `doc/JWT_GUIDE.md`

Tài liệu bao gồm:
- JWT structure explanation
- Complete authentication flow
- All API endpoints
- cURL/Postman examples
- Frontend integration guide
- Error handling
- Security best practices
