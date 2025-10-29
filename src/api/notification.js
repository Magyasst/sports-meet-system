import request from './request'

export const notificationApi = {
  getNotifications: () => request.get('/notifications'),
  getMyNotifications: (userId) => request.get(`/notifications/user/${userId}`),
  createNotification: (data) => request.post('/notifications', data),
  markRead: (id) => request.put(`/notifications/${id}/read`),
  deleteNotification: (id) => request.delete(`/notifications/${id}`)
}

