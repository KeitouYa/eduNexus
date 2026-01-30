# Phase 3: 核心页面重写 - Part 2: 教师模块

> 本文档是 Phase 3 的第 2 部分，包含教师模块（主页/课程详情/作业管理/考勤管理）

---

## 3.3 教师模块

### 3.3.1 TeacherIndex（教师主页）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/TeacherIndex.vue` | `frontend/src/pages/teacher/TeacherIndex.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取教师课程列表 | GET | `/course/getCoursesByTeacherId` |
| 创建课程 | POST | `/course/createCourse` |
| 删除课程 | POST | `/course/deleteCourse` |

**页面功能：**
- 显示教师创建的课程列表
- 创建新课程（弹窗表单）
- 删除课程
- 点击课程进入详情

**React 实现：**

```typescript
// src/pages/teacher/TeacherIndex.tsx
import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { PlusIcon, TrashIcon } from '@heroicons/react/24/outline';
import { courseApi } from '@/api/course.api';
import { useAuthStore } from '@/stores/authStore';
import Modal from '@/components/ui/Modal';
import CourseCard from '@/components/shared/CourseCard';
import CreateCourseForm from './components/CreateCourseForm';

export default function TeacherIndex() {
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const queryClient = useQueryClient();
  const { user } = useAuthStore();

  const { data: courses, isLoading } = useQuery({
    queryKey: ['teacher-courses', user?.id],
    queryFn: () => courseApi.getCoursesByTeacherId(user!.id),
    enabled: !!user?.id,
  });

  const deleteMutation = useMutation({
    mutationFn: courseApi.deleteCourse,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['teacher-courses'] }),
  });

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-gray-900">My Courses</h1>
        <button onClick={() => setIsCreateOpen(true)} className="btn-primary flex items-center gap-2">
          <PlusIcon className="w-5 h-5" />
          Create Course
        </button>
      </div>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : courses?.length === 0 ? (
        <div className="text-center py-12 text-gray-500">
          No courses yet. Create your first course!
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {courses?.map((course) => (
            <CourseCard
              key={course.id}
              course={course}
              linkTo={`/teacher/course/${course.id}`}
              actions={
                <button
                  onClick={(e) => { e.preventDefault(); deleteMutation.mutate(course.id); }}
                  className="p-2 text-red-500 hover:bg-red-50 rounded"
                >
                  <TrashIcon className="w-5 h-5" />
                </button>
              }
            />
          ))}
        </div>
      )}

      <Modal isOpen={isCreateOpen} onClose={() => setIsCreateOpen(false)} title="Create Course">
        <CreateCourseForm onSuccess={() => setIsCreateOpen(false)} />
      </Modal>
    </div>
  );
}
```

---

### 3.3.2 TeacherCourseDetail（课程详情）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/TeacherCourseDetail.vue` | `frontend/src/pages/teacher/CourseDetail.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取课程详情 | GET | `/course/getCourseById` |
| 更新课程 | POST | `/course/updateCourse` |
| 获取课程学生 | GET | `/userCourse/getUsersByCourseId` |
| 获取作业列表 | GET | `/homework/getHomeworksByCourseId` |
| 创建作业 | POST | `/homework/createHomework` |
| 删除作业 | POST | `/homework/deleteHomework` |
| 获取考勤列表 | GET | `/attendance/getAttendancesByCourseId` |
| 创建考勤 | POST | `/attendance/createAttendance` |
| 获取资料列表 | GET | `/material/getMaterialsByCourseId` |
| 上传资料 | POST | `/material/uploadMaterial` |
| 删除资料 | POST | `/material/deleteMaterial` |

**页面功能：**
- Tab 切换：学生列表 / 作业管理 / 考勤管理 / 资料管理
- 显示课程分享码
- 各 Tab 的 CRUD 操作

**React 实现：**

```typescript
// src/pages/teacher/CourseDetail.tsx
import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { courseApi } from '@/api/course.api';
import clsx from 'clsx';

import StudentsTab from './components/StudentsTab';
import HomeworkTab from './components/HomeworkTab';
import AttendanceTab from './components/AttendanceTab';
import MaterialsTab from './components/MaterialsTab';

const tabs = ['Students', 'Homework', 'Attendance', 'Materials'];

export default function CourseDetail() {
  const { courseId } = useParams<{ courseId: string }>();

  const { data: course, isLoading } = useQuery({
    queryKey: ['course', courseId],
    queryFn: () => courseApi.getCourseById(Number(courseId)),
    enabled: !!courseId,
  });

  if (isLoading) return <div className="p-6">Loading...</div>;
  if (!course) return <div className="p-6">Course not found</div>;

  return (
    <div className="p-6">
      {/* Course Header */}
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
        <div className="flex justify-between items-start">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">{course.name}</h1>
            <p className="text-gray-600 mt-2">{course.description}</p>
          </div>
          <div className="text-right">
            <p className="text-sm text-gray-500">Share Code</p>
            <p className="text-2xl font-mono font-bold text-primary-600">{course.shareCode}</p>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <Tab.Group>
        <Tab.List className="flex space-x-1 bg-gray-100 p-1 rounded-lg mb-6">
          {tabs.map((tab) => (
            <Tab
              key={tab}
              className={({ selected }) =>
                clsx(
                  'w-full py-2.5 text-sm font-medium rounded-md transition-colors',
                  selected
                    ? 'bg-white text-primary-600 shadow'
                    : 'text-gray-600 hover:text-gray-900'
                )
              }
            >
              {tab}
            </Tab>
          ))}
        </Tab.List>

        <Tab.Panels>
          <Tab.Panel><StudentsTab courseId={Number(courseId)} /></Tab.Panel>
          <Tab.Panel><HomeworkTab courseId={Number(courseId)} /></Tab.Panel>
          <Tab.Panel><AttendanceTab courseId={Number(courseId)} /></Tab.Panel>
          <Tab.Panel><MaterialsTab courseId={Number(courseId)} /></Tab.Panel>
        </Tab.Panels>
      </Tab.Group>
    </div>
  );
}
```

---

### 3.3.3 HomeworkDetail（作业详情/批改）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/HomeworkDetail.vue` | `frontend/src/pages/teacher/HomeworkDetail.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取作业详情 | GET | `/homework/getHomeworkById` |
| 获取提交列表 | GET | `/submitHomework/getSubmitsByHomeworkId` |
| 批改作业 | POST | `/submitHomework/gradeHomework` |

**React 实现：**

```typescript
// src/pages/teacher/HomeworkDetail.tsx
import { useParams } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { homeworkApi } from '@/api/homework.api';
import { submitHomeworkApi } from '@/api/submitHomework.api';
import dayjs from 'dayjs';

export default function HomeworkDetail() {
  const { homeworkId } = useParams<{ homeworkId: string }>();
  const queryClient = useQueryClient();

  const { data: homework } = useQuery({
    queryKey: ['homework', homeworkId],
    queryFn: () => homeworkApi.getHomeworkById(Number(homeworkId)),
  });

  const { data: submissions } = useQuery({
    queryKey: ['submissions', homeworkId],
    queryFn: () => submitHomeworkApi.getSubmitsByHomeworkId(Number(homeworkId)),
  });

  const gradeMutation = useMutation({
    mutationFn: ({ submitId, score }: { submitId: number; score: number }) =>
      submitHomeworkApi.gradeHomework(submitId, score),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['submissions'] }),
  });

  return (
    <div className="p-6">
      {/* Homework Info */}
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h1 className="text-2xl font-bold text-gray-900">{homework?.title}</h1>
        <p className="text-gray-600 mt-2">{homework?.content}</p>
        <p className="text-sm text-gray-500 mt-4">
          Deadline: {dayjs(homework?.deadline).format('YYYY-MM-DD HH:mm')}
        </p>
      </div>

      {/* Submissions Table */}
      <div className="bg-white rounded-xl shadow-sm overflow-hidden">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Student</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Submit Time</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Content</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Score</th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {submissions?.map((sub) => (
              <tr key={sub.id}>
                <td className="px-6 py-4 whitespace-nowrap">{sub.username}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {dayjs(sub.submitTime).format('MM-DD HH:mm')}
                </td>
                <td className="px-6 py-4 max-w-xs truncate">{sub.content}</td>
                <td className="px-6 py-4 whitespace-nowrap">
                  {sub.score !== null ? sub.score : '-'}
                </td>
                <td className="px-6 py-4 whitespace-nowrap">
                  <input
                    type="number"
                    min="0"
                    max="100"
                    placeholder="Score"
                    className="w-20 input-field text-sm"
                    onBlur={(e) => {
                      const score = Number(e.target.value);
                      if (score >= 0 && score <= 100) {
                        gradeMutation.mutate({ submitId: sub.id, score });
                      }
                    }}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
```

---

### 3.3.4 AttendanceDetail（考勤详情）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/AttendanceDetail.vue` | `frontend/src/pages/teacher/AttendanceDetail.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取考勤详情 | GET | `/attendance/getAttendanceById` |
| 获取签到记录 | GET | `/userSign/getSignsByAttendanceId` |
| 结束考勤 | POST | `/attendance/endAttendance` |

**React 实现：**

```typescript
// src/pages/teacher/AttendanceDetail.tsx
import { useParams } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { attendanceApi } from '@/api/attendance.api';
import { userSignApi } from '@/api/userSign.api';
import dayjs from 'dayjs';

export default function AttendanceDetail() {
  const { attendanceId } = useParams<{ attendanceId: string }>();
  const queryClient = useQueryClient();

  const { data: attendance } = useQuery({
    queryKey: ['attendance', attendanceId],
    queryFn: () => attendanceApi.getAttendanceById(Number(attendanceId)),
  });

  const { data: signs } = useQuery({
    queryKey: ['signs', attendanceId],
    queryFn: () => userSignApi.getSignsByAttendanceId(Number(attendanceId)),
  });

  const endMutation = useMutation({
    mutationFn: () => attendanceApi.endAttendance(Number(attendanceId)),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['attendance'] }),
  });

  const isActive = attendance && !attendance.endTime;

  return (
    <div className="p-6">
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Attendance Details</h1>
            <p className="text-gray-600 mt-2">
              Started: {dayjs(attendance?.startTime).format('YYYY-MM-DD HH:mm')}
            </p>
            {attendance?.endTime && (
              <p className="text-gray-600">
                Ended: {dayjs(attendance.endTime).format('YYYY-MM-DD HH:mm')}
              </p>
            )}
          </div>
          <div className="text-right">
            {isActive && (
              <>
                <p className="text-4xl font-mono font-bold text-primary-600 mb-2">
                  {attendance?.signCode}
                </p>
                <button onClick={() => endMutation.mutate()} className="btn-secondary">
                  End Attendance
                </button>
              </>
            )}
            {!isActive && (
              <span className="px-3 py-1 bg-gray-100 text-gray-600 rounded-full text-sm">
                Ended
              </span>
            )}
          </div>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm p-6">
        <h2 className="text-lg font-semibold mb-4">Sign-in Records ({signs?.length || 0})</h2>
        <div className="space-y-2">
          {signs?.map((sign) => (
            <div key={sign.id} className="flex justify-between items-center py-2 border-b">
              <span>{sign.username}</span>
              <span className="text-sm text-gray-500">
                {dayjs(sign.signTime).format('HH:mm:ss')}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
```

---

**下一部分**: [Part 3: 学生模块](./UPGRADE_PHASE3_03_STUDENT.md)
