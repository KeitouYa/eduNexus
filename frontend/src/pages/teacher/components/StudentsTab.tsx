import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { UserMinusIcon } from '@heroicons/react/24/outline';
import { userCourseApi } from '@/api/userCourse.api';

interface StudentsTabProps {
  courseId: number;
}

export default function StudentsTab({ courseId }: StudentsTabProps) {
  const queryClient = useQueryClient();

  const { data: students, isLoading } = useQuery({
    queryKey: ['course-students', courseId],
    queryFn: () => userCourseApi.getUsersByCourseId(courseId),
  });

  const removeMutation = useMutation({
    mutationFn: (userId: number) => userCourseApi.quitCourse(userId, courseId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['course-students', courseId] });
    },
  });

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!students || students.length === 0) {
    return (
      <div className="bg-white rounded-xl shadow-sm p-8 text-center">
        <p className="text-gray-500">No students enrolled in this course yet.</p>
        <p className="text-sm text-gray-400 mt-1">Share the course code with students to let them join.</p>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl shadow-sm overflow-hidden">
      <div className="px-6 py-4 border-b border-gray-200">
        <h3 className="text-lg font-semibold text-gray-900">
          Enrolled Students ({students.length})
        </h3>
      </div>
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Name
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Student ID
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              College
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Faculty
            </th>
            <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
              Action
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {students.map((student) => (
            <tr key={student.userId} className="hover:bg-gray-50">
              <td className="px-6 py-4 whitespace-nowrap">
                <div>
                  <div className="text-sm font-medium text-gray-900">
                    {student.realName || student.username}
                  </div>
                  {student.realName && (
                    <div className="text-sm text-gray-500">@{student.username}</div>
                  )}
                </div>
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {student.userNumber || '-'}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {student.college || '-'}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {student.faculty || '-'}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-right">
                <button
                  onClick={() => removeMutation.mutate(student.userId)}
                  disabled={removeMutation.isPending}
                  className="text-red-600 hover:text-red-800 p-1 rounded hover:bg-red-50 transition-colors disabled:opacity-50"
                  title="Remove student"
                >
                  <UserMinusIcon className="w-5 h-5" />
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
