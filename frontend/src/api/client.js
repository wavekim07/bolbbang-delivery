// 모든 API 호출은 같은 주소의 /api 로 보냄.
// 개발: vite가 localhost:8080 으로 넘김 / 배포: Vercel rewrite가 Railway로 넘김
export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.status = status
  }
}

export async function api(path, { body, ...options } = {}) {
  const res = await fetch(`/api${path}`, {
    credentials: 'include',
    method: body ? 'POST' : 'GET',
    headers: { 'Content-Type': 'application/json', ...(options.headers ?? {}) },
    body: body ? JSON.stringify(body) : undefined,
    ...options,
  })
  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (!res.ok) throw new ApiError(data?.message ?? `요청 실패 (${res.status})`, res.status)
  return data
}
