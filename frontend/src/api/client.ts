export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const res = await fetch(`/api${path}`, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...options.headers },
    credentials: 'include', // 로그인 쿠키 같이 보내기
  })

  if (!res.ok) {
    // 백엔드에서 만든 에러 형식 {code, message, errors}를 그대로 던짐
    const error = await res.json().catch(() => null)
    throw error ?? { code: 'UNKNOWN', message: '요청에 실패했습니다.' }
  }

  if (res.status === 204) return undefined as T // 응답 내용이 없을 때
  return res.json()
}