export class ApiError extends Error {
    status: number
    body: unknown

    constructor(status: number, message: string, body?: unknown) {
        super(message)
        this.status = status
        this.body = body
    }
}

let authToken: string | null = null
let onUnauthorized: () => void = () => {}

export function setAuthToken(token: string | null) {
    authToken = token
}

export function setOnUnauthorized(handler: () => void) {
    onUnauthorized = handler
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers)
    headers.set('Content-Type', 'application/json')
    if (authToken) {
        headers.set('Authorization', `Bearer ${authToken}`)
    }

    const response = await fetch(path, { ...options, headers })

    if (response.status === 401) {
        onUnauthorized()
    }

    if (!response.ok) {
        let message = `Błąd ${response.status}`
        let body: unknown
        try {
            body = await response.json()
            const problem = body as { detail?: string; title?: string }
            message = problem.detail ?? problem.title ?? message
        } catch {

        }
        throw new ApiError(response.status, message, body)
    }

    if (response.status === 204) {
        return undefined as T
    }
    return response.json() as Promise<T>
}

export function getErrorMessage(e: unknown): string {
    if (e instanceof ApiError) return e.message;
    return "Can not connect to the server!";
}