# 前后端联调检查点 - Part 3: 作业模块

> 本文档包含作业模块 (5 API) 和提交作业模块 (6 API) 的测试方法

---

## 5. 作业模块 (Homework) - 5 API

### 5.1 创建作业 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/homework/createHomework` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"courseId":1,"title":"string","content":"string","deadline":"datetime","attachment":"fileKey"}` |
| 响应 | `{"code":200,"data":{"id":1,"title":"..."}}` |

```bash
curl -X POST "$BASE_URL/homework/createHomework" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "courseId": 1,
    "title": "Week 1 Assignment",
    "content": "Complete exercises 1-10",
    "deadline": "2024-12-31T23:59:59",
    "attachment": null
  }'
```

### 5.2 获取作业详情

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/homework/getHomeworkById?homeworkId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"title":"...","content":"...","deadline":"..."}}` |

```bash
curl -X GET "$BASE_URL/homework/getHomeworkById?homeworkId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 5.3 获取课程的作业列表

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/homework/getHomeworksByCourseId?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"title":"...","deadline":"..."},...]` |

```bash
curl -X GET "$BASE_URL/homework/getHomeworksByCourseId?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 5.4 更新作业 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/homework/updateHomework` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"id":1,"title":"string","content":"string","deadline":"datetime"}` |
| 响应 | `{"code":200,"message":"Homework updated"}` |

```bash
curl -X POST "$BASE_URL/homework/updateHomework" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "id": 1,
    "title": "Week 1 Assignment (Updated)",
    "content": "Complete exercises 1-15",
    "deadline": "2025-01-05T23:59:59"
  }'
```

### 5.5 删除作业 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/homework/deleteHomework` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"homeworkId":1}` |
| 响应 | `{"code":200,"message":"Homework deleted"}` |

```bash
curl -X POST "$BASE_URL/homework/deleteHomework" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"homeworkId": 1}'
```

---

## 6. 提交作业模块 (SubmitHomework) - 6 API

### 6.1 提交作业 (学生)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/submitHomework/submit` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"homeworkId":1,"userId":2,"content":"string","attachment":"fileKey"}` |
| 响应 | `{"code":200,"data":{"id":1,"submitTime":"..."}}` |

```bash
curl -X POST "$BASE_URL/submitHomework/submit" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{
    "homeworkId": 1,
    "userId": 2,
    "content": "My answer to the assignment...",
    "attachment": null
  }'
```

### 6.2 更新提交 (学生)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/submitHomework/updateSubmit` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"id":1,"content":"string","attachment":"fileKey"}` |
| 响应 | `{"code":200,"message":"Submission updated"}` |

```bash
curl -X POST "$BASE_URL/submitHomework/updateSubmit" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{
    "id": 1,
    "content": "Updated answer...",
    "attachment": "submissions/1/2_abc123_file.pdf"
  }'
```

### 6.3 获取学生的提交

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/submitHomework/getSubmitByHomeworkIdAndUserId?homeworkId={hid}&userId={uid}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"content":"...","score":null,"submitTime":"..."}}` |

```bash
curl -X GET "$BASE_URL/submitHomework/getSubmitByHomeworkIdAndUserId?homeworkId=1&userId=2" \
  -H "Authorization: Bearer $STUDENT_TOKEN"
```

### 6.4 获取作业的所有提交 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/submitHomework/getSubmitsByHomeworkId?homeworkId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"userId":2,"username":"...","content":"...","score":null},...]` |

```bash
curl -X GET "$BASE_URL/submitHomework/getSubmitsByHomeworkId?homeworkId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 6.5 批改作业 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/submitHomework/gradeHomework` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"submitId":1,"score":85}` |
| 响应 | `{"code":200,"message":"Graded successfully"}` |

```bash
curl -X POST "$BASE_URL/submitHomework/gradeHomework" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "submitId": 1,
    "score": 85
  }'
```

### 6.6 获取课程作业提交统计 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/submitHomework/getSubmitStatsByCourseId?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"homeworkId":1,"title":"...","submitted":15,"total":20},...]` |

```bash
curl -X GET "$BASE_URL/submitHomework/getSubmitStatsByCourseId?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 检查清单

| # | API | 方法 | 测试状态 |
|---|-----|------|----------|
| 23 | /homework/createHomework | POST | [ ] |
| 24 | /homework/getHomeworkById | GET | [ ] |
| 25 | /homework/getHomeworksByCourseId | GET | [ ] |
| 26 | /homework/updateHomework | POST | [ ] |
| 27 | /homework/deleteHomework | POST | [ ] |
| 28 | /submitHomework/submit | POST | [ ] |
| 29 | /submitHomework/updateSubmit | POST | [ ] |
| 30 | /submitHomework/getSubmitByHomeworkIdAndUserId | GET | [ ] |
| 31 | /submitHomework/getSubmitsByHomeworkId | GET | [ ] |
| 32 | /submitHomework/gradeHomework | POST | [ ] |
| 33 | /submitHomework/getSubmitStatsByCourseId | GET | [ ] |

---

**下一部分**: [Part 4: 考勤与资料模块](./UPGRADE_API_TEST_04_ATTENDANCE.md)
