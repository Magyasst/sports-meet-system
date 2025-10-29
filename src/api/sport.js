import request from './request'

export const sportApi = {
  getSports: () => request.get('/sports'),
  getSportById: (id) => request.get(`/sports/${id}`),
  addSport: (data) => request.post('/sports', data),
  updateSport: (data) => request.put('/sports', data),
  deleteSport: (id) => request.delete(`/sports/${id}`),
  getSportsByType: (type) => request.get(`/sports/type/${type}`)
}