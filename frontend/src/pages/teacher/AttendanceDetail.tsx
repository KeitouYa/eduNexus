import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeftIcon, StopIcon } from '@heroicons/react/24/outline';
import { attendanceApi } from '@/api/attendance.api';
import { userSignApi } from '@/api/userSign.api';
import dayjs from 'dayjs';

export default function AttendanceDetail() {
  const { attendanceId } = useParams<{ attendanceId: string }>();
  const queryClient = useQueryClient();

  const { data: attendance, isLoading: attendanceLoading } = useQuery({
    queryKey: ['attendance', attendanceId],
    queryFn: () => attendanceApi.getAttendanceById(Number(attendanceId)),
    enabled: !!attendanceId,
  });

  const { data: signs, isLoading: signsLoading } = useQuery({
    queryKey: ['signs', attendanceId],
    queryFn: () => userSignApi.getSignsByAttendanceId(Number(attendanceId)),
    enabled: !!attendanceId,
  });

  const endMutation = useMutation({
    mutationFn: () => attendanceApi.endAttendance(Number(attendanceId)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['attendance', attendanceId] });
    },
  });

  const isLoading = attendanceLoading || signsLoading;

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!attendance) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-xl font-semibold text-gray-900">Attendance not found</h2>
          <Link to="/teacher" className="text-blue-600 hover:text-blue-700 mt-2 inline-block">
            Back to courses
          </Link>
        </div>
      </div>
    );
  }

  const isActive = !attendance.endTime;

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-4xl mx-auto">
        {/* Back Button */}
        <Link
          to={`/teacher/course/${attendance.courseId}`}
          className="inline-flex items-center gap-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeftIcon className="w-4 h-4" />
          Back to course
        </Link>

        {/* Attendance Info */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
          <div className="flex justify-between items-start">
            <div>
              <h1 className="text-2xl font-bold text-gray-900">Attendance Details</h1>
              <div className="mt-4 space-y-2 text-sm text-gray-600">
                <p>
                  <span className="text-gray-500">Started:</span>{' '}
                  {dayjs(attendance.startTime).format('YYYY-MM-DD HH:mm:ss')}
                </p>
                {attendance.endTime && (
                  <p>
                    <span className="text-gray-500">Ended:</span>{' '}
                    {dayjs(attendance.endTime).format('YYYY-MM-DD HH:mm:ss')}
                  </p>
                )}
              </div>
            </div>

            <div className="text-right">
              {isActive ? (
                <div className="space-y-3">
                  <div>
                    <p className="text-sm text-gray-500 mb-1">Sign-in Code</p>
                    <p className="text-4xl font-mono font-bold text-blue-600">{attendance.code}</p>
                  </div>
                  <button
                    onClick={() => endMutation.mutate()}
                    disabled={endMutation.isPending}
                    className="inline-flex items-center gap-2 px-4 py-2 bg-orange-600 text-white text-sm font-medium rounded-lg hover:bg-orange-700 transition-colors disabled:opacity-50"
                  >
                    <StopIcon className="w-4 h-4" />
                    {endMutation.isPending ? 'Ending...' : 'End Attendance'}
                  </button>
                </div>
              ) : (
                <span className="px-4 py-2 bg-gray-100 text-gray-600 rounded-full text-sm font-medium">
                  Ended
                </span>
              )}
            </div>
          </div>
        </div>

        {/* Sign-in Records */}
        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-gray-200 flex justify-between items-center">
            <h2 className="text-lg font-semibold text-gray-900">Sign-in Records</h2>
            <span className="text-sm text-gray-500">{signs?.length || 0} students signed in</span>
          </div>

          {!signs || signs.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              No students have signed in yet.
            </div>
          ) : (
            <div className="divide-y divide-gray-200">
              {signs.map((sign, index) => (
                <div
                  key={sign.id}
                  className="px-6 py-4 flex items-center justify-between hover:bg-gray-50"
                >
                  <div className="flex items-center gap-4">
                    <span className="w-8 h-8 flex items-center justify-center bg-blue-100 text-blue-600 rounded-full text-sm font-medium">
                      {index + 1}
                    </span>
                    <div>
                      <p className="font-medium text-gray-900">
                        {sign.realName || sign.username}
                      </p>
                      {sign.realName && (
                        <p className="text-sm text-gray-500">@{sign.username}</p>
                      )}
                    </div>
                  </div>
                  <div className="text-right">
                    <p className="text-sm text-gray-900">
                      {dayjs(sign.signTime).format('HH:mm:ss')}
                    </p>
                    <p className="text-xs text-gray-500">
                      {dayjs(sign.signTime).format('YYYY-MM-DD')}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
