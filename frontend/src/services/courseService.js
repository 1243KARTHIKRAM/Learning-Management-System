import axios from 'axios';

const API_URL = 'http://localhost:8080/courses';

const courseService = {
  getAllCourses: async () => {
    const response = await axios.get(API_URL);
    return response.data;
  },

  getCourseById: async (id) => {
    const response = await axios.get(`${API_URL}/${id}`);
    return response.data;
  },

  getCoursesByInstructor: async (instructor) => {
    const response = await axios.get(`${API_URL}/instructor/${instructor}`);
    return response.data;
  },

  searchCourses: async (title) => {
    const response = await axios.get(`${API_URL}/search?title=${title}`);
    return response.data;
  },

  createCourse: async (course) => {
    const response = await axios.post(API_URL, course);
    return response.data;
  },

  updateCourse: async (id, course) => {
    const response = await axios.put(`${API_URL}/${id}`, course);
    return response.data;
  },

  deleteCourse: async (id) => {
    await axios.delete(`${API_URL}/${id}`);
  },
};

export default courseService;
