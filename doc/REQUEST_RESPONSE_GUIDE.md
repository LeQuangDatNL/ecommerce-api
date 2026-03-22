# API Request/Response Structure & Search Endpoints

## 📋 Request/Response Cấu trúc trong Backend

```
FLOW:

┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (React)                         │
│                  (send HTTP request)                         │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ↓ HTTP Request (JSON)
┌─────────────────────────────────────────────────────────────┐
│                    NETWORK                                  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ↓
┌─────────────────────────────────────────────────────────────┐
│              SPRING APPLICATION                            │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │          1. HTTP Request arrive                      │  │
│  │     (e.g. POST /api/auth/login)                      │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
│             ↓                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    2. Spring MVC → Route to Controller               │  │
│  │     (e.g. AuthController.login())                    │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
│             ↓                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    3. Controller parse Request                       │  │
│  │                                                      │  │
│  │    @RequestBody LoginRequest request                │  │
│  │    @RequestParam String name                        │  │
│  │    @PathVariable Long id                            │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
│             ↓                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    4. Call Service Layer                            │  │
│  │     (ProductService.searchByName(name))             │  │
│  │                                                      │  │
│  │    ├─ Business logic                                │  │
│  │    ├─ Call Repository                               │  │
│  │    └─ Return result                                 │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
│             ↓                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    5. Controller package Response                   │  │
│  │                                                      │  │
│  │    return ResponseEntity<T>                         │  │
│  │    @ResponseBody (auto convert to JSON)             │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
│             ↓                                               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    6. HTTP Response (JSON)                          │  │
│  │     Status: 200, 201, 400, 401, 404, 500...        │  │
│  └──────────┬───────────────────────────────────────────┘  │
│             │                                               │
└─────────────┼───────────────────────────────────────────────┘
              │
              ↓ HTTP Response (JSON)
┌──────────────────────────────────────────────────────────────┐
│                    NETWORK                                   │
└──────────────────────┬───────────────────────────────────────┘
                       │
                       ↓
┌──────────────────────────────────────────────────────────────┐
│                  FRONTEND (React)                            │
│            (parse response, update UI)                       │
└──────────────────────────────────────────────────────────────┘
```

---

## 🗂️ File Locations

### Request được định nghĩa ở:

| Type | Location | Ví dụ |
|------|----------|-------|
| **Request Body** | `dto/` | `LoginRequest.java` |
| **Request Query** | `@RequestParam` trong Controller | `?name=iphone&categoryId=1` |
| **Request Path** | `@PathVariable` trong Controller | `/products/{id}` |

### Response được định nghĩa ở:

| Type | Location | Ví dụ |
|------|----------|-------|
| **Response Body** | `dto/` hoặc Entity | `LoginResponse.java`, `Product.java` |
| **HTTP Status** | `ResponseEntity<T>` trong Controller | `ResponseEntity.ok()`, `ResponseEntity.status(201)` |

---

## 📊 Ví dụ cấu trúc

### 1. POST Request with Body

```
Frontend:
  axios.post('/api/auth/login', {
    email: 'user@example.com',
    password: 'password123'
  })

Backend Controller:
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
    // request.getEmail() = "user@example.com"
    // request.getPassword() = "password123"
  }

Database:
  DTO: LoginRequest.java { email, password }
       LoginResponse.java { token, userId, username, role }
```

---

### 2. GET Request with Path Variable

```
Frontend:
  axios.get('/api/products/5')

Backend:
  URL: /api/products/{id}
  
  @GetMapping("/{id}")
  public Product getProductById(@PathVariable Long id) {
    // id = 5L
  }

Result:
  { id: 5, name: "iPhone", price: 999 }
```

---

### 3. GET Request with Query Parameters

```
Frontend:
  axios.get('/api/products/search/name', {
    params: { q: 'iphone' }
  })

URL: /api/products/search/name?q=iphone

Backend:
  @GetMapping("/search/name")
  public List<Product> searchByName(@RequestParam("q") String name) {
    // name = "iphone"
  }

Result:
  [ { id: 1, name: "iPhone 13", price: 999 },
    { id: 2, name: "iPhone 15", price: 1099 } ]
```

---

## 🔍 New Search Endpoints

### Mình vừa implement 3 loại search:

### **1. Search by Name Only**

```
GET /api/products/search/name?q=iphone

Query Parameter (trong URL):
  q: String (search keyword)

Response:
  [ { id: 1, name: "iPhone 13", ... },
    { id: 2, name: "iPhone 15 Pro", ... },
    { id: 3, name: "iPhone 15", ... } ]
```

**cURL Example:**
```bash
curl "http://localhost:8080/api/products/search/name?q=iphone"
```

**React Example:**
```javascript
const searchProducts = async (keyword) => {
  const response = await axios.get('/api/products/search/name', {
    params: { q: keyword }
  });
  return response.data;  // Array of products
};

// Usage:
const results = await searchProducts('iphone');
```

---

### **2. Search by Name AND Category**

```
GET /api/products/search/advanced?name=iphone&categoryId=1

Query Parameters:
  name: String (optional)
  categoryId: Long (optional)

Response:
  [ { id: 1, name: "iPhone 13", categoryId: 1, ... },
    { id: 2, name: "iPhone 15", categoryId: 1, ... } ]
```

**cURL Example:**
```bash
curl "http://localhost:8080/api/products/search/advanced?name=iphone&categoryId=1"
```

**React Example:**
```javascript
const advancedSearch = async (name, categoryId) => {
  const response = await axios.get('/api/products/search/advanced', {
    params: { 
      name: name,
      categoryId: categoryId 
    }
  });
  return response.data;
};

// Usage:
const results = await advancedSearch('iphone', 1);
```

---

### **3. Flexible Search (OR query)**

```
GET /api/products/search/flexible?name=iphone&categoryId=1

Returns: All iPhones + All products in category 1

Query Parameters:
  name: String (optional)
  categoryId: Long (optional)

Response:
  [
    { id: 1, name: "iPhone 13", categoryId: 2, ... },      // matches name
    { id: 2, name: "iPhone 15", categoryId: 1, ... },      // matches name
    { id: 5, name: "Samsung TV", categoryId: 1, ... },     // matches categoryId
    { id: 6, name: "Sony Camera", categoryId: 1, ... }    // matches categoryId
  ]
```

**cURL Example:**
```bash
curl "http://localhost:8080/api/products/search/flexible?name=iphone&categoryId=1"
```

**React Example:**
```javascript
const flexibleSearch = async (name, categoryId) => {
  const response = await axios.get('/api/products/search/flexible', {
    params: { 
      name: name,
      categoryId: categoryId 
    }
  });
  return response.data;
};

// Usage - Returns iPhones + category 1 products
const results = await flexibleSearch('iphone', 1);
```

---

## 📝 API Summary Table

| Endpoint | Method | Parameters | Response | Chức năng |
|----------|--------|-----------|----------|-----------|
| `/api/products` | GET | - | `List<Product>` | Tất cả products |
| `/api/products/{id}` | GET | `id` (path) | `Product` | Lấy 1 product |
| `/api/products/category/{categoryId}` | GET | `categoryId` (path) | `List<Product>` | Products theo category |
| `/api/products/search/name` | GET | `q` (query) | `List<Product>` | **Search by name** |
| `/api/products/search/advanced` | GET | `name`, `categoryId` (query) | `List<Product>` | **Search name AND category** |
| `/api/products/search/flexible` | GET | `name`, `categoryId` (query) | `List<Product>` | **Search name OR category** |
| `/api/products` | POST | Body | `Product` | Tạo product |
| `/api/products/{id}` | PUT | `id` (path), Body | `Product` | Update product |
| `/api/products/{id}` | DELETE | `id` (path) | - | Delete product |

---

## 🛠️ Test với Postman

### Test 1: Search by Name
```
GET http://localhost:8080/api/products/search/name?q=laptop
```

**Expected Response:**
```json
[
  {
    "id": 3,
    "name": "Macbook M1",
    "description": "Apple laptop",
    "price": 25000000,
    "stock": 5,
    "category": { "id": 2, "name": "Laptop" }
  },
  {
    "id": 4,
    "name": "Dell XPS",
    "description": "Dell laptop",
    "price": 22000000,
    "stock": 7,
    "category": { "id": 2, "name": "Laptop" }
  }
]
```

---

### Test 2: Search by Name + Category
```
GET http://localhost:8080/api/products/search/advanced?name=iphone&categoryId=1
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "name": "iPhone 13",
    "description": "Apple",
    "price": 20000000,
    "stock": 10,
    "category": { "id": 1, "name": "Điện thoại" }
  }
]
```

---

### Test 3: Flexible Search
```
GET http://localhost:8080/api/products/search/flexible?name=phone&categoryId=5
```

**Expected Response (name='phone' OR categoryId=5):**
```json
[
  { id: 1, name: "iPhone 13", categoryId: 1 },      // matches: contains "phone"
  { id: 2, name: "Samsung Phone", categoryId: 1 },  // matches: contains "phone"
  { id: 7, name: "Giày Nike", categoryId: 5 },      // matches: categoryId = 5
  { id: 8, name: "Áo thun", categoryId: 5 }         // matches: categoryId = 5
]
```

---

## 💡 Frontend Integration (React)

```javascript
import axios from 'axios';

// Create API instance
const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: { 'Content-Type': 'application/json' }
});

// ===== SEARCH FUNCTIONS =====

// 1. Search by name only
export async function searchByName(keyword) {
  const response = await api.get('/api/products/search/name', {
    params: { q: keyword }
  });
  return response.data;  // Array<Product>
}

// 2. Search by name AND category
export async function searchAdvanced(name, categoryId) {
  const response = await api.get('/api/products/search/advanced', {
    params: { name, categoryId }
  });
  return response.data;  // Array<Product>
}

// 3. Flexible search
export async function searchFlexible(name, categoryId) {
  const response = await api.get('/api/products/search/flexible', {
    params: { name, categoryId }
  });
  return response.data;  // Array<Product>
}

// ===== USAGE IN COMPONENT =====

function SearchComponent() {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [results, setResults] = useState([]);

  const handleSearch = async () => {
    let data;
    
    if (selectedCategory) {
      // Search both name and category
      data = await searchAdvanced(searchTerm, selectedCategory);
    } else {
      // Search name only
      data = await searchByName(searchTerm);
    }
    
    setResults(data);
  };

  return (
    <div>
      <input 
        type="text" 
        placeholder="Search products..."
        value={searchTerm}
        onChange={(e) => setSearchTerm(e.target.value)}
      />
      
      <select 
        value={selectedCategory || ''}
        onChange={(e) => setSelectedCategory(e.target.value ? parseInt(e.target.value) : null)}
      >
        <option value="">All Categories</option>
        <option value="1">Điện thoại</option>
        <option value="2">Laptop</option>
        <option value="3">Phụ kiện</option>
      </select>
      
      <button onClick={handleSearch}>Search</button>

      <div>
        {results.map(product => (
          <div key={product.id}>
            <h3>{product.name}</h3>
            <p>${product.price}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
```

---

## 📚 Summary

**Request được define ở:**
- `@RequestBody` → `dto/LoginRequest.java`
- `@RequestParam` → URL query string
- `@PathVariable` → URL path

**Response được define ở:**
- `return ResponseEntity<T>` → Entity hoặc DTO
- Body tự động convert thành JSON

**3 loại search vừa implement:**
1. **Name only** - `/api/products/search/name?q=xxx`
2. **Name + Category (AND)** - `/api/products/search/advanced?name=xxx&categoryId=1`
3. **Name or Category (OR)** - `/api/products/search/flexible?name=xxx&categoryId=1`
