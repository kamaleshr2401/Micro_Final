import api from './axios';
 
// PUBLIC

export const getPublicWardsApi        = ()       => api.get('/api/public/wards');
 
// AUTH

export const loginApi                 = (d)      => api.post('/api/auth/login', d);

export const registerApi              = (d)      => api.post('/api/auth/register', d);

export const changePasswordApi        = (d)      => api.post('/api/auth/change-password', d);

export const testMailApi              = ()       => api.get('/api/auth/test-mail');
 
// ADMIN — WARDS

export const getWardsApi              = ()       => api.get('/api/admin/wards');

export const createWardApi            = (d)      => api.post('/api/admin/wards', d);

export const deleteWardApi            = (id)     => api.delete(`/api/admin/wards/${id}`);
 
// ADMIN — CATEGORIES

export const getCategoriesApi         = ()       => api.get('/api/admin/categories');

export const createCategoryApi        = (d)      => api.post('/api/admin/categories', d);

export const deleteCategoryApi        = (id)     => api.delete(`/api/admin/categories/${id}`);
 
// ADMIN — USERS

export const getAllUsersApi            = ()       => api.get('/api/admin/users');

export const createMuniApi            = (d)      => api.post('/api/admin/users/municipality', d);

export const createEngApi             = (d)      => api.post('/api/admin/users/engineer', d);

export const deactivateUserApi        = (id)     => api.patch(`/api/admin/users/${id}/deactivate`);
 
// CITIZEN — ISSUES

export const reportIssueApi           = (d)      => api.post('/api/issues', d);

export const getMyIssuesApi           = ()       => api.get('/api/issues/my');

export const getIssueByIdApi          = (id)     => api.get(`/api/issues/${id}`);

export const getIssueHistoryApi       = (id)     => api.get(`/api/issues/${id}/history`);

export const uploadPhotoApi           = (id, fd) =>

  api.post(`/api/issues/${id}/photos`, fd, { headers: { 'Content-Type': 'multipart/form-data' }});
 
// MUNICIPALITY

export const getMuniIssuesApi         = ()       => api.get('/api/municipality/issues');

export const getMuniEngineersApi      = ()       => api.get('/api/municipality/engineers');

export const assignIssueApi           = (id, d)  => api.patch(`/api/municipality/issues/${id}/assign`, d);

export const sendBackIssueApi         = (id, d)  => api.patch(`/api/municipality/issues/${id}/sendback`, d);

export const rejectIssueApi           = (id, d)  => api.patch(`/api/municipality/issues/${id}/reject`, d);

// ❌ muniEscalateIssueApi REMOVED
 
// ENGINEER

export const getEngineerIssuesApi     = ()       => api.get('/api/issues/assigned');

export const getAssignedIssuesApi     = ()       => api.get('/api/issues/assigned');

export const startWorkApi             = (id, d)  => api.patch(`/api/issues/${id}/start`, d);

export const resolveIssueApi          = (id, d)  => api.patch(`/api/issues/${id}/resolve`, d);

export const uploadResolutionPhotoApi = (id, fd) =>

  api.post(`/api/issues/${id}/resolution-photos`, fd, {

    headers: { 'Content-Type': 'multipart/form-data' }

  });

// ❌ escalateIssueApi REMOVED
 
// NOTIFICATIONS

export const getNotificationsApi      = ()   => api.get('/api/notifications');

export const getUnreadCountApi        = ()   => api.get('/api/notifications/unread-count');

export const markReadApi              = (id) => api.put(`/api/notifications/${id}/read`);

export const markAllReadApi           = ()   => api.put('/api/notifications/read-all');
 
// DASHBOARD

export const getDashboardStatsApi     = ()   => api.get('/api/dashboard/stats');

export const getWardSummaryApi        = ()   => api.get('/api/dashboard/ward-summary');
 