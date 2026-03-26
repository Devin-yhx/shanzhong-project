/**
 * 用户角色枚举
 */
export enum UserRoleEnum {
  /** 网点 */
  OUTLET = 'outlet',
  /** 管理员 */
  ADMIN = 'admin',
  /** 财务 */
  FINANCE = 'finance',
}

/**
 * 获取用户角色标签
 * @param role 角色值
 * @returns 角色标签
 */
export function getUserRoleLabel(role: string): string {
  switch (role) {
    case UserRoleEnum.OUTLET:
      return '网点'
    case UserRoleEnum.ADMIN:
      return '管理员'
    case UserRoleEnum.FINANCE:
      return '财务'
    default:
      return '未知'
  }
}

/**
 * 获取用户角色标签颜色
 * @param role 角色值
 * @returns 标签颜色
 */
export function getUserRoleColor(role: string): string {
  switch (role) {
    case UserRoleEnum.OUTLET:
      return 'blue'
    case UserRoleEnum.ADMIN:
      return 'green'
    case UserRoleEnum.FINANCE:
      return 'gold'
    default:
      return 'gray'
  }
}

/**
 * 根据 value 获取用户角色枚举
 * @param value 枚举值
 * @returns 用户角色枚举
 */
export function getUserRoleEnumByValue(value: string): UserRoleEnum | null {
  switch (value) {
    case UserRoleEnum.OUTLET:
      return UserRoleEnum.OUTLET
    case UserRoleEnum.ADMIN:
      return UserRoleEnum.ADMIN
    case UserRoleEnum.FINANCE:
      return UserRoleEnum.FINANCE
    default:
      return null
  }
}
