import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import courseService from '../services/courseService';
import enrollmentService from '../services/enrollmentService';
import Spinner from '../components/Spinner';
import Alert from '../components/Alert';

const CourseDetails = () => {
  const { id } = useParams();
  const [course, setCourse] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [enrolling, setEnrolling] = useState(false);
  const [enrollmentError, setEnrollmentError] = useState(null);
  const [enrollmentSuccess, setEnrollmentSuccess] = useState(false);

  // Default student ID (in a real app, this would come from auth context)
  const DEFAULT_STUDENT_ID = 1;

  useEffect(() => {
    loadCourse();
  }, [id]);

  const loadCourse = async () => {
    try {
      setLoading(true);
      const data = await courseService.getCourseById(id);
      setCourse(data);
      setError(null);
    } catch (err) {
      setError('Failed to load course details. Please try again later.');
      console.error('Error loading course:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleEnroll = async () => {
    try {
      setEnrolling(true);
      setEnrollmentError(null);
      await enrollmentService.enrollStudent(DEFAULT_STUDENT_ID, parseInt(id));
      setEnrollmentSuccess(true);
      // Reload course to show updated enrollments
      await loadCourse();
    } catch (err) {
      setEnrollmentError('Failed to enroll. You may already be enrolled.');
      console.error('Error enrolling:', err);
    } finally {
      setEnrolling(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spinner size="lg" text="Loading course details..." />
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mx-auto px-4 py-8">
        <Alert type="error" message={error} />
        <Link to="/courses" className="text-blue-600 hover:underline">
          Back to Courses
        </Link>
      </div>
    );
  }

  if (!course) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center text-gray-600">Course not found.</div>
        <Link to="/courses" className="text-blue-600 hover:underline block mt-4">
          Back to Courses
        </Link>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <Link to="/courses" className="text-blue-600 hover:underline mb-4 inline-block">
        &larr; Back to Courses
      </Link>
      
      <div className="bg-white rounded-lg shadow-lg overflow-hidden">
        <div className="p-8">
          <div className="flex justify-between items-start mb-4">
            <h1 className="text-3xl font-bold text-gray-800">
              {course.title}
            </h1>
            <button
              onClick={handleEnroll}
              disabled={enrolling || enrollmentSuccess}
              className={`px-6 py-2 rounded-md font-medium transition-colors ${
                enrollmentSuccess
                  ? 'bg-green-500 text-white cursor-default'
                  : 'bg-blue-600 hover:bg-blue-700 text-white'
              } disabled:opacity-50 disabled:cursor-not-allowed`}
            >
              {enrolling ? 'Enrolling...' : enrollmentSuccess ? 'Enrolled!' : 'Enroll'}
            </button>
          </div>
          
          {enrollmentError && (
            <Alert type="error" message={enrollmentError} />
          )}

          <div className="flex flex-wrap gap-4 mb-6 text-sm text-gray-600">
            <span className="flex items-center">
              <svg className="w-5 h-5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              {course.durationHours} hours
            </span>
            <span className="flex items-center">
              <svg className="w-5 h-5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
              {course.instructor || 'TBA'}
            </span>
          </div>

          <div className="mb-6">
            <h2 className="text-xl font-semibold text-gray-800 mb-2">Description</h2>
            <p className="text-gray-600 whitespace-pre-wrap">
              {course.description || 'No description available'}
            </p>
          </div>

          {course.lessons && course.lessons.length > 0 && (
            <div className="mb-6">
              <h2 className="text-xl font-semibold text-gray-800 mb-2">Lessons</h2>
              <ul className="space-y-2">
                {course.lessons.map((lesson) => (
                  <li key={lesson.id} className="flex items-center p-3 bg-gray-50 rounded-md">
                    <span className="font-medium text-gray-700">{lesson.order}.</span>
                    <span className="ml-2 text-gray-600">{lesson.title}</span>
                    {lesson.durationMinutes && (
                      <span className="ml-auto text-sm text-gray-500">
                        {lesson.durationMinutes} min
                      </span>
                    )}
                  </li>
                ))}
              </ul>
            </div>
          )}

          {course.enrollments && course.enrollments.length > 0 && (
            <div>
              <h2 className="text-xl font-semibold text-gray-800 mb-2">
                Enrollments ({course.enrollments.length})
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                {course.enrollments.map((enrollment) => (
                  <div key={enrollment.id} className="p-3 bg-gray-50 rounded-md">
                    <p className="font-medium">
                      {enrollment.student?.name || 'Unknown Student'}
                    </p>
                    <p className="text-sm text-gray-500">
                      Status: {enrollment.status}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default CourseDetails;
