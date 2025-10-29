import request from './request'

export const statisticsApi = {
  getDashboardStats: () => request.get('/statistics/dashboard'),
  getRegistrationStats: () => request.get('/statistics/registrations'),
  getSportParticipationStats: () => request.get('/statistics/sport-participation'),
  getClassParticipationStats: () => request.get('/statistics/class-participation'),
  getScoreStats: () => request.get('/statistics/scores'),
  getGenderParticipationRatio: () => request.get('/statistics/gender-ratio'),
  getSportTypeDistribution: () => request.get('/statistics/sport-type-distribution')
}