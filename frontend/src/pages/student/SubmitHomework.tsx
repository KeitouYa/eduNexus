import { useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { ArrowLeftIcon } from '@heroicons/react/24/outline';
import { homeworkApi } from '@/api/homework.api';
import { submitHomeworkApi } from '@/api/submitHomework.api';
import { useAuthStore } from '@/store/authStore';
import dayjs from 'dayjs';

interface FormData {
  note: string;
}

export default function SubmitHomework() {
  const { homeworkId, courseId } = useParams<{ homeworkId: string; courseId: string }>();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const queryClient = useQueryClient();

  // Fetch homework details
  const { data: homework, isLoading: homeworkLoading } = useQuery({
    queryKey: ['homework', homeworkId],
    queryFn: () => homeworkApi.getHomeworkById(Number(homeworkId)),
    enabled: !!homeworkId,
  });

  // Fetch existing submission
  const { data: submission, isLoading: submissionLoading } = useQuery({
    queryKey: ['my-submission', homeworkId, user?.id],
    queryFn: () => submitHomeworkApi.getSubmitByHomeworkIdAndUserId(Number(homeworkId), user!.id),
    enabled: !!homeworkId && !!user?.id,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormData>({
    defaultValues: { note: '' },
  });

  // Update form when submission data loads
  useEffect(() => {
    if (submission) {
      reset({ note: submission.note || '' });
    }
  }, [submission, reset]);

  // Submit mutation
  const submitMutation = useMutation({
    mutationFn: async (data: FormData) => {
      if (submission) {
        // Update existing submission
        return submitHomeworkApi.updateSubmit({
          submitHomeworkId: submission.id,
          note: data.note,
          path: submission.submitPath || '',
          name: submission.submitName || '',
        });
      } else {
        // Create new submission
        return submitHomeworkApi.submit({
          userId: user!.id,
          homeworkId: Number(homeworkId),
          note: data.note,
        });
      }
    },
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['my-submission'] });
        queryClient.invalidateQueries({ queryKey: ['student-homeworks'] });
        navigate(`/student/course/${courseId}`);
      }
    },
  });

  const isOverdue = homework && dayjs().isAfter(dayjs(homework.deadline));
  const isGraded = submission?.grade !== null && submission?.grade !== undefined && submission?.grade !== '';

  if (homeworkLoading || submissionLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-3xl mx-auto">
        {/* Back Button */}
        <button
          onClick={() => navigate(`/student/course/${courseId}`)}
          className="flex items-center gap-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeftIcon className="w-5 h-5" />
          Back to Course
        </button>

        {/* Homework Info */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
          <h1 className="text-2xl font-bold text-gray-900">{homework?.title}</h1>
          <p className="text-gray-600 mt-4 whitespace-pre-wrap">{homework?.content}</p>
          <div className="flex items-center gap-4 mt-4 text-sm">
            <span className={isOverdue ? 'text-red-500' : 'text-gray-500'}>
              Deadline: {dayjs(homework?.deadline).format('YYYY-MM-DD HH:mm')}
            </span>
            {isOverdue && (
              <span className="px-2 py-0.5 bg-red-100 text-red-600 rounded text-xs">
                Overdue
              </span>
            )}
          </div>
          <div className="text-sm text-gray-500 mt-2">
            Released: {dayjs(homework?.releaseTime).format('YYYY-MM-DD HH:mm')}
          </div>
        </div>

        {/* Grade Display (if graded) */}
        {isGraded && (
          <div className="bg-green-50 border border-green-200 rounded-xl p-6 mb-6">
            <h2 className="text-lg font-semibold text-green-800 mb-2">Graded</h2>
            <div className="flex items-center gap-4">
              <div>
                <span className="text-sm text-green-600">Score:</span>
                <span className="ml-2 text-2xl font-bold text-green-700">{submission?.grade}</span>
              </div>
            </div>
            {submission?.comments && (
              <div className="mt-4">
                <span className="text-sm text-green-600">Comments:</span>
                <p className="mt-1 text-green-800 whitespace-pre-wrap">{submission.comments}</p>
              </div>
            )}
          </div>
        )}

        {/* Submission Form */}
        <div className="bg-white rounded-xl shadow-sm p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">
            {submission ? 'Your Submission' : 'Submit Homework'}
          </h2>

          {submission && (
            <div className="mb-4 text-sm text-gray-500">
              Submitted at: {dayjs(submission.submitTime).format('YYYY-MM-DD HH:mm')}
            </div>
          )}

          <form onSubmit={handleSubmit((data) => submitMutation.mutate(data))} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Answer / Notes
              </label>
              <textarea
                {...register('note', { required: 'Please enter your answer' })}
                rows={8}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent resize-none"
                placeholder="Enter your answer here..."
                disabled={isGraded}
              />
              {errors.note && (
                <p className="mt-1 text-sm text-red-500">{errors.note.message}</p>
              )}
            </div>

            {/* File attachment info (if exists) */}
            {submission?.submitPath && (
              <div className="p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">Attachment: </span>
                <a
                  href={submission.submitPath}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-sm text-blue-600 hover:underline"
                >
                  {submission.submitName || 'View File'}
                </a>
              </div>
            )}

            <div className="flex gap-4 pt-4">
              <button
                type="button"
                onClick={() => navigate(`/student/course/${courseId}`)}
                className="flex-1 px-4 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={submitMutation.isPending || isOverdue || isGraded}
                className="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {submitMutation.isPending
                  ? 'Submitting...'
                  : isGraded
                  ? 'Already Graded'
                  : submission
                  ? 'Update Submission'
                  : 'Submit'}
              </button>
            </div>

            {isOverdue && !submission && (
              <p className="text-center text-sm text-red-500">
                This homework is overdue. You cannot submit anymore.
              </p>
            )}
          </form>
        </div>
      </div>
    </div>
  );
}
