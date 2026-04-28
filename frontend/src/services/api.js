import axios from 'axios';

const API_BASE_URL = 'http://localhost:8004/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Event API
export const eventApi = {
  getAll: () => api.get('/events'),
  getById: (id) => api.get(`/events/${id}`),
  create: (data) => api.post('/events', data),
  update: (id, data) => api.put(`/events/${id}`, data),
  delete: (id) => api.delete(`/events/${id}`),
  submit: (id) => api.post(`/events/${id}/submit`),
  approve: (id) => api.post(`/events/${id}/approve`),
  reject: (id) => api.post(`/events/${id}/reject`),
  cancel: (id, data) => api.post(`/events/${id}/cancel`, data),
  start: (id) => api.post(`/events/${id}/start`),
  complete: (id) => api.post(`/events/${id}/complete`),
  getEstimatedCost: (id) => api.get(`/events/${id}/estimated-cost`),
};

// Supplier API
export const supplierApi = {
  getAll: () => api.get('/suppliers'),
  getById: (id) => api.get(`/suppliers/${id}`),
  getByEventId: (eventId) => api.get(`/suppliers/event/${eventId}`),
  create: (data) => api.post('/suppliers', data),
  update: (id, data) => api.put(`/suppliers/${id}`, data),
  delete: (id) => api.delete(`/suppliers/${id}`),
  updateQuote: (id, newQuote) => api.put(`/suppliers/${id}/quote`, { newQuote }),
  updateRating: (id, rating) => api.put(`/suppliers/${id}/rating`, { rating }),
  updateStatus: (id, status) => api.put(`/suppliers/${id}/status`, { status }),
};

// Material API
export const materialApi = {
  getAll: () => api.get('/materials'),
  getById: (id) => api.get(`/materials/${id}`),
  getByEventId: (eventId) => api.get(`/materials/event/${eventId}`),
  create: (data) => api.post('/materials', data),
  update: (id, data) => api.put(`/materials/${id}`, data),
  delete: (id) => api.delete(`/materials/${id}`),
  updateStatus: (id, status) => api.put(`/materials/${id}/status`, { status }),
};

// Participant API
export const participantApi = {
  getAll: () => api.get('/participants'),
  getById: (id) => api.get(`/participants/${id}`),
  getByEventId: (eventId) => api.get(`/participants/event/${eventId}`),
  getStats: (eventId) => api.get(`/participants/event/${eventId}/stats`),
  register: (data) => api.post('/participants', data),
  checkIn: (id, checkInMethod) => api.post(`/participants/${id}/check-in`, { checkInMethod }),
  cancel: (id) => api.post(`/participants/${id}/cancel`),
  update: (id, data) => api.put(`/participants/${id}`, data),
  delete: (id) => api.delete(`/participants/${id}`),
};

// Service Order API
export const serviceOrderApi = {
  getAll: () => api.get('/service-orders'),
  getById: (id) => api.get(`/service-orders/${id}`),
  getByEventId: (eventId) => api.get(`/service-orders/event/${eventId}`),
  getBySupplierId: (supplierId) => api.get(`/service-orders/supplier/${supplierId}`),
  create: (eventId, supplierId) => api.post('/service-orders', { eventId, supplierId }),
  confirm: (id) => api.post(`/service-orders/${id}/confirm`),
  start: (id) => api.post(`/service-orders/${id}/start`),
  complete: (id) => api.post(`/service-orders/${id}/complete`),
  cancel: (id) => api.post(`/service-orders/${id}/cancel`),
};

// Expense Form API
export const expenseFormApi = {
  getAll: () => api.get('/expense-forms'),
  getById: (id) => api.get(`/expense-forms/${id}`),
  getByEventId: (eventId) => api.get(`/expense-forms/event/${eventId}`),
  getBySupplierId: (supplierId) => api.get(`/expense-forms/supplier/${supplierId}`),
  getOverBudget: () => api.get('/expense-forms/over-budget'),
  create: (data) => api.post('/expense-forms', data),
  submit: (id) => api.post(`/expense-forms/${id}/submit`),
  approve: (id) => api.post(`/expense-forms/${id}/approve`),
  reject: (id, reason) => api.post(`/expense-forms/${id}/reject`, { reason }),
  pay: (id) => api.post(`/expense-forms/${id}/pay`),
  update: (id, data) => api.put(`/expense-forms/${id}`, data),
};

// Report API
export const reportApi = {
  getDashboard: () => api.get('/reports/dashboard'),
  getEventBudget: () => api.get('/reports/events-budget'),
  getSupplierPerformance: () => api.get('/reports/suppliers-performance'),
  getExpense: () => api.get('/reports/expenses'),
  getAttendance: () => api.get('/reports/attendance'),
  getMaterial: () => api.get('/reports/materials'),
  getBudgetSummary: () => api.get('/reports/budget-summary'),
  getTaskResults: () => api.get('/reports/task-results'),
  getAlerts: () => api.get('/reports/alerts'),
  runTasks: () => api.post('/reports/run-tasks'),
};

export default api;
