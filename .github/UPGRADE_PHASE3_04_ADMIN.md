# Phase 3: 核心页面重写 - Part 4: 管理员模块

> 本文档是 Phase 3 的第 4 部分，包含管理员模块（用户管理）

---

## 3.5 管理员模块

### 3.5.1 AdminIndex（管理员主页/用户管理）

**文件映射：**
| 旧文件 | 新文件 |
|--------|--------|
| `vue/src/views/AdminIndex.vue` | `frontend/src/pages/admin/AdminIndex.tsx` |

**调用 API：**
| API | 方法 | 端点 |
|-----|------|------|
| 获取所有用户 | GET | `/user/getAllUsers` |
| 删除用户 | POST | `/user/deleteUser` |

**页面功能：**
- 显示所有用户列表（表格）
- 按角色筛选
- 搜索用户
- 删除用户

**React 实现：**

```typescript
// src/pages/admin/AdminIndex.tsx
import { useState, useMemo } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { MagnifyingGlassIcon, TrashIcon } from '@heroicons/react/24/outline';
import { userApi } from '@/api/user.api';
import clsx from 'clsx';

const roleLabels: Record<number, string> = {
  0: 'Student',
  1: 'Teacher',
  2: 'Admin',
};

const roleColors: Record<number, string> = {
  0: 'bg-blue-100 text-blue-700',
  1: 'bg-green-100 text-green-700',
  2: 'bg-purple-100 text-purple-700',
};

export default function AdminIndex() {
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState<number | 'all'>('all');
  const queryClient = useQueryClient();

  const { data: users, isLoading } = useQuery({
    queryKey: ['all-users'],
    queryFn: userApi.getAllUsers,
  });

  const deleteMutation = useMutation({
    mutationFn: userApi.deleteUser,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['all-users'] }),
  });

  const filteredUsers = useMemo(() => {
    if (!users) return [];
    return users.filter((user) => {
      const matchesSearch =
        user.username.toLowerCase().includes(search.toLowerCase()) ||
        user.email.toLowerCase().includes(search.toLowerCase());
      const matchesRole = roleFilter === 'all' || user.role === roleFilter;
      return matchesSearch && matchesRole;
    });
  }, [users, search, roleFilter]);

  const handleDelete = (userId: number, username: string) => {
    if (confirm(`Are you sure you want to delete user "${username}"?`)) {
      deleteMutation.mutate(userId);
    }
  };

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold text-gray-900 mb-6">User Management</h1>

      {/* Filters */}
      <div className="bg-white rounded-xl shadow-sm p-4 mb-6">
        <div className="flex flex-col sm:flex-row gap-4">
          {/* Search */}
          <div className="relative flex-1">
            <MagnifyingGlassIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search by username or email..."
              className="input-field pl-10"
            />
          </div>

          {/* Role Filter */}
          <div className="flex gap-2">
            <button
              onClick={() => setRoleFilter('all')}
              className={clsx(
                'px-4 py-2 rounded-lg text-sm font-medium transition-colors',
                roleFilter === 'all'
                  ? 'bg-gray-900 text-white'
                  : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
              )}
            >
              All
            </button>
            {[0, 1, 2].map((role) => (
              <button
                key={role}
                onClick={() => setRoleFilter(role)}
                className={clsx(
                  'px-4 py-2 rounded-lg text-sm font-medium transition-colors',
                  roleFilter === role
                    ? 'bg-gray-900 text-white'
                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                )}
              >
                {roleLabels[role]}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Users Table */}
      <div className="bg-white rounded-xl shadow-sm overflow-hidden">
        {isLoading ? (
          <div className="p-8 text-center text-gray-500">Loading...</div>
        ) : filteredUsers.length === 0 ? (
          <div className="p-8 text-center text-gray-500">No users found</div>
        ) : (
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  ID
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Username
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Email
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Phone
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Role
                </th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Actions
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredUsers.map((user) => (
                <tr key={user.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {user.id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="flex items-center">
                      <div className="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-sm font-medium text-gray-600">
                        {user.username.charAt(0).toUpperCase()}
                      </div>
                      <span className="ml-3 font-medium text-gray-900">{user.username}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {user.email}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {user.phone}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span
                      className={clsx(
                        'px-2 py-1 text-xs font-medium rounded-full',
                        roleColors[user.role]
                      )}
                    >
                      {roleLabels[user.role]}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right">
                    {user.role !== 2 && (
                      <button
                        onClick={() => handleDelete(user.id, user.username)}
                        className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors"
                        title="Delete User"
                      >
                        <TrashIcon className="w-5 h-5" />
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {/* Table Footer */}
        <div className="bg-gray-50 px-6 py-3 border-t border-gray-200">
          <p className="text-sm text-gray-500">
            Showing {filteredUsers.length} of {users?.length || 0} users
          </p>
        </div>
      </div>
    </div>
  );
}
```

---

### 3.5.2 User API

**src/api/user.api.ts：**

```typescript
import apiClient from './client';

export interface User {
  id: number;
  username: string;
  email: string;
  phone: string;
  role: number;
  avatar?: string;
}

export const userApi = {
  getAllUsers: async (): Promise<User[]> => {
    const response = await apiClient.get('/user/getAllUsers');
    return response.data.data;
  },

  deleteUser: async (userId: number): Promise<void> => {
    await apiClient.post('/user/deleteUser', { userId });
  },

  getUserInfo: async (userId: number): Promise<User> => {
    const response = await apiClient.get('/user/getUserInfo', { params: { userId } });
    return response.data.data;
  },

  updateUserInfo: async (data: Partial<User>): Promise<void> => {
    await apiClient.post('/user/updateUserInfo', data);
  },

  updatePassword: async (data: { userId: number; oldPassword: string; newPassword: string }): Promise<void> => {
    await apiClient.post('/user/updatePassword', data);
  },
};
```

---

### 3.5.3 管理员统计面板（可选扩展）

如需添加统计面板，可在 AdminIndex 顶部添加：

```typescript
// Statistics Cards (Optional)
const stats = useMemo(() => {
  if (!users) return { total: 0, students: 0, teachers: 0, admins: 0 };
  return {
    total: users.length,
    students: users.filter((u) => u.role === 0).length,
    teachers: users.filter((u) => u.role === 1).length,
    admins: users.filter((u) => u.role === 2).length,
  };
}, [users]);

// JSX
<div className="grid grid-cols-1 sm:grid-cols-4 gap-4 mb-6">
  <div className="bg-white rounded-xl shadow-sm p-4">
    <p className="text-sm text-gray-500">Total Users</p>
    <p className="text-2xl font-bold text-gray-900">{stats.total}</p>
  </div>
  <div className="bg-white rounded-xl shadow-sm p-4">
    <p className="text-sm text-gray-500">Students</p>
    <p className="text-2xl font-bold text-blue-600">{stats.students}</p>
  </div>
  <div className="bg-white rounded-xl shadow-sm p-4">
    <p className="text-sm text-gray-500">Teachers</p>
    <p className="text-2xl font-bold text-green-600">{stats.teachers}</p>
  </div>
  <div className="bg-white rounded-xl shadow-sm p-4">
    <p className="text-sm text-gray-500">Admins</p>
    <p className="text-2xl font-bold text-purple-600">{stats.admins}</p>
  </div>
</div>
```

---

**下一部分**: [Part 5: 公共模块](./UPGRADE_PHASE3_05_COMMON.md)
