// 백엔드 ErrorResponse와 같은 모양
export type ApiError = {
  code: string
  message: string
  errors?: { field: string; message: string }[]
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  let res: Response
  try {
    res = await fetch(`/api${path}`, {
      ...options,
      headers: { 'Content-Type': 'application/json', ...options.headers },
      credentials: 'include',
    })
  } catch {
    // 서버가 꺼져 있거나 인터넷이 끊김
    throw { code: 'NETWORK', message: '서버에 연결할 수 없습니다.' } satisfies ApiError
  }

  if (!res.ok) {
    const error = await res.json().catch(() => null)
    throw (error ?? { code: 'UNKNOWN', message: '요청에 실패했습니다.' }) as ApiError
  }

  if (res.status === 204) return undefined as T
  return res.json()
}