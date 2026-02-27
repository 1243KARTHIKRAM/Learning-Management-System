import { Routes, Route } from 'react-router-dom';
import Home from '../pages/Home';
import CourseList from '../pages/CourseList';
import CourseDetails from '../pages/CourseDetails';
import StudentList from '../pages/StudentList';
import StudentForm from '../pages/StudentForm';
import MyEnrollments from '../pages/MyEnrollments';
import Login from '../pages/Login';
import Signup from '../pages/Signup';
import PrivateRoute from '../components/PrivateRoute';

const AppRoutes = () => {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/signup" element={<Signup />} />
      <Route path="/dashboard" element={<PrivateRoute><Home /></PrivateRoute>} />
      <Route path="/" element={<PrivateRoute><Home /></PrivateRoute>} />
      <Route path="/courses" element={<PrivateRoute><CourseList /></PrivateRoute>} />
      <Route path="/courses/:id" element={<PrivateRoute><CourseDetails /></PrivateRoute>} />
      <Route path="/my-enrollments" element={<PrivateRoute><MyEnrollments /></PrivateRoute>} />
      <Route path="/students" element={<PrivateRoute><StudentList /></PrivateRoute>} />
      <Route path="/add-student" element={<PrivateRoute><StudentForm /></PrivateRoute>} />
    </Routes>
  );
};

export default AppRoutes;
