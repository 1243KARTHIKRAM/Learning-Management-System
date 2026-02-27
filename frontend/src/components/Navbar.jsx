import { Link, useLocation, useNavigate } from 'react-router-dom';

const Navbar = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const token = localStorage.getItem('token');
  const username = localStorage.getItem('username');

  const isActive = (path) => {
    return location.pathname === path;
  };

  const linkClass = (path) => {
    const baseClass = "px-3 py-2 rounded-md text-sm font-medium transition-colors";
    return isActive(path)
      ? `${baseClass} bg-blue-800 text-white`
      : `${baseClass} hover:bg-blue-700 text-white`;
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    navigate('/login');
  };

  return (
    <nav className="bg-blue-600 text-white shadow-lg">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <Link to="/" className="text-xl font-bold hover:text-blue-200">
            LMS Platform
          </Link>
          <div className="flex space-x-4">
            <Link to="/" className={linkClass('/')}>
              Home
            </Link>
            <Link to="/courses" className={linkClass('/courses')}>
              Courses
            </Link>
            <Link to="/students" className={linkClass('/students')}>
              Students
            </Link>
            <Link
              to="/my-enrollments"
              className={linkClass('/my-enrollments')}
            >
              My Enrollments
            </Link>
            <Link
              to="/add-student"
              className={linkClass('/add-student')}
            >
              Add Student
            </Link>
            {token ? (
              <>
                <span className="px-3 py-2 text-sm font-medium text-white">
                  {username}
                </span>
                <button
                  onClick={handleLogout}
                  className="px-3 py-2 rounded-md text-sm font-medium bg-red-600 hover:bg-red-700 text-white transition-colors"
                >
                  Logout
                </button>
              </>
            ) : (
              <Link
                to="/login"
                className="px-3 py-2 rounded-md text-sm font-medium bg-green-600 hover:bg-green-700 text-white transition-colors"
              >
                Login
              </Link>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
