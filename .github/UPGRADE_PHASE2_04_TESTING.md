# Phase 2: 认证系统 - Part 4: 验收与测试

> 本文档是 Phase 2 的第 4 部分，包含验收标准、文件变更和测试步骤

---

## 2.5 验收标准

| 序号 | 验收项 | 验收方法 | 预期结果 |
|------|--------|----------|----------|
| 1 | 登录返回双 token | POST /auth/login | 返回 accessToken 和 refreshToken |
| 2 | Token 格式正确 | 解析 JWT | 包含 sub, username, role, exp 字段 |
| 3 | Access Token 有效期 | 检查 exp 字段 | 15 分钟后过期 |
| 4 | Refresh Token 有效期 | 检查 exp 字段 | 7 天后过期 |
| 5 | 无效 token 拒绝 | 携带错误 token 请求 | 返回 401 |
| 6 | Token 刷新成功 | POST /auth/refresh | 返回新的双 token |
| 7 | 前端自动刷新 | Access Token 过期后请求 | 自动刷新并重试 |
| 8 | 登录状态持久化 | 刷新页面 | 保持登录状态 |
| 9 | 登出清除 token | 点击登出 | localStorage 清空，跳转登录页 |
| 10 | 角色权限控制 | 访问非授权路由 | 重定向到对应首页 |

---

## 2.6 预计文件变更

### 后端新增文件（7 个）

```
EducationOnlineDemo/src/main/java/com/gdut/education/
├── config/
│   ├── JwtProperties.java          # JWT 配置属性
│   └── SecurityConfig.java         # Spring Security 配置
├── controller/
│   └── AuthController.java         # 认证控制器
├── filter/
│   └── JwtAuthenticationFilter.java # JWT 过滤器
└── utils/
    └── JwtUtil.java                # JWT 工具类
```

### 后端修改文件（2 个）

```
EducationOnlineDemo/
├── pom.xml                         # 添加 JWT 和 Security 依赖
└── src/main/resources/
    └── application.yml             # 添加 JWT 配置
```

### 前端新增/修改文件（5 个）

```
frontend/src/
├── api/
│   ├── auth.api.ts                 # 新增：认证 API
│   └── client.ts                   # 修改：添加 token 刷新逻辑
├── stores/
│   └── authStore.ts                # 修改：完善 auth store
├── hooks/
│   └── useAuth.ts                  # 新增：认证 hook
└── pages/auth/
    └── Login.tsx                   # 修改：使用新认证逻辑
```

---

## 2.7 测试验证步骤

### 后端测试

```bash
# 1. 启动后端服务
cd EducationOnlineDemo
mvn spring-boot:run

# 2. 测试登录
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"teacher1","password":"123456"}'

# 预期响应：
# {
#   "code": 200,
#   "data": {
#     "user": {...},
#     "accessToken": "eyJ...",
#     "refreshToken": "eyJ..."
#   }
# }

# 3. 测试受保护接口（带 token）
curl -X GET http://localhost:8080/course/getAllCourses \
  -H "Authorization: Bearer <accessToken>"

# 预期：返回课程列表

# 4. 测试受保护接口（无 token）
curl -X GET http://localhost:8080/course/getAllCourses

# 预期：返回 401

# 5. 测试 token 刷新
curl -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refreshToken>"}'

# 预期：返回新的 accessToken 和 refreshToken
```

### 前端测试

```bash
# 1. 启动前端开发服务器
cd frontend
npm run dev

# 2. 打开浏览器访问 http://localhost:3000

# 3. 测试登录流程
# - 输入用户名密码
# - 点击登录
# - 预期：跳转到对应角色首页

# 4. 测试 token 存储
# - 打开 DevTools > Application > Local Storage
# - 预期：看到 auth-storage 包含 user, accessToken, refreshToken

# 5. 测试登录持久化
# - 刷新页面
# - 预期：保持登录状态，不跳转登录页

# 6. 测试自动刷新（需修改 access token 有效期为 1 分钟测试）
# - 登录后等待 1 分钟
# - 发起 API 请求
# - 预期：自动刷新 token，请求成功

# 7. 测试登出
# - 点击登出按钮
# - 预期：清除 localStorage，跳转登录页
```

### JWT Token 验证

```bash
# 使用 jwt.io 或命令行解析 token
# 在线工具：https://jwt.io

# 或使用 Node.js 解析
node -e "console.log(JSON.parse(Buffer.from('<token>'.split('.')[1], 'base64').toString()))"

# 预期输出：
# {
#   "sub": "1",
#   "username": "teacher1",
#   "role": 1,
#   "iat": 1699000000,
#   "exp": 1699000900
# }
```

---

## 2.8 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 401 Unauthorized | Token 过期或无效 | 检查 token 有效期，确认格式正确 |
| CORS 错误 | 跨域配置问题 | 检查 SecurityConfig 的 CORS 配置 |
| Token 刷新循环 | 刷新逻辑错误 | 检查 isRefreshing 标志和队列处理 |
| 登录后不跳转 | 路由配置问题 | 检查 role 到路由的映射 |
| 刷新页面登出 | 持久化配置问题 | 检查 Zustand persist 配置 |
| Secret key 错误 | 密钥长度不足 | 确保密钥至少 32 字符 |

---

## 2.9 安全注意事项

1. **Secret Key**: 生产环境使用环境变量，不要硬编码
2. **HTTPS**: 生产环境必须使用 HTTPS
3. **Token 存储**: 考虑使用 httpOnly cookie 存储 refresh token
4. **Token 黑名单**: 可选实现 token 黑名单用于强制登出
5. **密码加密**: 使用 BCrypt 加密存储密码

---

**返回**: [Phase 2 概述](./UPGRADE_PHASE2_01_OVERVIEW.md)
