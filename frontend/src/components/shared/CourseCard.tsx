import { Link } from 'react-router-dom';
import type { ReactNode } from 'react';
import type { Course } from '@/api/course.api';

interface CourseCardProps {
  course: Course;
  linkTo: string;
  actions?: ReactNode;
}

export default function CourseCard({ course, linkTo, actions }: CourseCardProps) {
  return (
    <Link
      to={linkTo}
      className="block bg-white rounded-xl shadow-sm hover:shadow-md transition-shadow overflow-hidden border border-gray-100"
    >
      <div className="h-32 bg-gradient-to-br from-blue-500 to-blue-600 relative">
        <div className="absolute inset-0 flex items-center justify-center">
          <span className="text-white/20 text-6xl font-bold">
            {course.name.charAt(0).toUpperCase()}
          </span>
        </div>
        {actions && (
          <div className="absolute top-2 right-2" onClick={(e) => e.stopPropagation()}>
            {actions}
          </div>
        )}
      </div>
      <div className="p-4">
        <h3 className="font-semibold text-gray-900 truncate">{course.name}</h3>
        <p className="text-sm text-gray-500 mt-1 line-clamp-2">
          {course.introduce || 'No description'}
        </p>
        <div className="flex items-center justify-between mt-3 text-xs text-gray-400">
          <span>
            {course.semester} {course.term}
          </span>
          <span className="font-mono bg-gray-100 px-2 py-0.5 rounded">{course.code}</span>
        </div>
      </div>
    </Link>
  );
}
