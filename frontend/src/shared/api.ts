/** Every call to the backend goes through here, so sign-in and errors are handled once. */
export class ApiError extends Error {
  constructor(readonly status: number, readonly error: string, message: string) { super(message) }
}

export interface Paged<T> { items: T[]; page: number; size: number; total: number }

export async function api<T>(path: string, init: { method?: string; body?: unknown } = {}): Promise<T> {
  const response = await fetch(`/api/v1${path}`, {
    method: init.method ?? 'GET',
    headers: { 'Content-Type': 'application/json' },
    body: init.body === undefined ? undefined : JSON.stringify(init.body),
  })
  if (response.status === 204) return undefined as T
  const data = await response.json().catch(() => null)
  if (!response.ok) throw new ApiError(response.status, data?.error ?? 'UNKNOWN', data?.message ?? 'Something went wrong. Try again.')
  return data as T
}

/** Paise to rupees, for display only. */
export const money = (minor: number, currency = 'INR') =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(minor / 100)
