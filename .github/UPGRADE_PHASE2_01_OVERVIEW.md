# Phase 2: 认证系统 - Part 1: 概述与技术方案

> 本文档是 Phase 2 的第 1 部分，包含目标和技术方案设计

---

## 2.1 目标

- 后端：实现 JWT 生成、验证、刷新机制
- 后端：添加 Spring Security 配置和 JWT 过滤器
- 前端：实现 token 存储（localStorage + Zustand）
- 前端：实现 token 自动刷新（axios 拦截器）
- 前端：实现登录状态持久化

## 2.2 技术方案

### Token 设计

| Token 类型 | 有效期 | 用途 |
|-----------|--------|------|
| Access Token | 15 分钟 | API 请求认证 |
| Refresh Token | 7 天 | 刷新 Access Token |

### JWT Payload 结构

```json
{
  "sub": "1",
  "username": "john_doe",
  "role": 1,
  "iat": 1699000000,
  "exp": 1699000900
}
```

### 认证流程

```
1. 登录请求 → 后端验证 → 返回 accessToken + refreshToken
2. API 请求 → 携带 accessToken → 后端验证 → 返回数据
3. accessToken 过期 → 前端用 refreshToken 刷新 → 获取新 token
4. refreshToken 过期 → 跳转登录页
```

### 新增 API 端点

| 方法 | 端点 | 功能 |
|------|------|------|
| POST | `/auth/login` | 登录（返回双 token） |
| POST | `/auth/refresh` | 刷新 token |
| POST | `/auth/logout` | 登出（可选：服务端 token 黑名单） |

### 登录响应格式

```json
{
  "code": 200,
  "message": "Login successful",
  "data": {
    "user": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com",
      "role": 1
    },
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

---

**下一部分**: [Part 2: 后端实现](./UPGRADE_PHASE2_02_BACKEND.md)
