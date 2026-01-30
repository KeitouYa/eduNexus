import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { PlusIcon, TrashIcon, EyeIcon } from '@heroicons/react/24/outline';
import { homeworkApi } from '@/api/homework.api';
import { useAuthStore } from '@/store/authStore';
import Modal from '@/components/ui/Modal';
import dayjs from 'dayjs';

interface HomeworkTabProps {
  courseId: number;
}

export default function HomeworkTab({ courseId }: HomeworkTabProps) {
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [deleteConfirm, setDeleteConfirm] = useState<number | null>(null);
  const queryClient = useQueryClient();
  const { user } = useAuthStore();

  const { data: homeworks, isLoading } = useQuery({
    queryKey: ['course-homeworks', courseId],
    queryFn: () => homeworkApi.getHomeworksByCourseId(user!.id, courseId),
    enabled: !!user?.id,
  });

  const deleteMutation = useMutation({
    mutationFn: homeworkApi.deleteHomework,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['course-homeworks', courseId] });
      setDeleteConfirm(null);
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
          Homework ({homeworks?.length || 0})
        </h3>
        <button
          onClick={() => setIsCreateOpen(true)}
          className="flex items-center gap-2 px-3 py-2 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700 transition-colors"
        >
          <PlusIcon className="w-4 h-4" />
          Create Homework
        </button>
      </div>

      {!homeworks || homeworks.length === 0 ? (
        <div className="bg-white rounded-xl shadow-sm p-8 text-center">
          <p className="text-gray-500">No homework assigned yet.</p>
        </div>
      ) : (
        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Title
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Deadline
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
              {homeworks.map((homework) => {
                const isOverdue = dayjs(homework.deadline).isBefore(dayjs());
                return (
                  <tr key={homework.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4">
                      <div className="text-sm font-medium text-gray-900">{homework.title}</div>
                      <div className="text-sm text-gray-500 truncate max-w-xs">
                        {homework.content}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {dayjs(homework.deadline).format('YYYY-MM-DD HH:mm')}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-2 py-1 text-xs font-medium rounded-full ${
                          isOverdue
                            ? 'bg-gray-100 text-gray-600'
                            : 'bg-green-100 text-green-600'
                        }`}
                      >
                        {isOverdue ? 'Closed' : 'Active'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right">
                      <div className="flex items-center justify-end gap-2">
                        <Link
                          to={`/teacher/homework/${homework.id}`}
                          className="text-blue-600 hover:text-blue-800 p-1 rounded hover:bg-blue-50 transition-colors"
                          title="View submissions"
                        >
                          <EyeIcon className="w-5 h-5" />
                        </Link>
                        <button
                          onClick={() => setDeleteConfirm(homework.id)}
                          className="text-red-600 hover:text-red-800 p-1 rounded hover:bg-red-50 transition-colors"
                          title="Delete homework"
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

      {/* Create Homework Modal */}
      <Modal
        isOpen={isCreateOpen}
        onClose={() => setIsCreateOpen(false)}
        title="Create Homework"
        size="lg"
      >
        <CreateHomeworkForm
          courseId={courseId}
          onSuccess={() => setIsCreateOpen(false)}
        />
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal
        isOpen={deleteConfirm !== null}
        onClose={() => setDeleteConfirm(null)}
        title="Delete Homework"
        size="sm"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            Are you sure you want to delete this homework? All submissions will also be deleted.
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

// Create Homework Form Component
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const createHomeworkSchema = z.object({
  title: z.string().min(1, 'Title is required'),
  content: z.string().min(1, 'Content is required'),
  deadline: z.string().min(1, 'Deadline is required'),
});

type CreateHomeworkFormData = z.infer<typeof createHomeworkSchema>;

interface CreateHomeworkFormProps {
  courseId: number;
  onSuccess: () => void;
}

function CreateHomeworkForm({ courseId, onSuccess }: CreateHomeworkFormProps) {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<CreateHomeworkFormData>({
    resolver: zodResolver(createHomeworkSchema),
    defaultValues: {
      title: '',
      content: '',
      deadline: '',
    },
  });

  const mutation = useMutation({
    mutationFn: homeworkApi.createHomework,
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['course-homeworks', courseId] });
        reset();
        onSuccess();
      }
    },
  });

  const onSubmit = (data: CreateHomeworkFormData) => {
    if (!user?.id) return;
    mutation.mutate({
      userId: user.id,
      courseId,
      title: data.title,
      content: data.content,
      deadline: data.deadline,
    });
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label htmlFor="title" className="block text-sm font-medium text-gray-700">
          Title *
        </label>
        <input
          id="title"
          type="text"
          {...register('title')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter homework title"
        />
        {errors.title && <p className="mt-1 text-sm text-red-600">{errors.title.message}</p>}
      </div>

      <div>
        <label htmlFor="content" className="block text-sm font-medium text-gray-700">
          Description *
        </label>
        <textarea
          id="content"
          {...register('content')}
          rows={4}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter homework description and requirements"
        />
        {errors.content && <p className="mt-1 text-sm text-red-600">{errors.content.message}</p>}
      </div>

      <div>
        <label htmlFor="deadline" className="block text-sm font-medium text-gray-700">
          Deadline *
        </label>
        <input
          id="deadline"
          type="datetime-local"
          {...register('deadline')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
        />
        {errors.deadline && <p className="mt-1 text-sm text-red-600">{errors.deadline.message}</p>}
      </div>

      {mutation.isError && (
        <div className="rounded-md bg-red-50 p-3">
          <p className="text-sm text-red-800">Failed to create homework. Please try again.</p>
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
          {mutation.isPending ? 'Creating...' : 'Create Homework'}
        </button>
      </div>
    </form>
  );
}
