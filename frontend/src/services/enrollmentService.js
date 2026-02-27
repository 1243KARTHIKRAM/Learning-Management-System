import axios from 'axios';

const API_URL = 'http://localhost:8080/enroll';

const enrollmentService = {
  enrollStudent: async (studentId, courseId) => {
    const response = await axios.post(API_URL, { studentId, courseId });
    return response.data;
  },

  getAllEnrollments: async () => {
    const response = await axios.get(API_URL);
    return response.data;
  },

  getEnrollmentById: async (id) => {
    const response = await axios.get(`${API_URL}/${id}`);
    return response.data;
  },

  getEnrollmentsByStudent: async (studentId) => {
    const response = await axios.get(`${API_URL}/student/${studentId}`);
    return response.data;
  },

  getEnrollmentsByCourse: async (courseId) => {
    const response = await axios.get(`${API_URL}/course/${courseId}`);
    return response.data;
  },

  updateEnrollmentStatus: async (id, status) => {
    const response = await axios.patch(`${API_URL}/${id}/status`, { status });
    return response.data;
  },

  deleteEnrollment: async (id) => {
    await axios.delete(`${API_URL}/${id}`);
  },
};

export default enrollmentService;
