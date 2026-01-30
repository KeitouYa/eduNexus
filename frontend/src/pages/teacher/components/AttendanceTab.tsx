import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { PlusIcon, TrashIcon, EyeIcon, StopIcon } from '@heroicons/react/24/outline';
import { attendanceApi } from '@/api/attendance.api';
import { useAuthStore } from '@/store/authStore';
import Modal from '@/components/ui/Modal';
import dayjs from 'dayjs';

interface AttendanceTabProps {
  courseId: number;
}

export default function AttendanceTab({ courseId }: AttendanceTabProps) {
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [deleteConfirm, setDeleteConfirm] = useState<number | null>(null);
  const queryClient = useQueryClient();
  const { user } = useAuthStore();

  const { data: attendances, isLoading } = useQuery({
    queryKey: ['course-attendances', courseId],
    queryFn: () => attendanceApi.getAttendancesByCourseId(user!.id, courseId),
    enabled: !!user?.id,
  });

  const deleteMutation = useMutation({
    mutationFn: attendanceApi.deleteAttendance,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['course-attendances', courseId] });
      setDeleteConfirm(null);
    },
  });

  const endMutation = useMutation({
    mutationFn: attendanceApi.endAttendance,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['course-attendances', courseId] });
    },
  });

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <h3 className="text-lg font-semibold text-gray-900">
          Attendance Records ({attendances?.length || 0})
        </h3>
        <button
          onClick={() => setIsCreateOpen(true)}
          className="flex items-center gap-2 px-3 py-2 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700 transition-colors"
        >
          <PlusIcon className="w-4 h-4" />
          Start Attendance
        </button>
      </div>

      {!attendances || attendances.length === 0 ? (
        <div className="bg-white rounded-xl shadow-sm p-8 text-center">
          <p className="text-gray-500">No attendance records yet.</p>
        </div>
      ) : (
        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Code
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Start Time
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  End Time
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Status
                </th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Actions
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {attendances.map((attendance) => {
                const isActive = !attendance.endTime;
                return (
                  <tr key={attendance.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="font-mono text-lg font-bold text-blue-600">
                        {attendance.code}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {dayjs(attendance.startTime).format('YYYY-MM-DD HH:mm')}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {attendance.endTime
                        ? dayjs(attendance.endTime).format('YYYY-MM-DD HH:mm')
                        : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-2 py-1 text-xs font-medium rounded-full ${
                          isActive
                            ? 'bg-green-100 text-green-600'
                            : 'bg-gray-100 text-gray-600'
                        }`}
                      >
                        {isActive ? 'Active' : 'Ended'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right">
                      <div className="flex items-center justify-end gap-2">
                        <Link
                          to={`/teacher/attendance/${attendance.id}`}
                          className="text-blue-600 hover:text-blue-800 p-1 rounded hover:bg-blue-50 transition-colors"
                          title="View details"
                        >
                          <EyeIcon className="w-5 h-5" />
                        </Link>
                        {isActive && (
                          <button
                            onClick={() => endMutation.mutate(attendance.id)}
                            disabled={endMutation.isPending}
                            className="text-orange-600 hover:text-orange-800 p-1 rounded hover:bg-orange-50 transition-colors disabled:opacity-50"
                            title="End attendance"
                          >
                            <StopIcon className="w-5 h-5" />
                          </button>
                        )}
                        <button
                          onClick={() => setDeleteConfirm(attendance.id)}
                          className="text-red-600 hover:text-red-800 p-1 rounded hover:bg-red-50 transition-colors"
                          title="Delete attendance"
                        >
                          <TrashIcon className="w-5 h-5" />
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {/* Create Attendance Modal */}
      <Modal
        isOpen={isCreateOpen}
        onClose={() => setIsCreateOpen(false)}
        title="Start Attendance"
        size="sm"
      >
        <CreateAttendanceForm
          courseId={courseId}
          onSuccess={() => setIsCreateOpen(false)}
        />
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal
        isOpen={deleteConfirm !== null}
        onClose={() => setDeleteConfirm(null)}
        title="Delete Attendance"
        size="sm"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            Are you sure you want to delete this attendance record?
          </p>
          <div className="flex justify-end gap-3">
            <button
              onClick={() => setDeleteConfirm(null)}
              className="px-4 py-2 text-sm font-medium text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200 transition-colors"
            >
              Cancel
            </button>
            <button
              onClick={() => deleteConfirm && deleteMutation.mutate(deleteConfirm)}
              disabled={deleteMutation.isPending}
              className="px-4 py-2 text-sm font-medium text-white bg-red-600 rounded-md hover:bg-red-700 transition-colors disabled:opacity-50"
            >
              {deleteMutation.isPending ? 'Deleting...' : 'Delete'}
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
}

// Create Attendance Form Component
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const createAttendanceSchema = z.object({
  deadline: z.string().min(1, 'End time is required'),
});

type CreateAttendanceFormData = z.infer<typeof createAttendanceSchema>;

interface CreateAttendanceFormProps {
  courseId: number;
  onSuccess: () => void;
}

function CreateAttendanceForm({ courseId, onSuccess }: CreateAttendanceFormProps) {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<CreateAttendanceFormData>({
    resolver: zodResolver(createAttendanceSchema),
    defaultValues: {
      deadline: '',
    },
  });

  const mutation = useMutation({
    mutationFn: attendanceApi.createAttendance,
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['course-attendances', courseId] });
        reset();
        onSuccess();
      }
    },
  });

  const onSubmit = (data: CreateAttendanceFormData) => {
    if (!user?.id) return;
    mutation.mutate({
      userId: user.id,
      courseId,
      deadline: data.deadline,
    });
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label htmlFor="deadline" className="block text-sm font-medium text-gray-700">
          End Time *
        </label>
        <input
          id="deadline"
          type="datetime-local"
          {...register('deadline')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
        />
        {errors.deadline && (
          <p className="mt-1 text-sm text-red-600">{errors.deadline.message}</p>
        )}
        <p className="mt-1 text-xs text-gray-500">
          A random sign-in code will be generated automatically.
        </p>
      </div>

      {mutation.isError && (
        <div className="rounded-md bg-red-50 p-3">
          <p className="text-sm text-red-800">Failed to start attendance. Please try again.</p>
        </div>
      )}

      {mutation.data && mutation.data.status !== 0 && (
        <div className="rounded-md bg-red-50 p-3">
          <p className="text-sm text-red-800">{mutation.data.msg}</p>
        </div>
      )}

      <div className="flex justify-end gap-3 pt-4">
        <button
          type="submit"
          disabled={mutation.isPending}
          className="px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {mutation.isPending ? 'Starting...' : 'Start Attendance'}
        </button>
      </div>
    </form>
  );
}
