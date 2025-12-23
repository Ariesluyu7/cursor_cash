/**
 * 菜单标题到 emoji 的映射
 */
const menuEmojiMap: Record<string, string> = {
  // 主要菜单
  '仪表盘': '🏠',
  'Dashboard': '🏠',
  '凭证': '📝',
  '凭证管理': '📝',
  'Voucher': '📝',
  '出纳': '💰',
  'Cashier': '💰',
  '日记账': '📖',
  'Journal': '📖',
  '账户': '💳',
  'Account': '💳',
  '结账': '✅',
  'Settlement': '✅',
  '报表': '📊',
  'Reports': '📊',
  '采购管理': '🛒',
  'Purchase': '🛒',
  'Procurement': '🛒',
  '销售管理': '💼',
  'Sales': '💼',
  
  // 子菜单
  '供应商': '👥',
  'Supplier': '👥',
  '采购订单': '📋',
  'Purchase Order': '📋',
  '客户': '👤',
  'Customer': '👤',
  '发票': '🧾',
  'Invoice': '🧾',
  
  // 系统管理相关
  '系统管理': '⚙️',
  'System': '⚙️',
  '用户管理': '👤',
  'User': '👤',
  '角色管理': '🎭',
  'Role': '🎭',
  '分组管理': '👥',
  'Group': '👥',
  '菜单管理': '📑',
  'Menu': '📑',
  '部门管理': '🏢',
  'Dept': '🏢',
  '岗位管理': '💼',
  'Post': '💼',
  
  // 其他
  '组织管理': '🏛️',
  'Organizations': '🏛️',
  '员工管理': '👨‍💼',
  'Employee': '👨‍💼',
  '薪资管理': '💵',
  'Salary': '💵',
  '权限管理': '🔐',
  'Permission': '🔐',
  '访问控制': '🔒',
  'Access': '🔒',
  '安全配置': '🛡️',
  'Security': '🛡️',
  '配置管理': '⚙️',
  'Config': '⚙️',
  '日志审计': '📜',
  'Audit': '📜',
  '账套管理': '📚',
  'Book': '📚',
  '科目管理': '📖',
  'Subject': '📖',
  '准则管理': '📐',
  'Standard': '📐',
}

/**
 * 根据菜单标题或图标名称获取对应的 emoji
 * @param title 菜单标题
 * @param icon 图标名称（可选）
 * @returns emoji 字符串，如果没有匹配则返回 null
 */
export function getMenuEmoji(title: string, icon?: string): string | null {
  // 优先使用标题匹配
  if (title && menuEmojiMap[title]) {
    return menuEmojiMap[title]
  }
  
  // 如果标题不匹配，尝试使用图标名称匹配
  if (icon && menuEmojiMap[icon]) {
    return menuEmojiMap[icon]
  }
  
  // 没有匹配返回 null
  return null
}

/**
 * 判断一个字符串是否是 emoji（简单判断）
 * @param str 字符串
 * @returns 是否是 emoji
 */
export function isEmoji(str: string): boolean {
  if (!str) return false
  // 简单的 emoji 检测：如果字符串很短且包含 emoji 字符范围
  const emojiRegex = /[\u{1F300}-\u{1F9FF}]|[\u{2600}-\u{26FF}]|[\u{2700}-\u{27BF}]/u
  return emojiRegex.test(str) && str.length <= 3
}

