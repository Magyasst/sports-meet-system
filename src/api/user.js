import request from './request'

export const userApi = {
  login: (data) => request.post('/users/login', data),
  getUsers: () => request.get('/users'),
  getUserById: (id) => request.get(`/users/${id}`),
  register: (data) => request.post('/users', data),
  updateUser: (data) => request.put('/users', data),
  deleteUser: (id) => request.delete(`/users/${id}`),
  getUsersByRole: (role) => request.get(`/users/role/${role}`)
}