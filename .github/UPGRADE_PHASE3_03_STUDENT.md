# Phase 3: 核心页面重写 - Part 3: 学生模块

> 本文档是 Phase 3 的第 3 部分，包含学生模块（主页/课程详情/作业提交/签到）

---

## 3.4 学生模块

### 3.4.1 StudentIndex（学生主页）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/StudentIndex.vue` | `frontend/src/pages/student/StudentIndex.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取学生课程列表 | GET | `/userCourse/getCoursesByUserId` |
| 通过分享码获取课程 | GET | `/course/getCourseByShareCode` |
| 加入课程 | POST | `/userCourse/joinCourse` |
| 退出课程 | POST | `/userCourse/quitCourse` |

**页面功能：**
- 显示已加入的课程列表
- 通过分享码加入课程
- 退出课程
- 点击课程进入详情

**React 实现：**

```typescript
// src/pages/student/StudentIndex.tsx
import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { PlusIcon, ArrowRightOnRectangleIcon } from '@heroicons/react/24/outline';
import { userCourseApi } from '@/api/userCourse.api';
import { courseApi } from '@/api/course.api';
import { useAuthStore } from '@/stores/authStore';
import Modal from '@/components/ui/Modal';
import CourseCard from '@/components/shared/CourseCard';

export default function StudentIndex() {
  const [isJoinOpen, setIsJoinOpen] = useState(false);
  const [shareCode, setShareCode] = useState('');
  const [joinError, setJoinError] = useState('');
  const queryClient = useQueryClient();
  const { user } = useAuthStore();

  const { data: courses, isLoading } = useQuery({
    queryKey: ['student-courses', user?.id],
    queryFn: () => userCourseApi.getCoursesByUserId(user!.id),
    enabled: !!user?.id,
  });

  const joinMutation = useMutation({
    mutationFn: async (code: string) => {
      const course = await courseApi.getCourseByShareCode(code);
      if (!course) throw new Error('Course not found');
      await userCourseApi.joinCourse(user!.id, course.id);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['student-courses'] });
      setIsJoinOpen(false);
      setShareCode('');
      setJoinError('');
    },
    onError: () => setJoinError('Invalid share code or already joined'),
  });

  const quitMutation = useMutation({
    mutationFn: (courseId: number) => userCourseApi.quitCourse(user!.id, courseId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['student-courses'] }),
  });

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-gray-900">My Courses</h1>
        <button onClick={() => setIsJoinOpen(true)} className="btn-primary flex items-center gap-2">
          <PlusIcon className="w-5 h-5" />
          Join Course
        </button>
      </div>

      {isLoading ? (
        <div className="text-center py-12">Loading...</div>
      ) : courses?.length === 0 ? (
        <div className="text-center py-12 text-gray-500">
          No courses yet. Join a course with share code!
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {courses?.map((course) => (
            <CourseCard
              key={course.id}
              course={course}
              linkTo={`/student/course/${course.id}`}
              actions={
                <button
                  onClick={(e) => {
                    e.preventDefault();
                    if (confirm('Are you sure you want to quit this course?')) {
                      quitMutation.mutate(course.id);
                    }
                  }}
                  className="p-2 text-gray-500 hover:bg-gray-100 rounded"
                  title="Quit Course"
                >
                  <ArrowRightOnRectangleIcon className="w-5 h-5" />
                </button>
              }
            />
          ))}
        </div>
      )}

      {/* Join Course Modal */}
      <Modal isOpen={isJoinOpen} onClose={() => setIsJoinOpen(false)} title="Join Course">
        <div className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Share Code
            </label>
            <input
              type="text"
              value={shareCode}
              onChange={(e) => setShareCode(e.target.value.toUpperCase())}
              placeholder="Enter 6-digit code"
              className="input-field text-center text-2xl font-mono tracking-widest"
              maxLength={6}
            />
            {joinError && <p className="mt-2 text-sm text-red-500">{joinError}</p>}
          </div>
          <button
            onClick={() => joinMutation.mutate(shareCode)}
            disabled={shareCode.length !== 6 || joinMutation.isPending}
            className="btn-primary w-full"
          >
            {joinMutation.isPending ? 'Joining...' : 'Join Course'}
          </button>
        </div>
      </Modal>
    </div>
  );
}
```

---

### 3.4.2 StudentCourseDetail（课程详情）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/StudentCourseDetail.vue` | `frontend/src/pages/student/CourseDetail.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取课程详情 | GET | `/course/getCourseById` |
| 获取作业列表 | GET | `/homework/getHomeworksByCourseId` |
| 获取用户作业提交 | GET | `/submitHomework/getSubmitByHomeworkIdAndUserId` |
| 获取考勤列表 | GET | `/attendance/getAttendancesByCourseId` |
| 检查是否已签到 | GET | `/userSign/checkUserSigned` |
| 学生签到 | POST | `/userSign/sign` |
| 获取资料列表 | GET | `/material/getMaterialsByCourseId` |

**React 实现：**

```typescript
// src/pages/student/CourseDetail.tsx
import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { courseApi } from '@/api/course.api';
import { homeworkApi } from '@/api/homework.api';
import { attendanceApi } from '@/api/attendance.api';
import { userSignApi } from '@/api/userSign.api';
import { materialApi } from '@/api/material.api';
import { useAuthStore } from '@/stores/authStore';
import clsx from 'clsx';
import dayjs from 'dayjs';
import Modal from '@/components/ui/Modal';

export default function CourseDetail() {
  const { courseId } = useParams<{ courseId: string }>();
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const [signCode, setSignCode] = useState('');
  const [signModalOpen, setSignModalOpen] = useState(false);
  const [activeAttendanceId, setActiveAttendanceId] = useState<number | null>(null);

  const { data: course } = useQuery({
    queryKey: ['course', courseId],
    queryFn: () => courseApi.getCourseById(Number(courseId)),
  });

  const { data: homeworks } = useQuery({
    queryKey: ['homeworks', courseId],
    queryFn: () => homeworkApi.getHomeworksByCourseId(Number(courseId)),
  });

  const { data: attendances } = useQuery({
    queryKey: ['attendances', courseId],
    queryFn: () => attendanceApi.getAttendancesByCourseId(Number(courseId)),
  });

  const { data: materials } = useQuery({
    queryKey: ['materials', courseId],
    queryFn: () => materialApi.getMaterialsByCourseId(Number(courseId)),
  });

  const signMutation = useMutation({
    mutationFn: () => userSignApi.sign(activeAttendanceId!, user!.id, signCode),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['attendances'] });
      setSignModalOpen(false);
      setSignCode('');
    },
  });

  const openSignModal = (attendanceId: number) => {
    setActiveAttendanceId(attendanceId);
    setSignModalOpen(true);
  };

  return (
    <div className="p-6">
      {/* Course Header */}
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h1 className="text-2xl font-bold text-gray-900">{course?.name}</h1>
        <p className="text-gray-600 mt-2">{course?.description}</p>
        <p className="text-sm text-gray-500 mt-2">Teacher: {course?.teacherName}</p>
      </div>

      {/* Tabs */}
      <Tab.Group>
        <Tab.List className="flex space-x-1 bg-gray-100 p-1 rounded-lg mb-6">
          {['Homework', 'Attendance', 'Materials'].map((tab) => (
            <Tab
              key={tab}
              className={({ selected }) =>
                clsx(
                  'w-full py-2.5 text-sm font-medium rounded-md transition-colors',
                  selected ? 'bg-white text-primary-600 shadow' : 'text-gray-600 hover:text-gray-900'
                )
              }
            >
              {tab}
            </Tab>
          ))}
        </Tab.List>

        <Tab.Panels>
          {/* Homework Tab */}
          <Tab.Panel>
            <div className="space-y-4">
              {homeworks?.map((hw) => (
                <div key={hw.id} className="bg-white rounded-lg shadow-sm p-4 flex justify-between items-center">
                  <div>
                    <h3 className="font-medium">{hw.title}</h3>
                    <p className="text-sm text-gray-500">
                      Deadline: {dayjs(hw.deadline).format('YYYY-MM-DD HH:mm')}
                    </p>
                  </div>
                  <Link
                    to={`/student/course/${courseId}/homework/${hw.id}/submit`}
                    className="btn-primary text-sm"
                  >
                    {hw.submitted ? 'View Submission' : 'Submit'}
                  </Link>
                </div>
              ))}
            </div>
          </Tab.Panel>

          {/* Attendance Tab */}
          <Tab.Panel>
            <div className="space-y-4">
              {attendances?.map((att) => {
                const isActive = !att.endTime;
                return (
                  <div key={att.id} className="bg-white rounded-lg shadow-sm p-4 flex justify-between items-center">
                    <div>
                      <p className="text-sm text-gray-500">
                        {dayjs(att.startTime).format('YYYY-MM-DD HH:mm')}
                      </p>
                      <span className={clsx(
                        'text-xs px-2 py-1 rounded-full',
                        att.signed ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-600'
                      )}>
                        {att.signed ? 'Signed' : 'Not Signed'}
                      </span>
                    </div>
                    {isActive && !att.signed && (
                      <button onClick={() => openSignModal(att.id)} className="btn-primary text-sm">
                        Sign In
                      </button>
                    )}
                  </div>
                );
              })}
            </div>
          </Tab.Panel>

          {/* Materials Tab */}
          <Tab.Panel>
            <div className="space-y-2">
              {materials?.map((mat) => (
                <a
                  key={mat.id}
                  href={mat.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="block bg-white rounded-lg shadow-sm p-4 hover:bg-gray-50"
                >
                  <span className="text-primary-600">{mat.name}</span>
                  <span className="text-sm text-gray-500 ml-2">
                    {dayjs(mat.uploadTime).format('YYYY-MM-DD')}
                  </span>
                </a>
              ))}
            </div>
          </Tab.Panel>
        </Tab.Panels>
      </Tab.Group>

      {/* Sign In Modal */}
      <Modal isOpen={signModalOpen} onClose={() => setSignModalOpen(false)} title="Sign In">
        <div className="space-y-4">
          <input
            type="text"
            value={signCode}
            onChange={(e) => setSignCode(e.target.value)}
            placeholder="Enter sign code"
            className="input-field text-center text-2xl font-mono"
            maxLength={6}
          />
          <button
            onClick={() => signMutation.mutate()}
            disabled={!signCode || signMutation.isPending}
            className="btn-primary w-full"
          >
            {signMutation.isPending ? 'Signing...' : 'Confirm'}
          </button>
        </div>
      </Modal>
    </div>
  );
}
```

---

### 3.4.3 SubmitHomework（提交作业）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/SubmitHomework.vue` | `frontend/src/pages/student/SubmitHomework.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取作业详情 | GET | `/homework/getHomeworkById` |
| 获取用户提交 | GET | `/submitHomework/getSubmitByHomeworkIdAndUserId` |
| 提交作业 | POST | `/submitHomework/submit` |
| 更新提交 | POST | `/submitHomework/updateSubmit` |

**React 实现：**

```typescript
// src/pages/student/SubmitHomework.tsx
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { homeworkApi } from '@/api/homework.api';
import { submitHomeworkApi } from '@/api/submitHomework.api';
import { useAuthStore } from '@/stores/authStore';
import dayjs from 'dayjs';
import FileUpload from '@/components/shared/FileUpload';

interface FormData {
  content: string;
  attachment?: string;
}

export default function SubmitHomework() {
  const { homeworkId, courseId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  const { data: homework } = useQuery({
    queryKey: ['homework', homeworkId],
    queryFn: () => homeworkApi.getHomeworkById(Number(homeworkId)),
  });

  const { data: submission } = useQuery({
    queryKey: ['my-submission', homeworkId, user?.id],
    queryFn: () => submitHomeworkApi.getSubmitByHomeworkIdAndUserId(Number(homeworkId), user!.id),
    enabled: !!user?.id,
  });

  const { register, handleSubmit, setValue } = useForm<FormData>({
    defaultValues: { content: submission?.content || '' },
  });

  const submitMutation = useMutation({
    mutationFn: (data: FormData) =>
      submission
        ? submitHomeworkApi.updateSubmit(submission.id, data)
        : submitHomeworkApi.submit({ ...data, homeworkId: Number(homeworkId), userId: user!.id }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['my-submission'] });
      navigate(`/student/course/${courseId}`);
    },
  });

  const isOverdue = homework && dayjs().isAfter(dayjs(homework.deadline));

  return (
    <div className="p-6 max-w-3xl mx-auto">
      {/* Homework Info */}
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h1 className="text-2xl font-bold text-gray-900">{homework?.title}</h1>
        <p className="text-gray-600 mt-2">{homework?.content}</p>
        <div className="flex gap-4 mt-4 text-sm">
          <span className="text-gray-500">
            Deadline: {dayjs(homework?.deadline).format('YYYY-MM-DD HH:mm')}
          </span>
          {isOverdue && <span className="text-red-500">Overdue</span>}
        </div>
        {homework?.attachment && (
          <a href={homework.attachment} className="text-primary-600 text-sm mt-2 block">
            View Attachment
          </a>
        )}
      </div>

      {/* Submission Form */}
      <div className="bg-white rounded-xl shadow-sm p-6">
        <h2 className="text-lg font-semibold mb-4">
          {submission ? 'Your Submission' : 'Submit Homework'}
        </h2>

        {submission?.score !== null && submission?.score !== undefined && (
          <div className="mb-4 p-3 bg-green-50 text-green-700 rounded-lg">
            Score: {submission.score} / 100
          </div>
        )}

        <form onSubmit={handleSubmit((data) => submitMutation.mutate(data))} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Content</label>
            <textarea
              {...register('content')}
              rows={6}
              className="input-field"
              placeholder="Enter your answer..."
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Attachment (Optional)
            </label>
            <FileUpload onUpload={(url) => setValue('attachment', url)} />
          </div>

          <div className="flex gap-4">
            <button
              type="button"
              onClick={() => navigate(-1)}
              className="btn-secondary flex-1"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={submitMutation.isPending || isOverdue}
              className="btn-primary flex-1"
            >
              {submitMutation.isPending ? 'Submitting...' : submission ? 'Update' : 'Submit'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
```

---

**下一部分**: [Part 4: 管理员模块](./UPGRADE_PHASE3_04_ADMIN.md)
