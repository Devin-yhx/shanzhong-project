/**
 * 订单对账状态枚举 (财务视角)
 */
export enum ReconcileStatusEnum {
  UNCHECKED = 0, // 未核对
  CONFIRMED = 1, // 已核对无误
  DISPUTED = 2, // 异常/有差异
}

/**
 * 根据对账状态值获取文本
 */
export function getReconcileStatusText(value?: number): string {
  if (value === undefined) return '-'
  switch (value) {
    case ReconcileStatusEnum.UNCHECKED:
      return '未核对'
    case ReconcileStatusEnum.CONFIRMED:
      return '已核对无误'
    case ReconcileStatusEnum.DISPUTED:
      return '异常/有差异'
    default:
      return '未知状态'
  }
}

/**
 * 根据对账状态值获取颜色
 */
export function getReconcileStatusColor(value?: number): string {
  switch (value) {
    case ReconcileStatusEnum.UNCHECKED:
      return 'gray'
    case ReconcileStatusEnum.CONFIRMED:
      return 'green'
    case ReconcileStatusEnum.DISPUTED:
      return 'red'
    default:
      return 'default'
  }
}

/**
 * 订单计价匹配状态枚举 (系统/财务视角)
 */
export enum MatchStatusEnum {
  UNMATCHED = 'UNMATCHED', // 未匹配
  MATCHED = 'MATCHED', // 已匹配
  LOCKED = 'LOCKED', // 已锁定
}

/**
 * 根据匹配状态值获取文本
 */
export function getMatchStatusText(value?: string): string {
  if (!value) return '-'
  switch (value) {
    case MatchStatusEnum.UNMATCHED:
      return '未匹配'
    case MatchStatusEnum.MATCHED:
      return '已匹配'
    case MatchStatusEnum.LOCKED:
      return '已锁定'
    default:
      return '未知状态'
  }
}

/**
 * 根据匹配状态值获取颜色
 */
export function getMatchStatusColor(value?: string): string {
  switch (value) {
    case MatchStatusEnum.UNMATCHED:
      return 'gray'
    case MatchStatusEnum.MATCHED:
      return 'blue'
    case MatchStatusEnum.LOCKED:
      return 'orange'
    default:
      return 'default'
  }
}
