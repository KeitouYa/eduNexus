import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { PlusIcon, ArrowRightOnRectangleIcon } from '@heroicons/react/24/outline';
import { userCourseApi } from '@/api/userCourse.api';
import { useAuthStore } from '@/store/authStore';
import Modal from '@/components/ui/Modal';
import CourseCard from '@/components/shared/CourseCard';
import Header from '@/components/shared/Header';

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
      const result = await userCourseApi.joinCourse(user!.id, code);
      if (result.status !== 0) {
        throw new Error(result.msg || 'Failed to join course');
      }
      return result;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['student-courses'] });
      setIsJoinOpen(false);
      setShareCode('');
      setJoinError('');
    },
    onError: (error: Error) => {
      setJoinError(error.message || 'Invalid share code or already joined');
    },
  });

  const quitMutation = useMutation({
    mutationFn: (courseId: number) => userCourseApi.quitCourse(user!.id, courseId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['student-courses'] });
    },
  });

  const handleJoinCourse = () => {
    setJoinError('');
    joinMutation.mutate(shareCode);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-2xl font-bold text-gray-900">My Courses</h1>
          <button
            onClick={() => setIsJoinOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
          >
            <PlusIcon className="w-5 h-5" />
            Join Course
          </button>
        </div>

        {isLoading ? (
          <div className="text-center py-12">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
            <p className="mt-2 text-gray-500">Loading courses...</p>
          </div>
        ) : courses?.length === 0 ? (
          <div className="text-center py-12 bg-white rounded-xl shadow-sm">
            <div className="text-gray-400 mb-4">
              <svg className="w-16 h-16 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
              </svg>
            </div>
            <p className="text-gray-500 mb-4">No courses yet. Join a course with share code!</p>
            <button
              onClick={() => setIsJoinOpen(true)}
              className="inline-flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
            >
              <PlusIcon className="w-5 h-5" />
              Join Course
            </button>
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
                      e.stopPropagation();
                      if (confirm('Are you sure you want to quit this course?')) {
                        quitMutation.mutate(course.id);
                      }
                    }}
                    className="p-2 text-gray-400 hover:text-red-500 hover:bg-red-50 rounded-lg transition-colors"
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
                placeholder="Enter course code"
                className="w-full px-4 py-3 border border-gray-300 rounded-lg text-center text-2xl font-mono tracking-widest focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                maxLength={10}
              />
              {joinError && <p className="mt-2 text-sm text-red-500">{joinError}</p>}
            </div>
            <button
              onClick={handleJoinCourse}
              disabled={shareCode.length === 0 || joinMutation.isPending}
              className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {joinMutation.isPending ? 'Joining...' : 'Join Course'}
            </button>
          </div>
        </Modal>
      </div>
    </div>
  </div>
  );
}
