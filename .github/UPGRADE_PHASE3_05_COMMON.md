# Phase 3: 核心页面重写 - Part 5: 公共模块与通用组件

> 本文档是 Phase 3 的第 5 部分，包含公共模块（个人信息）和通用组件

---

## 3.6 公共模块

### 3.6.1 PersonalInfo（个人信息）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/PersonalInfo.vue` | `frontend/src/pages/common/PersonalInfo.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取用户信息 | GET | `/user/getUserInfo` |
| 更新用户信息 | POST | `/user/updateUserInfo` |
| 修改密码 | POST | `/user/updatePassword` |

**React 实现：**

```typescript
// src/pages/common/PersonalInfo.tsx
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { userApi } from '@/api/user.api';
import { useAuthStore } from '@/stores/authStore';
import clsx from 'clsx';
import UserAvatar from '@/components/shared/UserAvatar';

const profileSchema = z.object({
  username: z.string().min(3, 'Username must be at least 3 characters'),
  email: z.string().email('Invalid email'),
  phone: z.string().regex(/^1[3-9]\d{9}$/, 'Invalid phone number'),
});

const passwordSchema = z.object({
  oldPassword: z.string().min(1, 'Current password is required'),
  newPassword: z.string().min(6, 'New password must be at least 6 characters'),
  confirmPassword: z.string(),
}).refine((data) => data.newPassword === data.confirmPassword, {
  message: "Passwords don't match",
  path: ['confirmPassword'],
});

export default function PersonalInfo() {
  const { user, updateUser } = useAuthStore();
  const queryClient = useQueryClient();
  const [successMsg, setSuccessMsg] = useState('');

  const profileForm = useForm({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      username: user?.username || '',
      email: user?.email || '',
      phone: user?.phone || '',
    },
  });

  const passwordForm = useForm({
    resolver: zodResolver(passwordSchema),
    defaultValues: { oldPassword: '', newPassword: '', confirmPassword: '' },
  });

  const updateProfileMutation = useMutation({
    mutationFn: (data: z.infer<typeof profileSchema>) =>
      userApi.updateUserInfo({ ...data, id: user!.id }),
    onSuccess: (_, data) => {
      updateUser(data);
      setSuccessMsg('Profile updated successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    },
  });

  const updatePasswordMutation = useMutation({
    mutationFn: (data: z.infer<typeof passwordSchema>) =>
      userApi.updatePassword({
        userId: user!.id,
        oldPassword: data.oldPassword,
        newPassword: data.newPassword,
      }),
    onSuccess: () => {
      passwordForm.reset();
      setSuccessMsg('Password changed successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    },
  });

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Personal Information</h1>

      {successMsg && (
        <div className="mb-4 p-3 bg-green-50 text-green-700 rounded-lg">{successMsg}</div>
      )}

      {/* Avatar Section */}
      <div className="bg-white rounded-xl shadow-sm p-6 mb-6 flex items-center gap-6">
        <UserAvatar user={user} size="lg" />
        <div>
          <h2 className="text-xl font-semibold">{user?.username}</h2>
          <p className="text-gray-500">
            {user?.role === 0 ? 'Student' : user?.role === 1 ? 'Teacher' : 'Admin'}
          </p>
        </div>
      </div>

      {/* Tabs */}
      <Tab.Group>
        <Tab.List className="flex space-x-1 bg-gray-100 p-1 rounded-lg mb-6">
          {['Profile', 'Password'].map((tab) => (
            <Tab
              key={tab}
              className={({ selected }) =>
                clsx(
                  'w-full py-2.5 text-sm font-medium rounded-md transition-colors',
                  selected ? 'bg-white text-primary-600 shadow' : 'text-gray-600'
                )
              }
            >
              {tab}
            </Tab>
          ))}
        </Tab.List>

        <Tab.Panels>
          {/* Profile Tab */}
          <Tab.Panel>
            <form
              onSubmit={profileForm.handleSubmit((data) => updateProfileMutation.mutate(data))}
              className="bg-white rounded-xl shadow-sm p-6 space-y-4"
            >
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
                <input {...profileForm.register('username')} className="input-field" />
                {profileForm.formState.errors.username && (
                  <p className="mt-1 text-sm text-red-500">
                    {profileForm.formState.errors.username.message}
                  </p>
                )}
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                <input {...profileForm.register('email')} type="email" className="input-field" />
                {profileForm.formState.errors.email && (
                  <p className="mt-1 text-sm text-red-500">
                    {profileForm.formState.errors.email.message}
                  </p>
                )}
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Phone</label>
                <input {...profileForm.register('phone')} className="input-field" />
                {profileForm.formState.errors.phone && (
                  <p className="mt-1 text-sm text-red-500">
                    {profileForm.formState.errors.phone.message}
                  </p>
                )}
              </div>
              <button
                type="submit"
                disabled={updateProfileMutation.isPending}
                className="btn-primary w-full"
              >
                {updateProfileMutation.isPending ? 'Saving...' : 'Save Changes'}
              </button>
            </form>
          </Tab.Panel>

          {/* Password Tab */}
          <Tab.Panel>
            <form
              onSubmit={passwordForm.handleSubmit((data) => updatePasswordMutation.mutate(data))}
              className="bg-white rounded-xl shadow-sm p-6 space-y-4"
            >
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Current Password
                </label>
                <input
                  {...passwordForm.register('oldPassword')}
                  type="password"
                  className="input-field"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">New Password</label>
                <input
                  {...passwordForm.register('newPassword')}
                  type="password"
                  className="input-field"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Confirm New Password
                </label>
                <input
                  {...passwordForm.register('confirmPassword')}
                  type="password"
                  className="input-field"
                />
                {passwordForm.formState.errors.confirmPassword && (
                  <p className="mt-1 text-sm text-red-500">
                    {passwordForm.formState.errors.confirmPassword.message}
                  </p>
                )}
              </div>
              <button
                type="submit"
                disabled={updatePasswordMutation.isPending}
                className="btn-primary w-full"
              >
                {updatePasswordMutation.isPending ? 'Changing...' : 'Change Password'}
              </button>
            </form>
          </Tab.Panel>
        </Tab.Panels>
      </Tab.Group>
    </div>
  );
}
```

---

## 3.7 通用组件

### 3.7.1 CourseCard

```typescript
// src/components/shared/CourseCard.tsx
import { Link } from 'react-router-dom';
import { ReactNode } from 'react';

interface Course {
  id: number;
  name: string;
  description?: string;
  cover?: string;
  teacherName?: string;
}

interface Props {
  course: Course;
  linkTo: string;
  actions?: ReactNode;
}

export default function CourseCard({ course, linkTo, actions }: Props) {
  return (
    <Link to={linkTo} className="block bg-white rounded-xl shadow-sm overflow-hidden hover:shadow-md transition-shadow">
      <div className="h-32 bg-gradient-to-br from-primary-500 to-primary-700" />
      <div className="p-4">
        <div className="flex justify-between items-start">
          <div className="flex-1 min-w-0">
            <h3 className="font-semibold text-gray-900 truncate">{course.name}</h3>
            {course.description && (
              <p className="text-sm text-gray-500 mt-1 line-clamp-2">{course.description}</p>
            )}
            {course.teacherName && (
              <p className="text-xs text-gray-400 mt-2">Teacher: {course.teacherName}</p>
            )}
          </div>
          {actions && <div onClick={(e) => e.stopPropagation()}>{actions}</div>}
        </div>
      </div>
    </Link>
  );
}
```

### 3.7.2 Modal

```typescript
// src/components/ui/Modal.tsx
import { Fragment, ReactNode } from 'react';
import { Dialog, Transition } from '@headlessui/react';
import { XMarkIcon } from '@heroicons/react/24/outline';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  title: string;
  children: ReactNode;
}

export default function Modal({ isOpen, onClose, title, children }: Props) {
  return (
    <Transition appear show={isOpen} as={Fragment}>
      <Dialog as="div" className="relative z-50" onClose={onClose}>
        <Transition.Child
          as={Fragment}
          enter="ease-out duration-300" enterFrom="opacity-0" enterTo="opacity-100"
          leave="ease-in duration-200" leaveFrom="opacity-100" leaveTo="opacity-0"
        >
          <div className="fixed inset-0 bg-black/25" />
        </Transition.Child>

        <div className="fixed inset-0 overflow-y-auto">
          <div className="flex min-h-full items-center justify-center p-4">
            <Transition.Child
              as={Fragment}
              enter="ease-out duration-300" enterFrom="opacity-0 scale-95" enterTo="opacity-100 scale-100"
              leave="ease-in duration-200" leaveFrom="opacity-100 scale-100" leaveTo="opacity-0 scale-95"
            >
              <Dialog.Panel className="w-full max-w-md bg-white rounded-xl shadow-xl p-6">
                <div className="flex justify-between items-center mb-4">
                  <Dialog.Title className="text-lg font-semibold">{title}</Dialog.Title>
                  <button onClick={onClose} className="p-1 hover:bg-gray-100 rounded">
                    <XMarkIcon className="w-5 h-5" />
                  </button>
                </div>
                {children}
              </Dialog.Panel>
            </Transition.Child>
          </div>
        </div>
      </Dialog>
    </Transition>
  );
}
```

### 3.7.3 UserAvatar

```typescript
// src/components/shared/UserAvatar.tsx
import clsx from 'clsx';

interface Props {
  user: { username: string; avatar?: string } | null;
  size?: 'sm' | 'md' | 'lg';
}

const sizes = {
  sm: 'w-8 h-8 text-sm',
  md: 'w-10 h-10 text-base',
  lg: 'w-16 h-16 text-2xl',
};

export default function UserAvatar({ user, size = 'md' }: Props) {
  if (user?.avatar) {
    return <img src={user.avatar} alt={user.username} className={clsx('rounded-full object-cover', sizes[size])} />;
  }
  return (
    <div className={clsx('rounded-full bg-primary-100 text-primary-700 flex items-center justify-center font-medium', sizes[size])}>
      {user?.username?.charAt(0).toUpperCase() || '?'}
    </div>
  );
}
```

### 3.7.4 FileUpload

```typescript
// src/components/shared/FileUpload.tsx
import { useState, useRef } from 'react';
import { CloudArrowUpIcon } from '@heroicons/react/24/outline';
import { uploadApi } from '@/api/upload.api';

interface Props {
  onUpload: (url: string) => void;
  accept?: string;
}

export default function FileUpload({ onUpload, accept = '*' }: Props) {
  const [uploading, setUploading] = useState(false);
  const [fileName, setFileName] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  const handleChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploading(true);
    setFileName(file.name);
    try {
      const url = await uploadApi.uploadFile(file);
      onUpload(url);
    } catch (error) {
      console.error('Upload failed:', error);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div
      onClick={() => inputRef.current?.click()}
      className="border-2 border-dashed border-gray-300 rounded-lg p-6 text-center cursor-pointer hover:border-primary-500 transition-colors"
    >
      <input ref={inputRef} type="file" accept={accept} onChange={handleChange} className="hidden" />
      <CloudArrowUpIcon className="w-10 h-10 mx-auto text-gray-400" />
      <p className="mt-2 text-sm text-gray-600">
        {uploading ? 'Uploading...' : fileName || 'Click to upload file'}
      </p>
    </div>
  );
}
```

---

## 3.8 Phase 3 文件变更汇总

| 类型 | 文件数 | 说明 |
|------|--------|------|
| 页面组件 | 12 | 认证3 + 教师4 + 学生3 + 管理员1 + 公共1 |
| 通用组件 | 8 | Modal, Button, Input, Loading, CourseCard, UserAvatar, FileUpload, Toast |
| API 模块 | 7 | auth, user, course, userCourse, homework, submitHomework, attendance, material |
| Hooks | 4 | useAuth, useCourses, useHomework, useToast |

---

**返回**: [Phase 3 概述](./UPGRADE_PHASE3_01_AUTH.md)
