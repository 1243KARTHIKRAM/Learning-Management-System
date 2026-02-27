import { Link } from 'react-router-dom';

const Home = () => {
  return (
    <div className="min-h-screen bg-gray-50">
      <div className="container mx-auto px-4 py-16">
        <div className="text-center">
          <h1 className="text-5xl font-bold text-gray-900 mb-6">
            Welcome to LMS Platform
          </h1>
          <p className="text-xl text-gray-600 mb-12">
            Manage your courses and students with ease
          </p>
          
          <div className="grid md:grid-cols-3 gap-8 max-w-5xl mx-auto">
            <Link
              to="/courses"
              className="bg-white p-6 rounded-lg shadow-md hover:shadow-lg transition-shadow border border-gray-200"
            >
              <div className="text-4xl mb-4">📚</div>
              <h2 className="text-2xl font-semibold mb-2">Courses</h2>
              <p className="text-gray-600">
                Browse and manage all available courses
              </p>
            </Link>
            
            <Link
              to="/students"
              className="bg-white p-6 rounded-lg shadow-md hover:shadow-lg transition-shadow border border-gray-200"
            >
              <div className="text-4xl mb-4">👥</div>
              <h2 class2xl font-semName="text-ibold mb-2">Students</h2>
              <p className="text-gray-600">
                View and manage student information
              </p>
            </Link>
            
            <Link
              to="/add-student"
              className="bg-white p-6 rounded-lg shadow-md hover:shadow-lg transition-shadow border border-gray-200"
            >
              <div className="text-4xl mb-4">➕</div>
              <h2 className="text-2xl font-semibold mb-2">Add Student</h2>
              <p className="text-gray-600">
                Register a new student in the system
              </p>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Home;
