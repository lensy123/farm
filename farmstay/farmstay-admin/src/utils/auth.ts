/** JWT 是否为 header.payload.signature 三段结构 */
export function isJwtFormat(token: string): boolean {
  const parts = token.split('.')
  return parts.length === 3 && parts.every((p) => p.length > 0)
}

/** 读取 localStorage token；格式非法时自动清除 */
export function getStoredToken(): string | null {
  const token = localStorage.getItem('token')
  if (!token) return null
  if (!isJwtFormat(token)) {
    localStorage.removeItem('token')
    return null
  }
  return token
}
