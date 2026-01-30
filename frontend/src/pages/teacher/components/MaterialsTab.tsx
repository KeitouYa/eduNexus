import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { PlusIcon, TrashIcon, DocumentIcon, ArrowDownTrayIcon } from '@heroicons/react/24/outline';
import { materialApi } from '@/api/material.api';
import { useAuthStore } from '@/store/authStore';
import Modal from '@/components/ui/Modal';
import dayjs from 'dayjs';

interface MaterialsTabProps {
  courseId: number;
}

export default function MaterialsTab({ courseId }: MaterialsTabProps) {
  const [isUploadOpen, setIsUploadOpen] = useState(false);
  const [deleteConfirm, setDeleteConfirm] = useState<number | null>(null);
  const queryClient = useQueryClient();

  const { data: materials, isLoading } = useQuery({
    queryKey: ['course-materials', courseId],
    queryFn: () => materialApi.getMaterialsByCourseId(courseId),
  });

  const deleteMutation = useMutation({
    mutationFn: materialApi.deleteMaterial,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['course-materials', courseId] });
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
          Course Materials ({materials?.length || 0})
        </h3>
        <button
          onClick={() => setIsUploadOpen(true)}
          className="flex items-center gap-2 px-3 py-2 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700 transition-colors"
        >
          <PlusIcon className="w-4 h-4" />
          Upload Material
        </button>
      </div>

      {!materials || materials.length === 0 ? (
        <div className="bg-white rounded-xl shadow-sm p-8 text-center">
          <p className="text-gray-500">No materials uploaded yet.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {materials.map((material) => (
            <div
              key={material.id}
              className="bg-white rounded-xl shadow-sm p-4 border border-gray-100 hover:shadow-md transition-shadow"
            >
              <div className="flex items-start gap-3">
                <div className="p-2 bg-blue-50 rounded-lg">
                  <DocumentIcon className="w-6 h-6 text-blue-600" />
                </div>
                <div className="flex-1 min-w-0">
                  <h4 className="font-medium text-gray-900 truncate" title={material.name}>
                    {material.name}
                  </h4>
                  <p className="text-xs text-gray-500 mt-1">
                    {dayjs(material.uploadTime).format('YYYY-MM-DD HH:mm')}
                  </p>
                  <p className="text-xs text-gray-400 mt-0.5">
                    by {material.username}
                  </p>
                </div>
              </div>
              <div className="flex items-center justify-end gap-2 mt-3 pt-3 border-t border-gray-100">
                <a
                  href={material.path}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-blue-600 hover:text-blue-800 p-1 rounded hover:bg-blue-50 transition-colors"
                  title="Download"
                >
                  <ArrowDownTrayIcon className="w-5 h-5" />
                </a>
                <button
                  onClick={() => setDeleteConfirm(material.id)}
                  className="text-red-600 hover:text-red-800 p-1 rounded hover:bg-red-50 transition-colors"
                  title="Delete"
                >
                  <TrashIcon className="w-5 h-5" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Upload Material Modal */}
      <Modal
        isOpen={isUploadOpen}
        onClose={() => setIsUploadOpen(false)}
        title="Upload Material"
        size="md"
      >
        <UploadMaterialForm
          courseId={courseId}
          onSuccess={() => setIsUploadOpen(false)}
        />
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal
        isOpen={deleteConfirm !== null}
        onClose={() => setDeleteConfirm(null)}
        title="Delete Material"
        size="sm"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            Are you sure you want to delete this material?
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

// Upload Material Form Component
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const uploadMaterialSchema = z.object({
  name: z.string().min(1, 'File name is required'),
  path: z.string().min(1, 'File URL is required'),
});

type UploadMaterialFormData = z.infer<typeof uploadMaterialSchema>;

interface UploadMaterialFormProps {
  courseId: number;
  onSuccess: () => void;
}

function UploadMaterialForm({ courseId, onSuccess }: UploadMaterialFormProps) {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<UploadMaterialFormData>({
    resolver: zodResolver(uploadMaterialSchema),
    defaultValues: {
      name: '',
      path: '',
    },
  });

  const mutation = useMutation({
    mutationFn: materialApi.uploadMaterial,
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['course-materials', courseId] });
        reset();
        onSuccess();
      }
    },
  });

  const onSubmit = (data: UploadMaterialFormData) => {
    if (!user?.id) return;
    mutation.mutate({
      userId: user.id,
      courseId,
      name: data.name,
      path: data.path,
    });
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label htmlFor="name" className="block text-sm font-medium text-gray-700">
          File Name *
        </label>
        <input
          id="name"
          type="text"
          {...register('name')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter file name"
        />
        {errors.name && <p className="mt-1 text-sm text-red-600">{errors.name.message}</p>}
      </div>

      <div>
        <label htmlFor="path" className="block text-sm font-medium text-gray-700">
          File URL *
        </label>
        <input
          id="path"
          type="text"
          {...register('path')}
          className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
          placeholder="Enter file URL (e.g., from OSS)"
        />
        {errors.path && <p className="mt-1 text-sm text-red-600">{errors.path.message}</p>}
        <p className="mt-1 text-xs text-gray-500">
          Upload your file to cloud storage first, then paste the URL here.
        </p>
      </div>

      {mutation.isError && (
        <div className="rounded-md bg-red-50 p-3">
          <p className="text-sm text-red-800">Failed to upload material. Please try again.</p>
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
          {mutation.isPending ? 'Uploading...' : 'Upload Material'}
        </button>
      </div>
    </form>
  );
}
