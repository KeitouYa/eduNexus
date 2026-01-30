# 前后端联调检查点 - Part 4: 考勤、签到与资料模块

> 本文档包含考勤模块 (4 API)、签到模块 (4 API)、资料模块 (4 API) 和 S3 模块 (3 API)

---

## 7. 考勤模块 (Attendance) - 4 API

### 7.1 创建考勤 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/attendance/createAttendance` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"courseId":1}` |
| 响应 | `{"code":200,"data":{"id":1,"signCode":"123456","startTime":"..."}}` |

```bash
curl -X POST "$BASE_URL/attendance/createAttendance" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"courseId": 1}'
```

### 7.2 获取考勤详情

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/attendance/getAttendanceById?attendanceId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"signCode":"...","startTime":"...","endTime":null}}` |

```bash
curl -X GET "$BASE_URL/attendance/getAttendanceById?attendanceId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 7.3 获取课程的考勤列表

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/attendance/getAttendancesByCourseId?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"startTime":"...","endTime":"...","signedCount":15},...]` |

```bash
curl -X GET "$BASE_URL/attendance/getAttendancesByCourseId?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 7.4 结束考勤 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/attendance/endAttendance` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"attendanceId":1}` |
| 响应 | `{"code":200,"message":"Attendance ended"}` |

```bash
curl -X POST "$BASE_URL/attendance/endAttendance" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"attendanceId": 1}'
```

---

## 8. 签到模块 (UserSign) - 4 API

### 8.1 学生签到

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/userSign/sign` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"attendanceId":1,"userId":2,"signCode":"123456"}` |
| 响应 | `{"code":200,"message":"Signed successfully"}` |

```bash
curl -X POST "$BASE_URL/userSign/sign" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -d '{
    "attendanceId": 1,
    "userId": 2,
    "signCode": "123456"
  }'
```

### 8.2 检查是否已签到

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userSign/checkUserSigned?attendanceId={aid}&userId={uid}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":true}` 或 `{"code":200,"data":false}` |

```bash
curl -X GET "$BASE_URL/userSign/checkUserSigned?attendanceId=1&userId=2" \
  -H "Authorization: Bearer $STUDENT_TOKEN"
```

### 8.3 获取考勤的签到记录 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userSign/getSignsByAttendanceId?attendanceId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"userId":2,"username":"...","signTime":"..."},...]` |

```bash
curl -X GET "$BASE_URL/userSign/getSignsByAttendanceId?attendanceId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 8.4 获取学生在课程的签到记录

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/userSign/getSignsByUserIdAndCourseId?userId={uid}&courseId={cid}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"attendanceId":1,"signed":true,"signTime":"..."},...]` |

```bash
curl -X GET "$BASE_URL/userSign/getSignsByUserIdAndCourseId?userId=2&courseId=1" \
  -H "Authorization: Bearer $STUDENT_TOKEN"
```

---

## 9. 资料模块 (Material) - 4 API

### 9.1 上传资料 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/material/uploadMaterial` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"courseId":1,"name":"string","url":"fileKey"}` |
| 响应 | `{"code":200,"data":{"id":1,"name":"...","uploadTime":"..."}}` |

```bash
curl -X POST "$BASE_URL/material/uploadMaterial" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "courseId": 1,
    "name": "Lecture 1 Slides",
    "url": "materials/1/abc123_slides.pdf"
  }'
```

### 9.2 获取课程的资料列表

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/material/getMaterialsByCourseId?courseId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":[{"id":1,"name":"...","url":"...","uploadTime":"..."},...]` |

```bash
curl -X GET "$BASE_URL/material/getMaterialsByCourseId?courseId=1" \
  -H "Authorization: Bearer $TOKEN"
```

### 9.3 删除资料 (教师)

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/material/deleteMaterial` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"materialId":1}` |
| 响应 | `{"code":200,"message":"Material deleted"}` |

```bash
curl -X POST "$BASE_URL/material/deleteMaterial" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"materialId": 1}'
```

### 9.4 获取资料详情

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/material/getMaterialById?materialId={id}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"id":1,"name":"...","url":"...","courseId":1}}` |

```bash
curl -X GET "$BASE_URL/material/getMaterialById?materialId=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 10. S3 文件模块 - 3 API

### 10.1 获取上传 URL

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| URL | `/s3/presigned-url/upload` |
| Header | `Authorization: Bearer <token>` |
| 参数 | `{"fileName":"string","contentType":"string","category":"string","referenceId":"string"}` |
| 响应 | `{"code":200,"data":{"uploadUrl":"...","fileKey":"...","expiresIn":900}}` |

```bash
curl -X POST "$BASE_URL/s3/presigned-url/upload" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "fileName": "document.pdf",
    "contentType": "application/pdf",
    "category": "materials",
    "referenceId": "1"
  }'
```

### 10.2 获取下载 URL

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| URL | `/s3/presigned-url/download?fileKey={key}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"data":{"downloadUrl":"...","expiresIn":3600}}` |

```bash
curl -X GET "$BASE_URL/s3/presigned-url/download?fileKey=materials/1/abc_doc.pdf" \
  -H "Authorization: Bearer $TOKEN"
```

### 10.3 删除文件

| 项目 | 内容 |
|------|------|
| 方法 | DELETE |
| URL | `/s3/file?fileKey={key}` |
| Header | `Authorization: Bearer <token>` |
| 响应 | `{"code":200,"message":"File deleted"}` |

```bash
curl -X DELETE "$BASE_URL/s3/file?fileKey=materials/1/abc_doc.pdf" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 完整检查清单

| # | API | 方法 | 测试状态 |
|---|-----|------|----------|
| 34 | /attendance/createAttendance | POST | [ ] |
| 35 | /attendance/getAttendanceById | GET | [ ] |
| 36 | /attendance/getAttendancesByCourseId | GET | [ ] |
| 37 | /attendance/endAttendance | POST | [ ] |
| 38 | /userSign/sign | POST | [ ] |
| 39 | /userSign/checkUserSigned | GET | [ ] |
| 40 | /userSign/getSignsByAttendanceId | GET | [ ] |
| 41 | /userSign/getSignsByUserIdAndCourseId | GET | [ ] |
| 42 | /material/uploadMaterial | POST | [ ] |
| 43 | /material/getMaterialsByCourseId | GET | [ ] |
| 44 | /material/deleteMaterial | POST | [ ] |
| 45 | /material/getMaterialById | GET | [ ] |
| 46 | /s3/presigned-url/upload | POST | [ ] |
| 47 | /s3/presigned-url/download | GET | [ ] |
| 48 | /s3/file | DELETE | [ ] |

---

## API 总览

| 模块 | API 数量 | 文档 |
|------|----------|------|
| 认证 (Auth) | 3 | [Part 1](./UPGRADE_API_TEST_01_USER_AUTH.md) |
| 用户 (User) | 8 | [Part 1](./UPGRADE_API_TEST_01_USER_AUTH.md) |
| 课程 (Course) | 6 | [Part 2](./UPGRADE_API_TEST_02_COURSE.md) |
| 用户课程 (UserCourse) | 5 | [Part 2](./UPGRADE_API_TEST_02_COURSE.md) |
| 作业 (Homework) | 5 | [Part 3](./UPGRADE_API_TEST_03_HOMEWORK.md) |
| 提交作业 (SubmitHomework) | 6 | [Part 3](./UPGRADE_API_TEST_03_HOMEWORK.md) |
| 考勤 (Attendance) | 4 | Part 4 (本文档) |
| 签到 (UserSign) | 4 | Part 4 (本文档) |
| 资料 (Material) | 4 | Part 4 (本文档) |
| S3 文件 | 3 | Part 4 (本文档) |
| **总计** | **48** | |

---

**返回**: [Part 1: 认证与用户模块](./UPGRADE_API_TEST_01_USER_AUTH.md)
