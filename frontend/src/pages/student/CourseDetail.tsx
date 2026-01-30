import { useState } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { ArrowLeftIcon, DocumentTextIcon, ClockIcon, FolderIcon } from '@heroicons/react/24/outline';
import { courseApi } from '@/api/course.api';
import { homeworkApi } from '@/api/homework.api';
import { attendanceApi, type AttendanceSituation } from '@/api/attendance.api';
import { userSignApi } from '@/api/userSign.api';
import { materialApi } from '@/api/material.api';
import { useAuthStore } from '@/store/authStore';
import Modal from '@/components/ui/Modal';
import dayjs from 'dayjs';

function classNames(...classes: string[]) {
  return classes.filter(Boolean).join(' ');
}

export default function CourseDetail() {
  const { courseId } = useParams<{ courseId: string }>();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const [signCode, setSignCode] = useState('');
  const [signModalOpen, setSignModalOpen] = useState(false);
  const [activeAttendanceId, setActiveAttendanceId] = useState<number | null>(null);
  const [signError, setSignError] = useState('');

  // Fetch course details
  const { data: course, isLoading: courseLoading } = useQuery({
    queryKey: ['course', courseId],
    queryFn: () => courseApi.getCourseById(Number(courseId)),
    enabled: !!courseId,
  });

  // Fetch homework list
  const { data: homeworks, isLoading: homeworksLoading } = useQuery({
    queryKey: ['student-homeworks', courseId, user?.id],
    queryFn: () => homeworkApi.getHomeworksByCourseId(user!.id, Number(courseId)),
    enabled: !!courseId && !!user?.id,
  });

  // Fetch attendance situation for student
  const { data: attendances, isLoading: attendancesLoading } = useQuery({
    queryKey: ['student-attendances', courseId, user?.id],
    queryFn: () => attendanceApi.getStudentSignSituation(user!.id, Number(courseId), user!.id),
    enabled: !!courseId && !!user?.id,
  });

  // Fetch materials
  const { data: materials, isLoading: materialsLoading } = useQuery({
    queryKey: ['materials', courseId],
    queryFn: () => materialApi.getMaterialsByCourseId(Number(courseId)),
    enabled: !!courseId,
  });

  // Sign mutation
  const signMutation = useMutation({
    mutationFn: () =>
      userSignApi.sign({
        attendanceId: activeAttendanceId!,
        userId: user!.id,
        code: signCode,
      }),
    onSuccess: (result) => {
      if (result.status === 0) {
        queryClient.invalidateQueries({ queryKey: ['student-attendances'] });
        setSignModalOpen(false);
        setSignCode('');
        setSignError('');
      } else {
        setSignError(result.msg || 'Sign in failed');
      }
    },
    onError: () => {
      setSignError('Sign in failed. Please try again.');
    },
  });

  const openSignModal = (attendanceId: number) => {
    setActiveAttendanceId(attendanceId);
    setSignModalOpen(true);
    setSignError('');
    setSignCode('');
  };

  const handleSign = () => {
    if (!signCode) {
      setSignError('Please enter sign code');
      return;
    }
    signMutation.mutate();
  };

  // Check if attendance is active (not ended)
  const isAttendanceActive = (att: AttendanceSituation) => {
    return !att.endTime || dayjs().isBefore(dayjs(att.endTime));
  };

  if (courseLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-5xl mx-auto">
        {/* Back Button */}
        <button
          onClick={() => navigate('/student')}
          className="flex items-center gap-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeftIcon className="w-5 h-5" />
          Back to Courses
        </button>

        {/* Course Header */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
          <h1 className="text-2xl font-bold text-gray-900">{course?.name}</h1>
          <p className="text-gray-600 mt-2">{course?.introduce}</p>
          <div className="flex gap-4 mt-4 text-sm text-gray-500">
            <span>Semester: {course?.semester}</span>
            <span>Term: {course?.term}</span>
          </div>
          <div className="mt-2">
            <span className="inline-flex items-center px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-sm">
              Course Code: {course?.code}
            </span>
          </div>
        </div>

        {/* Tabs */}
        <Tab.Group>
          <Tab.List className="flex space-x-1 bg-white rounded-xl p-1 shadow-sm mb-6">
            {[
              { name: 'Homework', icon: DocumentTextIcon },
              { name: 'Attendance', icon: ClockIcon },
              { name: 'Materials', icon: FolderIcon },
            ].map((tab) => (
              <Tab
                key={tab.name}
                className={({ selected }) =>
                  classNames(
                    'w-full py-3 text-sm font-medium rounded-lg transition-colors flex items-center justify-center gap-2',
                    selected
                      ? 'bg-blue-600 text-white shadow'
                      : 'text-gray-600 hover:text-gray-900 hover:bg-gray-100'
                  )
                }
              >
                <tab.icon className="w-5 h-5" />
                {tab.name}
              </Tab>
            ))}
          </Tab.List>

          <Tab.Panels>
            {/* Homework Tab */}
            <Tab.Panel>
              {homeworksLoading ? (
                <div className="text-center py-8">Loading...</div>
              ) : homeworks?.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-xl shadow-sm">
                  <DocumentTextIcon className="w-12 h-12 mx-auto text-gray-400" />
                  <p className="mt-2 text-gray-500">No homework assigned yet</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {homeworks?.map((hw) => {
                    const isOverdue = dayjs().isAfter(dayjs(hw.deadline));
                    return (
                      <div
                        key={hw.id}
                        className="bg-white rounded-lg shadow-sm p-4 flex justify-between items-center"
                      >
                        <div className="flex-1">
                          <h3 className="font-medium text-gray-900">{hw.title}</h3>
                          <p className="text-sm text-gray-500 mt-1 line-clamp-1">{hw.content}</p>
                          <div className="flex items-center gap-4 mt-2">
                            <span
                              className={classNames(
                                'text-sm',
                                isOverdue ? 'text-red-500' : 'text-gray-500'
                              )}
                            >
                              Deadline: {dayjs(hw.deadline).format('YYYY-MM-DD HH:mm')}
                            </span>
                            {isOverdue && (
                              <span className="text-xs px-2 py-0.5 bg-red-100 text-red-600 rounded">
                                Overdue
                              </span>
                            )}
                          </div>
                        </div>
                        <Link
                          to={`/student/course/${courseId}/homework/${hw.id}/submit`}
                          className="ml-4 px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700 transition-colors"
                        >
                          View / Submit
                        </Link>
                      </div>
                    );
                  })}
                </div>
              )}
            </Tab.Panel>

            {/* Attendance Tab */}
            <Tab.Panel>
              {attendancesLoading ? (
                <div className="text-center py-8">Loading...</div>
              ) : attendances?.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-xl shadow-sm">
                  <ClockIcon className="w-12 h-12 mx-auto text-gray-400" />
                  <p className="mt-2 text-gray-500">No attendance records yet</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {attendances?.map((att) => {
                    const isActive = isAttendanceActive(att);
                    return (
                      <div
                        key={att.id}
                        className="bg-white rounded-lg shadow-sm p-4 flex justify-between items-center"
                      >
                        <div>
                          <p className="text-sm text-gray-900">
                            {dayjs(att.startTime).format('YYYY-MM-DD HH:mm')}
                          </p>
                          {att.endTime && (
                            <p className="text-xs text-gray-500">
                              Ended: {dayjs(att.endTime).format('HH:mm')}
                            </p>
                          )}
                          <div className="mt-2">
                            <span
                              className={classNames(
                                'text-xs px-2 py-1 rounded-full',
                                att.signed
                                  ? 'bg-green-100 text-green-700'
                                  : 'bg-gray-100 text-gray-600'
                              )}
                            >
                              {att.signed ? 'Signed' : 'Not Signed'}
                            </span>
                            {att.signed && att.signTime && (
                              <span className="ml-2 text-xs text-gray-500">
                                at {dayjs(att.signTime).format('HH:mm')}
                              </span>
                            )}
                          </div>
                        </div>
                        {isActive && !att.signed && (
                          <button
                            onClick={() => openSignModal(att.id)}
                            className="px-4 py-2 bg-green-600 text-white text-sm rounded-lg hover:bg-green-700 transition-colors"
                          >
                            Sign In
                          </button>
                        )}
                      </div>
                    );
                  })}
                </div>
              )}
            </Tab.Panel>

            {/* Materials Tab */}
            <Tab.Panel>
              {materialsLoading ? (
                <div className="text-center py-8">Loading...</div>
              ) : materials?.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-xl shadow-sm">
                  <FolderIcon className="w-12 h-12 mx-auto text-gray-400" />
                  <p className="mt-2 text-gray-500">No materials uploaded yet</p>
                </div>
              ) : (
                <div className="space-y-2">
                  {materials?.map((mat) => (
                    <a
                      key={mat.id}
                      href={mat.path}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="block bg-white rounded-lg shadow-sm p-4 hover:bg-gray-50 transition-colors"
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-3">
                          <FolderIcon className="w-5 h-5 text-blue-500" />
                          <span className="text-blue-600 hover:underline">{mat.name}</span>
                        </div>
                        <span className="text-sm text-gray-500">
                          {dayjs(mat.uploadTime).format('YYYY-MM-DD')}
                        </span>
                      </div>
                    </a>
                  ))}
                </div>
              )}
            </Tab.Panel>
          </Tab.Panels>
        </Tab.Group>

        {/* Sign In Modal */}
        <Modal isOpen={signModalOpen} onClose={() => setSignModalOpen(false)} title="Sign In">
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Sign Code
              </label>
              <input
                type="text"
                value={signCode}
                onChange={(e) => setSignCode(e.target.value.toUpperCase())}
                placeholder="Enter sign code"
                className="w-full px-4 py-3 border border-gray-300 rounded-lg text-center text-2xl font-mono tracking-widest focus:outline-none focus:ring-2 focus:ring-green-500 focus:border-transparent"
                maxLength={10}
              />
              {signError && <p className="mt-2 text-sm text-red-500">{signError}</p>}
            </div>
            <button
              onClick={handleSign}
              disabled={!signCode || signMutation.isPending}
              className="w-full px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {signMutation.isPending ? 'Signing...' : 'Confirm Sign In'}
            </button>
          </div>
        </Modal>
      </div>
    </div>
  );
}
