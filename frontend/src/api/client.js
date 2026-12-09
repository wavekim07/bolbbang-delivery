// 모든 API 호출은 같은 주소의 /api 로 보냄.
// 개발: vite가 localhost:8080 으로 넘김 / 배포: Vercel rewrite가 Railway로 넘김
export async function api(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json', ...(options.headers ?? {}) },
    ...options,
  })
  const data = await res.json().catch(() => null)
  if (!res.ok) throw new Error(data?.message ?? `요청 실패 (${res.status})`)
  return data
}
