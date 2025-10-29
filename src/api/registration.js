import request from './request'

export const registrationApi = {
  getRegistrations: () => request.get('/registrations'),
  getRegistrationDetails: () => request.get('/registrations/details'),
  getRegistrationById: (id) => request.get(`/registrations/${id}`),
  getRegistrationsByStudentId: (studentId) => request.get(`/registrations/student/${studentId}`),
  getRegistrationsBySportId: (sportId) => request.get(`/registrations/sport/${sportId}`),
  registerSport: (data) => request.post('/registrations', data),
  updateRegistration: (data) => request.put('/registrations', data),
  deleteRegistration: (id) => request.delete(`/registrations/${id}`)
}