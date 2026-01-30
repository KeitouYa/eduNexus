# 前后端联调检查点 - Part 2: 课程模块

> 本文档包含课程模块 (6 API) 和用户课程模块 (5 API) 的测试方法

---

## 3. 课程模块 (Course) - 6 API

### 3.1 创建课程 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/course/createCourse` |
| Header | `Authorization: Bearer <token>` (需教师权限) |
| 参数 | `{"name":"string","description":"string","teacherId":1}` |
| 响应 | `{"code":200,"data":{"id":1,"name":"...","shareCode":"ABC123"}}` |

```bash
curl -X POST "$BASE_URL/course/createCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Java Programming",
    "description": "Introduction to Java",
    "teacherId": 1
  }'
```

### 3.2 获取课程详情

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/course/getCourseById?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"name":"...","description":"...","shareCode":"..."}}` |

```bash
curl -X GET "$BASE_URL/course/getCourseById?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 3.3 获取教师的课程列表

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/course/getCoursesByTeacherId?teacherId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"name":"..."},...]` |

```bash
curl -X GET "$BASE_URL/course/getCoursesByTeacherId?teacherId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 3.4 通过分享码获取课程

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/course/getCourseByShareCode?shareCode={code}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"name":"...","teacherName":"..."}}` |

```bash
curl -X GET "$BASE_URL/course/getCourseByShareCode?shareCode=ABC123" \
  -H "Authorization: Bearer $TOKEN"
```

### 3.5 更新课程信息 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/course/updateCourse` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"id":1,"name":"string","description":"string"}` |
| 响应 | `{"code":200,"message":"Course updated"}` |

```bash
curl -X POST "$BASE_URL/course/updateCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "id": 1,
    "name": "Advanced Java",
    "description": "Advanced Java Programming"
  }'
```

### 3.6 删除课程 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/course/deleteCourse` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"courseId":1}` |
| 响应 | `{"code":200,"message":"Course deleted"}` |

```bash
curl -X POST "$BASE_URL/course/deleteCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"courseId": 1}'
```

---

## 4. 用户课程模块 (UserCourse) - 5 API

### 4.1 加入课程 (学生)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/userCourse/joinCourse` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"userId":1,"courseId":1}` |
| 响应 | `{"code":200,"message":"Joined course successfully"}` |

```bash
curl -X POST "$BASE_URL/userCourse/joinCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{
    "userId": 2,
    "courseId": 1
  }'
```

### 4.2 退出课程 (学生)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/userCourse/quitCourse` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"userId":1,"courseId":1}` |
| 响应 | `{"code":200,"message":"Quit course successfully"}` |

```bash
curl -X POST "$BASE_URL/userCourse/quitCourse" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{
    "userId": 2,
    "courseId": 1
  }'
```

### 4.3 获取学生的课程列表

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userCourse/getCoursesByUserId?userId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"name":"...","teacherName":"..."},...]` |

```bash
curl -X GET "$BASE_URL/userCourse/getCoursesByUserId?userId=2" \
  -H "Authorization: Bearer $STUDENT_TOKEN"
```

### 4.4 获取课程的学生列表 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userCourse/getUsersByCourseId?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":2,"username":"student1","email":"..."},...]` |

```bash
curl -X GET "$BASE_URL/userCourse/getUsersByCourseId?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 4.5 检查用户是否已加入课程

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userCourse/checkUserInCourse?userId={uid}&courseId={cid}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":true}` 或 `{"code":200,"data":false}` |

```bash
curl -X GET "$BASE_URL/userCourse/checkUserInCourse?userId=2&courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 检查清单

| # | API | 方法 | 测试状态 |
|---|-----|------|----------|
| 12 | /course/createCourse | POST | [ ] |
| 13 | /course/getCourseById | GET | [ ] |
| 14 | /course/getCoursesByTeacherId | GET | [ ] |
| 15 | /course/getCourseByShareCode | GET | [ ] |
| 16 | /course/updateCourse | POST | [ ] |
| 17 | /course/deleteCourse | POST | [ ] |
| 18 | /userCourse/joinCourse | POST | [ ] |
| 19 | /userCourse/quitCourse | POST | [ ] |
| 20 | /userCourse/getCoursesByUserId | GET | [ ] |
| 21 | /userCourse/getUsersByCourseId | GET | [ ] |
| 22 | /userCourse/checkUserInCourse | GET | [ ] |

---

**下一部分**: [Part 3: 作业模块](./UPGRADE_API_TEST_03_HOMEWORK.md)
