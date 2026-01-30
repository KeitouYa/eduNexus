# Phase 3: 核心页面重写 - Part 1: 概述与认证模块

> 本文档是 Phase 3 的第 1 部分，包含概述和认证模块（登录/注册/忘记密码）

---

## 3.1 概述

### 目标

- 将 12 个 Vue 2 页面重写为 React 18 + TypeScript
- 使用 React Query 管理服务端状态
- 使用 react-hook-form + zod 处理表单
- 使用 Tailwind CSS 重构 UI（英文界面）

### 模块划分

| 模块 | 页面数 | 文档 |
|------|--------|------|
| 认证模块 | 3 | 本文档 |
| 教师模块 | 4 | [Part 2](./UPGRADE_PHASE3_02_TEACHER.md) |
| 学生模块 | 3 | [Part 3](./UPGRADE_PHASE3_03_STUDENT.md) |
| 管理员模块 | 1 | [Part 4](./UPGRADE_PHASE3_04_ADMIN.md) |
| 公共模块 | 1 + 组件 | [Part 5](./UPGRADE_PHASE3_05_COMMON.md) |

---

## 3.2 认证模块

### 3.2.1 Login（登录页）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/Login.vue` | `frontend/src/pages/auth/Login.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 登录 | POST | `/auth/login` |

**页面功能：**
- 用户名/密码输入
- 表单验证
- 登录后根据角色跳转
- 链接到注册和忘记密码

**React 实现：**

```typescript
// src/pages/auth/Login.tsx
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { ROUTES } from '@/routes/routes';

const schema = z.object({
  username: z.string().min(1, 'Username is required'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
});

type FormData = z.infer<typeof schema>;

export default function Login() {
  const { login, isLoggingIn, loginError } = useAuth();
  const { register, handleSubmit, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <div className="max-w-md w-full p-8 bg-white rounded-xl shadow-lg">
        <h2 className="text-3xl font-bold text-center text-gray-900 mb-8">
          Sign in to eduNexus
        </h2>

        {loginError && (
          <div className="mb-4 p-3 bg-red-50 text-red-600 rounded-lg text-sm">
            Invalid username or password
          </div>
        )}

        <form onSubmit={handleSubmit((data) => login(data))} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Username
            </label>
            <input {...register('username')} className="input-field" />
            {errors.username && (
              <p className="mt-1 text-sm text-red-500">{errors.username.message}</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Password
            </label>
            <input {...register('password')} type="password" className="input-field" />
            {errors.password && (
              <p className="mt-1 text-sm text-red-500">{errors.password.message}</p>
            )}
          </div>

          <button type="submit" disabled={isLoggingIn} className="btn-primary w-full">
            {isLoggingIn ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <div className="mt-6 flex justify-between text-sm">
          <Link to={ROUTES.REGISTER} className="text-primary-600 hover:underline">
            Create account
          </Link>
          <Link to={ROUTES.FORGET_PASSWORD} className="text-primary-600 hover:underline">
            Forgot password?
          </Link>
        </div>
      </div>
    </div>
  );
}
```

---

### 3.2.2 Register（注册页）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/Register.vue` | `frontend/src/pages/auth/Register.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 注册 | POST | `/user/register` |

**页面功能：**
- 用户名/密码/邮箱/手机号输入
- 角色选择（学生/教师）
- 表单验证
- 注册成功跳转登录

**React 实现：**

```typescript
// src/pages/auth/Register.tsx
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { useMutation } from '@tanstack/react-query';
import { authApi } from '@/api/auth.api';
import { ROUTES } from '@/routes/routes';

const schema = z.object({
  username: z.string().min(3, 'Username must be at least 3 characters'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  confirmPassword: z.string(),
  email: z.string().email('Invalid email address'),
  phone: z.string().regex(/^1[3-9]\d{9}$/, 'Invalid phone number'),
  role: z.number(),
}).refine((data) => data.password === data.confirmPassword, {
  message: "Passwords don't match",
  path: ['confirmPassword'],
});

type FormData = z.infer<typeof schema>;

export default function Register() {
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: { role: 0 },
  });

  const mutation = useMutation({
    mutationFn: authApi.register,
    onSuccess: () => navigate(ROUTES.LOGIN),
  });

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12">
      <div className="max-w-md w-full p-8 bg-white rounded-xl shadow-lg">
        <h2 className="text-3xl font-bold text-center text-gray-900 mb-8">
          Create Account
        </h2>

        {mutation.isError && (
          <div className="mb-4 p-3 bg-red-50 text-red-600 rounded-lg text-sm">
            Registration failed. Please try again.
          </div>
        )}

        <form onSubmit={handleSubmit((data) => mutation.mutate(data))} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
            <input {...register('username')} className="input-field" />
            {errors.username && <p className="mt-1 text-sm text-red-500">{errors.username.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
            <input {...register('email')} type="email" className="input-field" />
            {errors.email && <p className="mt-1 text-sm text-red-500">{errors.email.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Phone</label>
            <input {...register('phone')} className="input-field" />
            {errors.phone && <p className="mt-1 text-sm text-red-500">{errors.phone.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Password</label>
            <input {...register('password')} type="password" className="input-field" />
            {errors.password && <p className="mt-1 text-sm text-red-500">{errors.password.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Confirm Password</label>
            <input {...register('confirmPassword')} type="password" className="input-field" />
            {errors.confirmPassword && <p className="mt-1 text-sm text-red-500">{errors.confirmPassword.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Role</label>
            <select {...register('role', { valueAsNumber: true })} className="input-field">
              <option value={0}>Student</option>
              <option value={1}>Teacher</option>
            </select>
          </div>

          <button type="submit" disabled={mutation.isPending} className="btn-primary w-full mt-6">
            {mutation.isPending ? 'Creating...' : 'Create Account'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-gray-600">
          Already have an account?{' '}
          <Link to={ROUTES.LOGIN} className="text-primary-600 hover:underline">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
```

---

### 3.2.3 ForgetPassword（忘记密码）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/ForgetPassword.vue` | `frontend/src/pages/auth/ForgetPassword.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 重置密码 | POST | `/user/forgetPassword` |

**React 实现：**

```typescript
// src/pages/auth/ForgetPassword.tsx
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { useMutation } from '@tanstack/react-query';
import { authApi } from '@/api/auth.api';
import { ROUTES } from '@/routes/routes';

const schema = z.object({
  email: z.string().email('Invalid email address'),
  newPassword: z.string().min(6, 'Password must be at least 6 characters'),
  confirmPassword: z.string(),
}).refine((data) => data.newPassword === data.confirmPassword, {
  message: "Passwords don't match",
  path: ['confirmPassword'],
});

type FormData = z.infer<typeof schema>;

export default function ForgetPassword() {
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  const mutation = useMutation({
    mutationFn: authApi.forgetPassword,
    onSuccess: () => navigate(ROUTES.LOGIN),
  });

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <div className="max-w-md w-full p-8 bg-white rounded-xl shadow-lg">
        <h2 className="text-3xl font-bold text-center text-gray-900 mb-2">
          Reset Password
        </h2>
        <p className="text-center text-gray-600 mb-8">
          Enter your email and new password
        </p>

        {mutation.isSuccess && (
          <div className="mb-4 p-3 bg-green-50 text-green-600 rounded-lg text-sm">
            Password reset successful!
          </div>
        )}

        <form onSubmit={handleSubmit((data) => mutation.mutate(data))} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
            <input {...register('email')} type="email" className="input-field" />
            {errors.email && <p className="mt-1 text-sm text-red-500">{errors.email.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">New Password</label>
            <input {...register('newPassword')} type="password" className="input-field" />
            {errors.newPassword && <p className="mt-1 text-sm text-red-500">{errors.newPassword.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Confirm Password</label>
            <input {...register('confirmPassword')} type="password" className="input-field" />
            {errors.confirmPassword && <p className="mt-1 text-sm text-red-500">{errors.confirmPassword.message}</p>}
          </div>

          <button type="submit" disabled={mutation.isPending} className="btn-primary w-full mt-6">
            {mutation.isPending ? 'Resetting...' : 'Reset Password'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm">
          <Link to={ROUTES.LOGIN} className="text-primary-600 hover:underline">
            Back to Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
```

---

**下一部分**: [Part 2: 教师模块](./UPGRADE_PHASE3_02_TEACHER.md)
