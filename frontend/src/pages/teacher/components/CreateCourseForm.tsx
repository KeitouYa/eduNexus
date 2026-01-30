import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { courseApi } from '@/api/course.api';
import { useAuthStore } from '@/store/authStore';

const createCourseSchema = z.object({
  name: z.string().min(1, 'Course name is required'),
  introduce: z.string().optional(),
  semester: z.string().min(1, 'Semester is required'),
  term: z.string().min(1, 'Term is required'),
});

type CreateCourseFormData = z.infer<typeof createCourseSchema>;

interface CreateCourseFormProps {
  onSuccess: () => void;
}

export default function CreateCourseForm({ onSuccess }: CreateCourseFormProps) {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<CreateCourseFormData>({
    resolver: zodResolver(createCourseSchema),
    defaultValues: {
      name: '',
      introduce: '',
      semester: new Date().getFullYear().toString(),
      term: 'Spring',
    },
  });

  const mutation = useMutation({
    mutationFn: courseApi.createCourse,
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['teacher-courses'] });
        reset();
        onSuccess();
      }
    },
  });

  const onSubmit = (data: CreateCourseFormData) => {
    if (!user?.id) return;
    mutation.mutate({
      name: data.name,
      introduce: data.introduce || '',
      semester: data.semester,
      term: data.term,
      userId: user.id,
    });
  };

  const currentYear = new Date().getFullYear();
  const years = [currentYear - 1, currentYear, currentYear + 1];

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label htmlFor="name" className="block text-sm font-medium text-gray-700">
          Course Name *
        </label>
        <input
          id="name"
          type="text"
          {...register('name')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter course name"
        />
        {errors.name && <p className="mt-1 text-sm text-red-600">{errors.name.message}</p>}
      </div>

      <div>
        <label htmlFor="introduce" className="block text-sm font-medium text-gray-700">
          Description
        </label>
        <textarea
          id="introduce"
          {...register('introduce')}
          rows={3}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter course description"
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label htmlFor="semester" className="block text-sm font-medium text-gray-700">
            Year *
          </label>
          <select
            id="semester"
            {...register('semester')}
            className="mt-1 block w-full px-3 py-2 border border-gray-300 bg-white rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          >
            {years.map((year) => (
              <option key={year} value={year.toString()}>
                {year}
              </option>
            ))}
          </select>
          {errors.semester && <p className="mt-1 text-sm text-red-600">{errors.semester.message}</p>}
        </div>

        <div>
          <label htmlFor="term" className="block text-sm font-medium text-gray-700">
            Term *
          </label>
          <select
            id="term"
            {...register('term')}
            className="mt-1 block w-full px-3 py-2 border border-gray-300 bg-white rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          >
            <option value="Spring">Spring</option>
            <option value="Fall">Fall</option>
            <option value="Summer">Summer</option>
            <option value="Winter">Winter</option>
          </select>
          {errors.term && <p className="mt-1 text-sm text-red-600">{errors.term.message}</p>}
        </div>
      </div>

      {mutation.isError && (
        <div className="rounded-md bg-red-50 p-3">
          <p className="text-sm text-red-800">Failed to create course. Please try again.</p>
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
          {mutation.isPending ? 'Creating...' : 'Create Course'}
        </button>
      </div>
    </form>
  );
}
