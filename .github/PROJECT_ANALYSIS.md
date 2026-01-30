# eduNexus 项目现状分析报告

---

## 一、前端分析 (front/)

### 1.1 路由和页面列表（12个路由）

| 路由路径 | 组件名 | 页面标题 | 用途 |
|---------|--------|---------|------|
| `/` | LoginView | 登录 | 用户登录 |
| `/register` | RegisterView | 注册 | 用户注册 |
| `/forgetPassword` | ForgetPassword | 忘记密码 | 密码找回 |
| `/teacherView` | TeacherView | GDUT教学 | 教师主页 |
| `/studentView` | StudentView | GDUT学习 | 学生主页 |
| `/adminView` | AdminView | 管理 | 管理员主页 |
| `/teacherCourse` | TeacherCourse | 教师课程 | 教师课程详情 |
| `/studentCourse` | StudentCourse | 学生课程 | 学生课程详情 |
| `/me` | MyInfo | 我的 | 个人信息 |
| `/addUser` | AddUser | 添加新用户 | 管理员添加用户 |
| `/unit` | UnitTest | 组件测试 | 测试页面 |
| `/testView` | TestView | test | 测试页面 |

### 1.2 API 调用统计

**总计：约 65 处 axios 请求**

| 文件 | API 调用数 |
|------|-----------|
| TeacherCourse.vue | 22 处 |
| StudentCourse.vue | 20 处 |
| TeacherView.vue | 5 处 |
| StudentView.vue | 5 处 |
| AdminView.vue | 4 处 |
| ForgetPassword.vue | 3 处 |
| LoginView.vue | 1 处 |
| RegisterView.vue | 1 处 |
| MyInfo.vue | 1 处 |
| OssUpload.vue | 1 处 |
| OssUpload2.vue | 1 处 |
| TimeView.vue | 1 处 |

### 1.3 组件列表（17个组件）

| 组件名 | 用途 |
|--------|------|
| AllHeader.vue | 通用头部 |
| Carousel.vue | 轮播图 |
| CourseHeader.vue | 课程头部 |
| CourseList.vue | 课程列表 |
| CreateForm.vue | 创建表单 |
| DropDown.vue | 下拉菜单 |
| EChartsView.vue | 图表展示 |
| FileView.vue | 文件展示 |
| FimTime.vue | 时间组件 |
| NowTime.vue | 当前时间 |
| OssUpload.vue | OSS上传 |
| OssUpload2.vue | OSS上传2 |
| TabsHor.vue | 水平标签 |
| TimeDown.vue | 倒计时 |
| TimeSelect.vue | 时间选择 |
| TimeView.vue | 时间视图 |
| Title.vue | 标题组件 |

---

## 二、后端分析 (EducationOnlineDemo/)

### 2.1 API 接口列表（9个 Controller，共 44 个端点）

#### UserController (`/user`) - 12个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findAll` | GET | 查询所有用户 |
| `/deleteUserById` | GET | 删除用户 |
| `/addUser` | GET | 添加用户 |
| `/adminAddUser` | GET | 管理员添加用户 |
| `/login` | GET | 用户登录 |
| `/updateUser` | GET | 更新用户信息 |
| `/register` | GET | 用户注册 |
| `/sendMessageToPhone` | GET | 发送验证码 |
| `/changePassword` | GET | 修改密码 |
| `/checkMessageToPhone` | GET | 验证验证码 |
| `/searchUserByStr` | GET | 模糊搜索用户 |

#### CourseController (`/course`) - 10个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findTeachCourse` | GET | 查询教授的课程 |
| `/findCourseByStr` | GET | 模糊查询课程 |
| `/findCourseByTime` | GET | 按学期查询课程 |
| `/findLearnCourseByTime` | GET | 按学期查询学习课程 |
| `/deleteCourse` | GET | 删除课程 |
| `/addCourse` | GET | 添加课程 |
| `/findAllLearnCourse` | GET | 查询所有学习课程 |
| `/findLearnCourseByStr` | GET | 模糊查询学习课程 |
| `/findTeacherByCourserId` | GET | 根据课程查教师 |

#### AttendanceController (`/attendance`) - 6个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/addAttendance` | GET | 发布考勤 |
| `/findNotEndAttendance` | GET | 查询未截止考勤 |
| `/findAttendanceFkId` | GET | 查询考勤列表 |
| `/deleteAttendance` | GET | 删除考勤 |
| `/findStudentSignSituation` | GET | 查询学生签到情况 |
| `/findTotalAttendanceSituation` | GET | 考勤统计分析 |

#### HomeworkController (`/homework`) - 8个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findAllHomework` | GET | 查询所有作业 |
| `/findStudentSubmitHomework` | GET | 查询已提交作业 |
| `/findStudentNotSubmitHomework` | GET | 查询未提交作业 |
| `/deleteHomework` | GET | 删除作业 |
| `/submitHomeworkSituationAll` | GET | 作业情况统计 |
| `/findHomeworkByStr` | GET | 模糊查询作业 |
| `/releaseHomework` | GET | 发布作业 |

#### SubmitHomeworkController (`/SubmitHomeworkController`) - 3个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findByHomeworkId` | GET | 查询作业提交列表 |
| `/addTeacherCommentsAndGrade` | GET | 批改作业 |
| `/submitMyHomework` | GET | 提交作业 |

#### UserCourseController (`/usercourse`) - 3个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/selectUserInCourseByCourseIdC` | GET | 查询课程成员 |
| `/deleteUserFormCourse` | GET | 退课 |
| `/joinCourse` | GET | 加入课程 |

#### UserSignController (`/usersign`) - 6个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findUserSignNum` | GET | 查询签到人数 |
| `/findUserSignInfo` | GET | 查询签到列表 |
| `/updateUserSign` | GET | 更新签到状态 |
| `/addUserSign` | GET | 添加签到 |
| `/studentSign` | GET | 学生签到 |
| `/studentSignAuto` | GET | 自动签到 |

#### MaterialController (`/material`) - 2个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/findAllMaterialByFk` | GET | 查询课程资料 |
| `/deleteFile` | GET | 删除资料 |

#### OssController - 2个端点
| 端点 | 方法 | 功能 |
|------|------|------|
| `/oss/policy` | GET | 获取OSS上传凭证 |
| `/oss/uploadFile` | POST | 文件上传回调 |

### 2.2 用户角色和权限

| 角色 | user_role | access | 权限说明 |
|------|-----------|--------|---------|
| 学生 | "学生" | "0" | 加入课程、提交作业、签到 |
| 教师 | "教师" | "1" | 创建课程、发布作业、发起考勤、批改作业 |
| 管理员 | "管理员" | "2" | 用户管理（增删查） |

### 2.3 当前认证机制

**无 JWT/Token 认证**，当前实现：
- 登录时验证用户名 + MD5密码 + 角色
- 前端通过 `localStorage` 存储用户信息
- 无 session 管理，无 token 刷新机制
- 无路由守卫保护

位置：`UserController.java:86-100`

### 2.4 OSS 相关代码位置

| 文件 | 说明 |
|------|------|
| `OssConstant.java` | 阿里云 OSS 配置（accessId, accessKey, endpoint, bucket） |
| `OssController.java` | OSS 上传策略生成 + 文件上传处理 |
| `OssUpload.vue` | 前端 OSS 直传组件 |
| `OssUpload2.vue` | 前端 OSS 直传组件2 |

---

## 三、数据库结构分析

### 3.1 核心表（8张表）

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   t_user    │────<│ t_user_course│>────│  t_course   │
│  (用户表)    │     │ (用户-课程)  │     │  (课程表)   │
└─────────────┘     └─────────────┘     └─────────────┘
       │                                       │
       │                                       │
       ▼                                       ▼
┌─────────────┐                         ┌─────────────┐
│ t_user_sign │                         │t_attendance │
│ (签到记录)   │<────────────────────────│  (考勤表)   │
└─────────────┘                         └─────────────┘
       │
       │
┌─────────────┐     ┌─────────────────┐  ┌─────────────┐
│ t_homework  │────<│t_submit_homework│  │ t_material  │
│  (作业表)   │     │  (提交作业表)    │  │  (资料表)   │
└─────────────┘     └─────────────────┘  └─────────────┘
```

### 3.2 表结构详情

| 表名 | 字段数 | 主要字段 | 外键关系 |
|------|--------|---------|---------|
| `t_user` | 12 | user_id, user_name, user_password, phone, user_role, access | - |
| `t_course` | 9 | course_id, course_name, course_code, semester, term | fk_user_id → t_user |
| `t_user_course` | 6 | user_course_id, total_grade | fk_user_id, fk_course_id |
| `t_homework` | 12 | homework_id, title, content, deadline, homework_path | fk_user_id, fk_course_id |
| `t_submit_homework` | 11 | submit_homework_id, grade, submit_path, comments | fk_user_id, fk_homework_id |
| `t_attendance` | 11 | attendance_id, info, deadline, is_end | fk_user_id, fk_course_id |
| `t_user_sign` | 6 | user_sign_id, sign_result | fk_user_id, fk_attendance_id |
| `t_material` | 9 | material_id, material_name, material_path | fk_user_id, fk_course_id |

### 3.3 数据库视图（11个）

用于复杂查询的预定义视图：
- `studentlogin`
- `teacherlogin`
- `adminlogin`
- `users_in_course_info_view`
- `user_sign_info`
- `attendance_situation_all`
- `all_course_attendance_situation_statistic`
- `submithomework_situation_all`
- `user_submit_homework_in_course_info`
- `v1` - `v5`

---

## 四、关键数据汇总（升级前基准）

| 指标 | 数量 |
|------|------|
| 前端路由数 | 12 |
| 前端页面数 | 12 |
| 前端组件数 | 17 |
| 前端 API 调用处 | ~65 |
| 后端 Controller 数 | 9 |
| 后端 API 端点数 | 44 |
| 数据库表数 | 8 |
| 数据库视图数 | 11 |
| 用户角色数 | 3 |

---

## 五、升级需改造的关键点

### 5.1 前端（重写）
- 65 处 API 调用 → React Query 统一管理
- 12 个页面 → React 组件重写
- 17 个组件 → React 组件重写
- 无状态管理 → Zustand 全局状态
- 无路由守卫 → React Router + 权限控制

### 5.2 后端（改造）
- 无认证 → JWT + Refresh Token
- 阿里云 OSS → AWS S3
- 所有接口都是 GET → 规范 RESTful（POST/PUT/DELETE）

### 5.3 新增
- Docker 容器化
- GitHub Actions CI/CD

---

## 六、发现的问题

1. **无 JWT 认证**：仅靠 localStorage 存用户信息，安全性差
2. **HTTP 方法不规范**：所有后端接口都用 GET 方法
3. **OSS 配置硬编码**：accessKey 等敏感信息直接写在代码中
4. **无路由守卫**：前端页面无权限保护
5. **无统一错误处理**：前后端都缺乏统一的错误处理机制

---

*报告生成时间：2026-01-28*
