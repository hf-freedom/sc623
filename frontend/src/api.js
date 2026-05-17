import axios from 'axios'

const API_BASE = 'http://localhost:8004/api'

export const api = {
  getCourses: () => axios.get(`${API_BASE}/courses`),
  createCourse: (data) => axios.post(`${API_BASE}/courses`, data),
  deleteCourse: (id) => axios.delete(`${API_BASE}/courses/${id}`),

  getMembers: () => axios.get(`${API_BASE}/members`),

  getCoaches: () => axios.get(`${API_BASE}/coaches`),
  coachLeave: (id, leaveDate) => axios.post(`${API_BASE}/coaches/${id}/leave`, { leaveDate }),
  rateCoach: (id, rating) => axios.post(`${API_BASE}/coaches/${id}/rate`, { rating }),

  getBookings: () => axios.get(`${API_BASE}/bookings`),
  bookCourse: (courseId, memberId) => axios.post(`${API_BASE}/bookings`, { courseId, memberId }),
  cancelBooking: (id) => axios.post(`${API_BASE}/bookings/${id}/cancel`),
  checkIn: (courseId, memberId) => axios.post(`${API_BASE}/bookings/checkin`, { courseId, memberId }),

  getWaitlist: (courseId) => axios.get(`${API_BASE}/bookings/waitlist/${courseId}`),
  getAllWaitlist: () => axios.get(`${API_BASE}/bookings/waitlist`),

  getStatistics: () => axios.get(`${API_BASE}/statistics`),
  getCheckIns: () => axios.get(`${API_BASE}/statistics/checkins`)
}
