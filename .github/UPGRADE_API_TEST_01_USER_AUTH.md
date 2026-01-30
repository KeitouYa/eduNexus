# 前后端联调检查点 - Part 1: 认证与用户模块

> 本文档包含认证模块 (3 API) 和用户模块 (8 API) 的测试方法

---

## 测试前准备

```bash
# 设置基础 URL
BASE_URL="http://localhost:8080"

# 登录获取 Token（后续请求需要）
TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"teacher1","password":"123456"}' \
  | jq -r '.data.accessToken')

echo "Token: $TOKEN"
```

---

## 1. 认证模块 (Auth) - 3 API

### 1.1 用户登录

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/auth/login` |
| 参数 | `{"username":"string","password":"string"}` |
| 响应 | `{"code":200,"data":{"accessToken":"...","refreshToken":"...","user":{...}}}` |

```bash
curl -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "teacher1",
    "password": "123456"
  }'
```

### 1.2 刷新 Token

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/auth/refresh` |
| 参数 | `{"refreshToken":"string"}` |
| 响应 | `{"code":200,"data":{"accessToken":"...","refreshToken":"..."}}` |

```bash
curl -X POST "$BASE_URL/auth/refresh" \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "your_refresh_token_here"
  }'
```

### 1.3 用户登出

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/auth/logout` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"message":"Logged out successfully"}` |

```bash
curl -X POST "$BASE_URL/auth/logout" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 2. 用户模块 (User) - 8 API

### 2.1 用户注册

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/user/register` |
| 参数 | `{"username":"string","password":"string","email":"string","phone":"string","role":0}` |
| 响应 | `{"code":200,"message":"Registration successful"}` |

```bash
curl -X POST "$BASE_URL/user/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "123456",
    "email": "newuser@example.com",
    "phone": "13800138000",
    "role": 0
  }'
```

### 2.2 忘记密码

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/user/forgetPassword` |
| 参数 | `{"email":"string","newPassword":"string"}` |
| 响应 | `{"code":200,"message":"Password reset successful"}` |

```bash
curl -X POST "$BASE_URL/user/forgetPassword" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "newPassword": "newpass123"
  }'
```

### 2.3 获取用户信息

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/user/getUserInfo?userId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"username":"...","email":"...","phone":"...","role":0}}` |

```bash
curl -X GET "$BASE_URL/user/getUserInfo?userId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 2.4 更新用户信息

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/user/updateUserInfo` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"id":1,"username":"string","email":"string","phone":"string"}` |
| 响应 | `{"code":200,"message":"Update successful"}` |

```bash
curl -X POST "$BASE_URL/user/updateUserInfo" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "id": 1,
    "username": "updatedname",
    "email": "updated@example.com",
    "phone": "13900139000"
  }'
```

### 2.5 修改密码

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/user/updatePassword` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"userId":1,"oldPassword":"string","newPassword":"string"}` |
| 响应 | `{"code":200,"message":"Password changed"}` |

```bash
curl -X POST "$BASE_URL/user/updatePassword" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "userId": 1,
    "oldPassword": "123456",
    "newPassword": "654321"
  }'
```

### 2.6 获取所有用户 (管理员)

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/user/getAllUsers` |
| Header | `Authorization: Bearer <token>` (需管理员权限) |
| 响应 | `{"code":200,"data":[{"id":1,"username":"...","role":0},...]` |

```bash
curl -X GET "$BASE_URL/user/getAllUsers" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

### 2.7 删除用户 (管理员)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/user/deleteUser` |
| Header | `Authorization: Bearer <token>` (需管理员权限) |
| 参数 | `{"userId":1}` |
| 响应 | `{"code":200,"message":"User deleted"}` |

```bash
curl -X POST "$BASE_URL/user/deleteUser" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"userId": 5}'
```

### 2.8 检查用户名是否存在

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/user/checkUsername?username={name}` |
| 响应 | `{"code":200,"data":true}` (存在) 或 `{"code":200,"data":false}` |

```bash
curl -X GET "$BASE_URL/user/checkUsername?username=teacher1"
```

---

## 检查清单

| # | API | 方法 | 测试状态 |
|---|-----|------|----------|
| 1 | /auth/login | POST | [ ] |
| 2 | /auth/refresh | POST | [ ] |
| 3 | /auth/logout | POST | [ ] |
| 4 | /user/register | POST | [ ] |
| 5 | /user/forgetPassword | POST | [ ] |
| 6 | /user/getUserInfo | GET | [ ] |
| 7 | /user/updateUserInfo | POST | [ ] |
| 8 | /user/updatePassword | POST | [ ] |
| 9 | /user/getAllUsers | GET | [ ] |
| 10 | /user/deleteUser | POST | [ ] |
| 11 | /user/checkUsername | GET | [ ] |

---

**下一部分**: [Part 2: 课程模块](./UPGRADE_API_TEST_02_COURSE.md)
