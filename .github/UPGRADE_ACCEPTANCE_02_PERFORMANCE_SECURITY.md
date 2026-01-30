# 部署后验收测试清单 - Part 2: 性能与安全验收

> 本文档包含性能验收和安全验收测试清单

---

## 5. 性能验收

### 5.1 页面加载性能

| # | 测试项 | 测试方法 | 标准 | 实测 | 通过 |
|---|--------|----------|------|------|------|
| 5.1.1 | 登录页首次加载 | Chrome DevTools Network | < 3s | ___s | [ ] |
| 5.1.2 | 登录页缓存加载 | 刷新页面 | < 1s | ___s | [ ] |
| 5.1.3 | 首页加载（学生） | 登录后首页 | < 2s | ___s | [ ] |
| 5.1.4 | 首页加载（教师） | 登录后首页 | < 2s | ___s | [ ] |
| 5.1.5 | 课程详情页加载 | 点击进入课程 | < 2s | ___s | [ ] |
| 5.1.6 | 作业详情页加载 | 点击进入作业 | < 2s | ___s | [ ] |
| 5.1.7 | 管理员用户列表 | 100+ 用户 | < 3s | ___s | [ ] |

### 5.2 API 响应时间

```bash
# 使用 curl 测试 API 响应时间
time curl -s -o /dev/null -w "%{time_total}" \
  -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"teacher1","password":"123456"}'
```

| # | API | 方法 | 标准 | 实测 | 通过 |
|---|-----|------|------|------|------|
| 5.2.1 | /auth/login | POST | < 500ms | ___ms | [ ] |
| 5.2.2 | /auth/refresh | POST | < 200ms | ___ms | [ ] |
| 5.2.3 | /course/getCoursesByTeacherId | GET | < 300ms | ___ms | [ ] |
| 5.2.4 | /userCourse/getCoursesByUserId | GET | < 300ms | ___ms | [ ] |
| 5.2.5 | /homework/getHomeworksByCourseId | GET | < 300ms | ___ms | [ ] |
| 5.2.6 | /submitHomework/getSubmitsByHomeworkId | GET | < 500ms | ___ms | [ ] |
| 5.2.7 | /user/getAllUsers | GET | < 1000ms | ___ms | [ ] |
| 5.2.8 | /s3/presigned-url/upload | POST | < 500ms | ___ms | [ ] |

### 5.3 并发性能

```bash
# 使用 Apache Bench 测试并发
ab -n 100 -c 10 -H "Authorization: Bearer $TOKEN" \
  "$BASE_URL/course/getCoursesByTeacherId?teacherId=1"
```

| # | 测试项 | 并发数 | 请求数 | 标准 | 实测 | 通过 |
|---|--------|--------|--------|------|------|------|
| 5.3.1 | 课程列表 API | 10 | 100 | 95% < 1s | ___% | [ ] |
| 5.3.2 | 登录 API | 10 | 100 | 95% < 2s | ___% | [ ] |
| 5.3.3 | 静态资源 | 50 | 500 | 99% < 500ms | ___% | [ ] |

### 5.4 资源占用

| # | 测试项 | 测试方法 | 标准 | 实测 | 通过 |
|---|--------|----------|------|------|------|
| 5.4.1 | 前端容器内存 | `docker stats` | < 256MB | ___MB | [ ] |
| 5.4.2 | 后端容器内存 | `docker stats` | < 512MB | ___MB | [ ] |
| 5.4.3 | MySQL 容器内存 | `docker stats` | < 512MB | ___MB | [ ] |
| 5.4.4 | 前端构建产物大小 | `du -sh dist/` | < 5MB | ___MB | [ ] |
| 5.4.5 | 后端 JAR 大小 | `ls -lh *.jar` | < 100MB | ___MB | [ ] |

---

## 6. 安全验收

### 6.1 JWT 认证安全

| # | 测试项 | 测试方法 | 预期结果 | 通过 |
|---|--------|----------|----------|------|
| 6.1.1 | 无 Token 访问 | 不带 Token 请求受保护 API | 返回 401 | [ ] |
| 6.1.2 | 无效 Token | 使用伪造的 Token | 返回 401 | [ ] |
| 6.1.3 | 过期 Token | 使用过期的 Access Token | 返回 401 | [ ] |
| 6.1.4 | Token 刷新 | 使用有效 Refresh Token | 返回新 Token | [ ] |
| 6.1.5 | 过期 Refresh Token | 使用过期的 Refresh Token | 返回 401 | [ ] |
| 6.1.6 | Token 格式 | 检查 Token 不含敏感信息 | 仅含 userId, role | [ ] |

```bash
# 测试无 Token 访问
curl -X GET "$BASE_URL/course/getCoursesByTeacherId?teacherId=1"
# 预期: {"code":401,"message":"Unauthorized"}

# 测试无效 Token
curl -X GET "$BASE_URL/course/getCoursesByTeacherId?teacherId=1" \
  -H "Authorization: Bearer invalid_token_here"
# 预期: {"code":401,"message":"Invalid token"}
```

### 6.2 权限控制

| # | 测试项 | 测试方法 | 预期结果 | 通过 |
|---|--------|----------|----------|------|
| 6.2.1 | 学生访问教师 API | 学生 Token 调用 createCourse | 返回 403 | [ ] |
| 6.2.2 | 学生访问管理员 API | 学生 Token 调用 getAllUsers | 返回 403 | [ ] |
| 6.2.3 | 教师访问管理员 API | 教师 Token 调用 deleteUser | 返回 403 | [ ] |
| 6.2.4 | 跨用户数据访问 | 学生 A 访问学生 B 的提交 | 返回 403 或空 | [ ] |
| 6.2.5 | 教师访问他人课程 | 教师 A 修改教师 B 的课程 | 返回 403 | [ ] |
| 6.2.6 | 路由守卫 | 学生直接访问 /teacher 路由 | 重定向到学生首页 | [ ] |

```bash
# 测试学生访问教师 API
curl -X POST "$BASE_URL/course/createCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{"name":"Test","teacherId":1}'
# 预期: {"code":403,"message":"Forbidden"}
```

### 6.3 文件上传安全

| # | 测试项 | 测试方法 | 预期结果 | 通过 |
|---|--------|----------|----------|------|
| 6.3.1 | 文件大小限制 | 上传超过 50MB 的文件 | 拒绝上传 | [ ] |
| 6.3.2 | 文件类型限制 | 上传 .exe 文件 | 拒绝或警告 | [ ] |
| 6.3.3 | Presigned URL 过期 | 使用过期的上传 URL | 上传失败 | [ ] |
| 6.3.4 | 文件名清理 | 上传含特殊字符的文件名 | 文件名被清理 | [ ] |
| 6.3.5 | 路径遍历防护 | 文件名含 ../ | 被过滤或拒绝 | [ ] |

### 6.4 输入验证

| # | 测试项 | 测试方法 | 预期结果 | 通过 |
|---|--------|----------|----------|------|
| 6.4.1 | SQL 注入 | 用户名输入 `' OR '1'='1` | 登录失败，无异常 | [ ] |
| 6.4.2 | XSS 攻击 | 作业内容输入 `<script>alert(1)</script>` | 内容被转义显示 | [ ] |
| 6.4.3 | 邮箱格式验证 | 注册时输入无效邮箱 | 显示格式错误 | [ ] |
| 6.4.4 | 手机号验证 | 注册时输入无效手机号 | 显示格式错误 | [ ] |
| 6.4.5 | 密码长度验证 | 注册时输入短密码 | 显示长度不足 | [ ] |

```bash
# SQL 注入测试
curl -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin'\'' OR '\''1'\''='\''1","password":"test"}'
# 预期: 登录失败，返回正常错误信息
```

### 6.5 安全头检查

| # | 测试项 | 检查方法 | 预期值 | 通过 |
|---|--------|----------|--------|------|
| 6.5.1 | X-Frame-Options | 检查响应头 | SAMEORIGIN | [ ] |
| 6.5.2 | X-Content-Type-Options | 检查响应头 | nosniff | [ ] |
| 6.5.3 | X-XSS-Protection | 检查响应头 | 1; mode=block | [ ] |
| 6.5.4 | HTTPS 重定向 | HTTP 访问生产环境 | 重定向到 HTTPS | [ ] |

```bash
# 检查安全头
curl -I "$BASE_URL/" 2>/dev/null | grep -E "X-Frame|X-Content|X-XSS"
```

---

## 7. 验收总结

### 7.1 验收结果汇总

| 类别 | 总项数 | 通过 | 未通过 | 通过率 |
|------|--------|------|--------|--------|
| 公共功能 | 12 | ___ | ___ | ___% |
| 学生功能 | 18 | ___ | ___ | ___% |
| 教师功能 | 20 | ___ | ___ | ___% |
| 管理员功能 | 6 | ___ | ___ | ___% |
| 性能验收 | 20 | ___ | ___ | ___% |
| 安全验收 | 22 | ___ | ___ | ___% |
| **总计** | **98** | ___ | ___ | ___% |

### 7.2 验收标准

- **通过**: 通过率 >= 95%，且无严重/阻塞问题
- **有条件通过**: 通过率 >= 90%，严重问题 <= 2 个
- **不通过**: 通过率 < 90% 或存在阻塞问题

### 7.3 问题记录

| # | 问题描述 | 严重程度 | 负责人 | 状态 |
|---|----------|----------|--------|------|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |

### 7.4 验收签字

| 角色 | 姓名 | 日期 | 签字 |
|------|------|------|------|
| 开发负责人 | | | |
| 测试负责人 | | | |
| 产品负责人 | | | |

---

**返回**: [Part 1: 功能验收](./UPGRADE_ACCEPTANCE_01_FUNCTIONAL.md)
