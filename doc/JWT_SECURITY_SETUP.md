# JWT Security & Environment Variables Setup

## 🔐 Security Issue Fixed

### ✅ Before (UNSAFE)
```properties
# application.properties
jwt.secret=mySecretKeyFor...  ❌ Hardcoded in source code
jwt.expiration=86400000
```

**Problem:**
- Secret key visible in source code
- If source code leaked → Anyone can forge JWT tokens
- Anyone can impersonate any user

---

### ✅ After (SECURE)
```
Environment Variables (Secure)
└─ JWT_SECRET=your-secret-key-here

application.properties
└─ jwt.secret=${JWT_SECRET:...}  ← Reference only

Source Code (Git)
└─ NO hardcoded secrets!
```

---

## 🛠️ Setup Instructions

### **Option 1: Set Environment Variable (Linux/Mac)**

```bash
# Set permanently in ~/.bashrc or ~/.zshrc
export JWT_SECRET="your-super-secret-key-minimum-256-bits-long-for-HS512-algorithm"
export JWT_EXPIRATION="86400000"

# Or set for current session only
export JWT_SECRET="your-super-secret-key-minimum-256-bits-long-for-HS512-algorithm"

# Verify
echo $JWT_SECRET
```

### **Option 2: Set Environment Variable (Windows PowerShell)**

```powershell
# Temporary (current session)
$env:JWT_SECRET = "your-super-secret-key-minimum-256-bits-long-for-HS512-algorithm"
$env:JWT_EXPIRATION = "86400000"

# Permanent (Environment Variables)
[Environment]::SetEnvironmentVariable("JWT_SECRET", "your-super-secret-key", "User")
[Environment]::SetEnvironmentVariable("JWT_EXPIRATION", "86400000", "User")

# Then restart PowerShell or IDE

# Verify
echo $env:JWT_SECRET
```

### **Option 3: Set in IDE (IntelliJ IDEA)**

```
Run → Edit Configurations
  → Your Spring Boot Config
    → Environment Variables
      → Add:
        - JWT_SECRET=your-secret-key
        - JWT_EXPIRATION=86400000
```

### **Option 4: Set in application.properties (Development Only)**

```properties
# Only for LOCAL DEVELOPMENT!
# NEVER push to Git in production!

jwt.secret=dev-secret-key-for-local-testing-only-change-in-production
jwt.expiration=86400000
```

### **Option 5: application-prod.properties (Production)**

```properties
# application-prod.properties
# NEVER commit this file!

# Override with environment variables
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}
```

**Run with:**
```bash
java -jar app.jar --spring.profiles.active=prod
```

---

## 🔑 Generate Strong Secret Key

### **Option 1: Generate with Python**

```bash
python3 -c "import secrets; print(secrets.token_urlsafe(64))"
```

Output: `abc123xyz...` (very long, random, secure)

### **Option 2: Generate with OpenSSL**

```bash
openssl rand -base64 64
```

### **Option 3: Using Java**

```java
import javax.crypto.KeyGenerator;
import java.security.SecureRandom;
import java.util.Base64;

KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA512");
keyGen.init(new SecureRandom());
String key = Base64.getEncoder().encodeToString(keyGen.generateKey().getEncoded());
System.out.println(key);
```

---

## 📋 Current Implementation

### **JwtUtil.java**
```java
@Value("${JWT_SECRET:${jwt.secret:DEFAULT_SECRET_FOR_DEV_ONLY}}")
private String secretKey;

@Value("${JWT_EXPIRATION:${jwt.expiration:86400000}}")
private long jwtExpirationMs;
```

**Priority (highest to lowest):**
1. Environment variable: `JWT_SECRET`
2. application.properties: `jwt.secret`
3. Default value in code: `DEFAULT_SECRET_FOR_DEV_ONLY`

### **application.properties**
```properties
jwt.secret=${JWT_SECRET:CHANGE_THIS_IN_PRODUCTION}
jwt.expiration=${JWT_EXPIRATION:86400000}
```

### **.gitignore**
```
application.properties         # ← Don't commit
application-prod.properties    # ← Don't commit
.env                          # ← Don't commit
.env.local                    # ← Don't commit
```

### **application.properties.example** (Committed)
```properties
# Template for developers
jwt.secret=${JWT_SECRET:CHANGE_THIS_IN_PRODUCTION}
jwt.expiration=${JWT_EXPIRATION:86400000}
```

---

## ✅ Testing

### **Test 1: Check if env var is loaded**

```bash
# Set env var
export JWT_SECRET="test-secret-key-very-long-for-security"

# Start Spring Boot
mvn spring-boot:run

# In logs, it should use the env var, not the default
```

### **Test 2: Verify JWT token works**

```bash
# Login with test user
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@gmail.com","password":"pass123"}'

# Response should have valid token
{
  "token": "eyJhbGc...",
  "userId": 1,
  "username": "user1"
}

# Use token
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <token>"

# Should return user info
```

### **Test 3: Decode JWT at jwt.io**

1. Go to [jwt.io](https://jwt.io)
2. Paste your token
3. It should decode properly
4. Signature should verify if you paste the secret

---

## 🚀 Production Deployment

### **Docker Setup**

```dockerfile
FROM openjdk:21-slim

COPY target/ecommerce.jar app.jar

# Set environment variables
ENV JWT_SECRET="your-production-secret-key"
ENV JWT_EXPIRATION="3600000"  # 1 hour for production

# Or get from .env file
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### **Docker Compose**

```yaml
version: '3.8'

services:
  ecommerce-api:
    build: ./backend
    environment:
      - JWT_SECRET=${JWT_SECRET}
      - JWT_EXPIRATION=${JWT_EXPIRATION}
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/ecommerce
    ports:
      - "8080:8080"
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=${DB_PASSWORD}
      - MYSQL_DATABASE=ecommerce
```

**.env file:**
```
JWT_SECRET=your-production-secret-key-here
JWT_EXPIRATION=3600000
DB_PASSWORD=your-db-password
```

### **Kubernetes**

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: jwt-secret
type: Opaque
stringData:
  JWT_SECRET: "your-production-secret"
  JWT_EXPIRATION: "3600000"

---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: ecommerce-api
spec:
  template:
    spec:
      containers:
      - name: api
        image: ecommerce:latest
        env:
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: jwt-secret
              key: JWT_SECRET
        - name: JWT_EXPIRATION
          valueFrom:
            secretKeyRef:
              name: jwt-secret
              key: JWT_EXPIRATION
```

---

## 🛡️ Security Checklist

- ✅ JWT_SECRET nicht hardcoded in source code
- ✅ JWT_SECRET set via environment variable
- ✅ application.properties added to .gitignore
- ✅ application.properties.example created
- ✅ Secret key is long (64+ characters)
- ✅ HS512 algorithm (strong)
- ✅ Token expiration set (1-24 hours)
- ⚠️ HTTPS required in production
- ⚠️ Use HttpOnly cookies for tokens
- ⚠️ Implement token refresh

---

## 📝 Quick Reference

| What | Where | Security |
|------|-------|----------|
| JWT secret | Environment Variable | 🔐 High |
| JWT secret | application.properties | ⚠️ Medium |
| JWT secret | Hardcoded in code | ❌ Low |
| application.properties | Git repository | ⚠️ Medium (exclude secrets) |
| application.properties.example | Git repository | ✅ Safe (no real secrets) |
| .env file | Local machine | 🔐 High (don't commit) |

---

## 🚀 Next Steps

1. **Generate a strong secret key**
   ```bash
   python3 -c "import secrets; print(secrets.token_urlsafe(64))"
   ```

2. **Set environment variable**
   ```bash
   export JWT_SECRET="your-generated-key"
   ```

3. **Start application**
   ```bash
   mvn spring-boot:run
   ```

4. **Verify it's working**
   ```bash
   curl http://localhost:8080/api/auth/me \
     -H "Authorization: Bearer <token>"
   ```

5. **Commit the changes**
   ```bash
   git add .
   git commit -m "fix: Move JWT secret to environment variables for security"
   ```

---

## ⚠️ Common Mistakes

❌ **DON'T:**
```properties
jwt.secret=abc123xyz...  # Hardcoded
```

❌ **DON'T:**
```bash
git add application.properties
```

❌ **DON'T:**
```java
String secret = "abc123xyz...";  // Hardcoded
```

✅ **DO:**
```bash
export JWT_SECRET="abc123xyz..."
```

✅ **DO:**
```properties
jwt.secret=${JWT_SECRET:fallback}
```

✅ **DO:**
```bash
echo "application.properties" >> .gitignore
```

---

## 📚 References

- [Spring Boot Externalized Config](https://spring.io/projects/spring-boot)
- [OWASP: Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html)
- [12-Factor App: Config](https://12factor.net/config)
- [JWT Security Best Practices](https://tools.ietf.org/html/rfc7519)
