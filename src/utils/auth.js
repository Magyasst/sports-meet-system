export const getRoleName = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生',
    'REFEREE': '裁判'
  }
  return roleMap[role] || role
}

export const getStatusName = (status) => {
  return status === 1 ? '启用' : '禁用'
}

export const getRegistrationStatusName = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return statusMap[status] || status
}
