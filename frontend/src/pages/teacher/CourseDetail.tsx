import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Tab } from '@headlessui/react';
import { ArrowLeftIcon, ClipboardDocumentIcon } from '@heroicons/react/24/outline';
import { courseApi } from '@/api/course.api';
import clsx from 'clsx';

import StudentsTab from './components/StudentsTab';
import HomeworkTab from './components/HomeworkTab';
import AttendanceTab from './components/AttendanceTab';
import MaterialsTab from './components/MaterialsTab';

const tabs = ['Students', 'Homework', 'Attendance', 'Materials'];

export default function CourseDetail() {
  const { courseId } = useParams<{ courseId: string }>();
  const [copied, setCopied] = useState(false);

  const { data: course, isLoading } = useQuery({
    queryKey: ['course', courseId],
    queryFn: () => courseApi.getCourseById(Number(courseId)),
    enabled: !!courseId,
  });

  const copyCode = () => {
    if (course?.code) {
      navigator.clipboard.writeText(course.code);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!course) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-xl font-semibold text-gray-900">Course not found</h2>
          <Link to="/teacher" className="text-blue-600 hover:text-blue-700 mt-2 inline-block">
            Back to courses
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-7xl mx-auto">
        {/* Back Button */}
        <Link
          to="/teacher"
          className="inline-flex items-center gap-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeftIcon className="w-4 h-4" />
          Back to courses
        </Link>

        {/* Course Header */}
        <div className="bg-white rounded-xl shadow-sm p-6 mb-6">
          <div className="flex justify-between items-start">
            <div className="flex-1">
              <h1 className="text-2xl font-bold text-gray-900">{course.name}</h1>
              <p className="text-gray-600 mt-2">{course.introduce || 'No description'}</p>
              <div className="flex items-center gap-4 mt-3 text-sm text-gray-500">
                <span>{course.semester} {course.term}</span>
              </div>
            </div>
            <div className="text-right ml-6">
              <p className="text-sm text-gray-500 mb-1">Share Code</p>
              <div className="flex items-center gap-2">
                <span className="text-2xl font-mono font-bold text-blue-600">{course.code}</span>
                <button
                  onClick={copyCode}
                  className="p-1.5 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded transition-colors"
                  title="Copy code"
                >
                  <ClipboardDocumentIcon className="w-5 h-5" />
                </button>
              </div>
              {copied && <p className="text-xs text-green-600 mt-1">Copied!</p>}
            </div>
          </div>
        </div>

        {/* Tabs */}
        <Tab.Group>
          <Tab.List className="flex space-x-1 bg-gray-100 p-1 rounded-lg mb-6">
            {tabs.map((tab) => (
              <Tab
                key={tab}
                className={({ selected }) =>
                  clsx(
                    'w-full py-2.5 text-sm font-medium rounded-md transition-colors',
                    selected
                      ? 'bg-white text-blue-600 shadow'
                      : 'text-gray-600 hover:text-gray-900 hover:bg-gray-50'
                  )
                }
              >
                {tab}
              </Tab>
            ))}
          </Tab.List>

          <Tab.Panels>
            <Tab.Panel>
              <StudentsTab courseId={Number(courseId)} />
            </Tab.Panel>
            <Tab.Panel>
              <HomeworkTab courseId={Number(courseId)} />
            </Tab.Panel>
            <Tab.Panel>
              <AttendanceTab courseId={Number(courseId)} />
            </Tab.Panel>
            <Tab.Panel>
              <MaterialsTab courseId={Number(courseId)} />
            </Tab.Panel>
          </Tab.Panels>
        </Tab.Group>
      </div>
    </div>
  );
}
