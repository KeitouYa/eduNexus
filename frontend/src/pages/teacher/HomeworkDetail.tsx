import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeftIcon, CheckIcon } from '@heroicons/react/24/outline';
import { homeworkApi } from '@/api/homework.api';
import { submitHomeworkApi } from '@/api/submitHomework.api';
import dayjs from 'dayjs';

export default function HomeworkDetail() {
  const { homeworkId } = useParams<{ homeworkId: string }>();
  const queryClient = useQueryClient();
  const [gradeInputs, setGradeInputs] = useState<Record<number, { grade: string; comments: string }>>({});

  const { data: homework, isLoading: homeworkLoading } = useQuery({
    queryKey: ['homework', homeworkId],
    queryFn: () => homeworkApi.getHomeworkById(Number(homeworkId)),
    enabled: !!homeworkId,
  });

  const { data: submissions, isLoading: submissionsLoading } = useQuery({
    queryKey: ['submissions', homeworkId],
    queryFn: () => submitHomeworkApi.getSubmitsByHomeworkId(Number(homeworkId)),
    enabled: !!homeworkId,
  });

  const gradeMutation = useMutation({
    mutationFn: submitHomeworkApi.gradeHomework,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['submissions', homeworkId] });
    },
  });

  const handleGrade = (submitId: number) => {
    const input = gradeInputs[submitId];
    if (input?.grade) {
      gradeMutation.mutate({
        submitHomeworkId: submitId,
        grade: input.grade,
        comments: input.comments || '',
      });
    }
  };

  const isLoading = homeworkLoading || submissionsLoading;

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!homework) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-xl font-semibold text-gray-900">Homework not found</h2>
          <Link to="/teacher" className="text-blue-600 hover:text-blue-700 mt-2 inline-block">
            Back to courses
          </Link>
        </div>
      </div>
    );
  }

  const isOverdue = dayjs(homework.deadline).isBefore(dayjs());

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Back Button */}
        <Link
          to={`/teacher/course/${homework.courseId}`}
          className="inline-flex items-center gap-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeftIcon className="w-4 h-4" />
          Back to course
        </Link>

        {/* Homework Info */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
          <div className="flex justify-between items-start">
            <div>
              <h1 className="text-2xl font-bold text-gray-900">{homework.title}</h1>
              <p className="text-gray-600 mt-2 whitespace-pre-wrap">{homework.content}</p>
            </div>
            <span
              className={`px-3 py-1 text-sm font-medium rounded-full ${
                isOverdue ? 'bg-gray-100 text-gray-600' : 'bg-green-100 text-green-600'
              }`}
            >
              {isOverdue ? 'Closed' : 'Active'}
            </span>
          </div>
          <div className="mt-4 pt-4 border-t border-gray-100 flex items-center gap-6 text-sm text-gray-500">
            <span>Deadline: {dayjs(homework.deadline).format('YYYY-MM-DD HH:mm')}</span>
            <span>Submissions: {submissions?.length || 0}</span>
          </div>
        </div>

        {/* Submissions Table */}
        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-gray-200">
            <h2 className="text-lg font-semibold text-gray-900">Student Submissions</h2>
          </div>

          {!submissions || submissions.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              No submissions yet.
            </div>
          ) : (
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Student
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Submit Time
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Content
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Grade
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Action
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {submissions.map((sub) => (
                  <tr key={sub.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">{sub.username}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {dayjs(sub.submitTime).format('MM-DD HH:mm')}
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-sm text-gray-900 max-w-xs">
                        <p className="truncate">{sub.note || '-'}</p>
                        {sub.submitPath && (
                          <a
                            href={sub.submitPath}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-blue-600 hover:text-blue-800 text-xs"
                          >
                            View attachment
                          </a>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {sub.grade ? (
                        <div>
                          <span className="text-lg font-semibold text-blue-600">{sub.grade}</span>
                          {sub.comments && (
                            <p className="text-xs text-gray-500 mt-1">{sub.comments}</p>
                          )}
                        </div>
                      ) : (
                        <span className="text-gray-400">Not graded</span>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      {!sub.grade ? (
                        <div className="flex items-center gap-2">
                          <input
                            type="text"
                            placeholder="Grade"
                            className="w-16 px-2 py-1 text-sm border border-gray-300 rounded focus:outline-none focus:ring-1 focus:ring-blue-500"
                            value={gradeInputs[sub.id]?.grade || ''}
                            onChange={(e) =>
                              setGradeInputs((prev) => ({
                                ...prev,
                                [sub.id]: { ...prev[sub.id], grade: e.target.value },
                              }))
                            }
                          />
                          <input
                            type="text"
                            placeholder="Comments"
                            className="w-32 px-2 py-1 text-sm border border-gray-300 rounded focus:outline-none focus:ring-1 focus:ring-blue-500"
                            value={gradeInputs[sub.id]?.comments || ''}
                            onChange={(e) =>
                              setGradeInputs((prev) => ({
                                ...prev,
                                [sub.id]: { ...prev[sub.id], comments: e.target.value },
                              }))
                            }
                          />
                          <button
                            onClick={() => handleGrade(sub.id)}
                            disabled={!gradeInputs[sub.id]?.grade || gradeMutation.isPending}
                            className="p-1 text-green-600 hover:text-green-800 hover:bg-green-50 rounded disabled:opacity-50 disabled:cursor-not-allowed"
                            title="Submit grade"
                          >
                            <CheckIcon className="w-5 h-5" />
                          </button>
                        </div>
                      ) : (
                        <span className="text-xs text-gray-400">Graded</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}
