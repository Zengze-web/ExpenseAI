const ROLE_ALIAS = {
  finance_admin: 'finance',
  dept_manager: 'user'
}

export function normalizeRole(rawRole) {
  let role = (rawRole || '').toString().trim().toLowerCase()
  if (role.startsWith('role_')) {
    role = role.slice(5)
  }
  role = ROLE_ALIAS[role] || role
  return role || 'user'
}

export function getStoredRole() {
  return normalizeRole(localStorage.getItem('userRole'))
}
