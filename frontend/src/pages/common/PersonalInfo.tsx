import { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { userApi } from '@/api/user.api';
import { useAuthStore } from '@/store/authStore';
import UserAvatar from '@/components/shared/UserAvatar';
import Header from '@/components/shared/Header';

const profileSchema = z.object({
  username: z.string().min(2, 'Username must be at least 2 characters'),
  realName: z.string().optional(),
  phone: z.string().optional(),
  college: z.string().optional(),
  faculty: z.string().optional(),
  userNumber: z.string().optional(),
});

const passwordSchema = z
  .object({
    oldPassword: z.string().min(1, 'Current password is required'),
    newPassword: z.string().min(6, 'New password must be at least 6 characters'),
    confirmPassword: z.string(),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: "Passwords don't match",
    path: ['confirmPassword'],
  });

type ProfileFormData = z.infer<typeof profileSchema>;
type PasswordFormData = z.infer<typeof passwordSchema>;

const roleLabels: Record<number, string> = {
  0: 'Student',
  1: 'Teacher',
  2: 'Admin',
};

function classNames(...classes: string[]) {
  return classes.filter(Boolean).join(' ');
}

export default function PersonalInfo() {
  const { user } = useAuthStore();
  const [successMsg, setSuccessMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  const profileForm = useForm<ProfileFormData>({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      username: user?.username || '',
      realName: user?.realName || '',
      phone: user?.phone || '',
      college: user?.college || '',
      faculty: user?.faculty || '',
      userNumber: user?.userNumber || '',
    },
  });

  const passwordForm = useForm<PasswordFormData>({
    resolver: zodResolver(passwordSchema),
    defaultValues: { oldPassword: '', newPassword: '', confirmPassword: '' },
  });

  // Update form when user data changes
  useEffect(() => {
    if (user) {
      profileForm.reset({
        username: user.username || '',
        realName: user.realName || '',
        phone: user.phone || '',
        college: user.college || '',
        faculty: user.faculty || '',
        userNumber: user.userNumber || '',
      });
    }
  }, [user, profileForm]);

  const updateProfileMutation = useMutation({
    mutationFn: (data: ProfileFormData) =>
      userApi.updateUser({ ...data, userId: user!.id }),
    onSuccess: (result) => {
      if (result.status === 0) {
        setSuccessMsg('Profile updated successfully');
        setErrorMsg('');
        setTimeout(() => setSuccessMsg(''), 3000);
      } else {
        setErrorMsg(result.msg || 'Failed to update profile');
      }
    },
    onError: () => {
      setErrorMsg('Failed to update profile');
    },
  });

  const updatePasswordMutation = useMutation({
    mutationFn: (data: PasswordFormData) =>
      userApi.updatePassword({
        userId: user!.id,
        oldPassword: data.oldPassword,
        newPassword: data.newPassword,
      }),
    onSuccess: (result) => {
      if (result.status === 0) {
        passwordForm.reset();
        setSuccessMsg('Password changed successfully');
        setErrorMsg('');
        setTimeout(() => setSuccessMsg(''), 3000);
      } else {
        setErrorMsg(result.msg || 'Failed to change password');
      }
    },
    onError: () => {
      setErrorMsg('Failed to change password');
    },
  });

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />
      <div className="p-6">
        <div className="max-w-2xl mx-auto">
          <h1 className="text-2xl font-bold text-gray-900 mb-6">Personal Information</h1>

        {successMsg && (
          <div className="mb-4 p-3 bg-green-50 text-green-700 rounded-lg border border-green-200">
            {successMsg}
          </div>
        )}

        {errorMsg && (
          <div className="mb-4 p-3 bg-red-50 text-red-700 rounded-lg border border-red-200">
            {errorMsg}
          </div>
        )}

        {/* Avatar Section */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6 flex items-center gap-6">
          <UserAvatar user={user} size="lg" />
          <div>
            <h2 className="text-xl font-semibold text-gray-900">{user?.username}</h2>
            <p className="text-gray-500">{roleLabels[user?.role ?? 0]}</p>
            {user?.userNumber && (
              <p className="text-sm text-gray-400 mt-1">ID: {user.userNumber}</p>
            )}
          </div>
        </div>

        {/* Tabs */}
        <Tab.Group>
          <Tab.List className="flex space-x-1 bg-white rounded-xl p-1 shadow-sm mb-6">
            {['Profile', 'Password'].map((tab) => (
              <Tab
                key={tab}
                className={({ selected }) =>
                  classNames(
                    'w-full py-2.5 text-sm font-medium rounded-lg transition-colors',
                    selected
                      ? 'bg-blue-600 text-white shadow'
                      : 'text-gray-600 hover:text-gray-900 hover:bg-gray-100'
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
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Username
                  </label>
                  <input
                    {...profileForm.register('username')}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {profileForm.formState.errors.username && (
                    <p className="mt-1 text-sm text-red-500">
                      {profileForm.formState.errors.username.message}
                    </p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Real Name
                  </label>
                  <input
                    {...profileForm.register('realName')}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Phone
                  </label>
                  <input
                    {...profileForm.register('phone')}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      College
                    </label>
                    <input
                      {...profileForm.register('college')}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      Faculty
                    </label>
                    <input
                      {...profileForm.register('faculty')}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Student/Employee Number
                  </label>
                  <input
                    {...profileForm.register('userNumber')}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>

                <button
                  type="submit"
                  disabled={updateProfileMutation.isPending}
                  className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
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
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {passwordForm.formState.errors.oldPassword && (
                    <p className="mt-1 text-sm text-red-500">
                      {passwordForm.formState.errors.oldPassword.message}
                    </p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    New Password
                  </label>
                  <input
                    {...passwordForm.register('newPassword')}
                    type="password"
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {passwordForm.formState.errors.newPassword && (
                    <p className="mt-1 text-sm text-red-500">
                      {passwordForm.formState.errors.newPassword.message}
                    </p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Confirm New Password
                  </label>
                  <input
                    {...passwordForm.register('confirmPassword')}
                    type="password"
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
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
                  className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {updatePasswordMutation.isPending ? 'Changing...' : 'Change Password'}
                </button>
              </form>
            </Tab.Panel>
          </Tab.Panels>
        </Tab.Group>
        </div>
      </div>
    </div>
  );
}
