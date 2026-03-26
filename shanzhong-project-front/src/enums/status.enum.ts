/**
 * 用户状态枚举
 * 账号状态：1-正常启用，0-冻结/禁用
 */
export enum UserStatusEnum {
  /** 0: 冻结/禁用 */
  DISABLED = 0,
  /** 1: 正常启用 */
  ENABLED = 1,
}

/**
 * 获取用户状态标签
 * @param status 状态值
 * @returns 状态标签
 */
export function getUserStatusLabel(status: number): string {
  switch (status) {
    case UserStatusEnum.ENABLED:
      return '启用'
    case UserStatusEnum.DISABLED:
      return '冻结/禁用'
    default:
      return '未知'
  }
}

/**
 * 获取用户状态标签颜色
 * @param status 状态值
 * @returns 标签颜色
 */
export function getUserStatusColor(status: number): string {
  switch (status) {
    case UserStatusEnum.ENABLED:
      return 'green'
    case UserStatusEnum.DISABLED:
      return 'red'
    default:
      return 'gray'
  }
}
