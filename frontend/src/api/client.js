/**
 * API Client — central module for all backend HTTP calls.
 *
 * Base URL is read from the VITE_API_BASE_URL environment variable.
 * In development this is http://localhost:8080 (set in frontend/.env).
 * In production it is the deployed backend URL (set in the host's env config).
 */

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

const TOKEN_KEY = 'hivecortex_token'
const USER_KEY = 'hivecortex_user'

/**
 * Token and User session storage helpers
 */
export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setStoredToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
}

export function getStoredUser() {
  const raw = localStorage.getItem(USER_KEY)
  try {
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function setStoredUser(user) {
  if (user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  } else {
    localStorage.removeItem(USER_KEY)
  }
}

export function clearStoredAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

/**
 * Core fetch wrapper. Automatically attaches Bearer token if present
 * and throws structured Errors on non-2xx responses.
 *
 * @param {string} path - Path relative to BASE_URL, e.g. '/api/v1/health'
 * @param {RequestInit} [options] - Standard fetch options
 * @returns {Promise<any>} Parsed JSON response body
 */
export async function request(path, options = {}) {
  const url = `${BASE_URL}${path}`
  const token = getStoredToken()
  const isFormData = typeof FormData !== 'undefined' && options.body instanceof FormData

  const headers = {
    ...(isFormData ? {} : { 'Content-Type': 'application/json' }),
    Accept: 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  }

  let response
  try {
    response = await fetch(url, { ...options, headers })
  } catch (networkError) {
    throw new Error(
      `Cannot reach the backend at ${BASE_URL}. Is the server running? (${networkError.message})`
    )
  }

  if (!response.ok) {
    let errorBody
    try {
      errorBody = await response.json()
    } catch {
      errorBody = null
    }

    const message =
      errorBody?.error?.message ??
      errorBody?.message ??
      `HTTP ${response.status} ${response.statusText}`

    const err = new Error(message)
    err.status = response.status
    err.body = errorBody
    err.code = errorBody?.error?.code
    err.details = errorBody?.error?.details
    throw err
  }

  if (response.status === 204) return null

  return response.json()
}

// ---------------------------------------------------------------------------
// Health
// ---------------------------------------------------------------------------

/**
 * GET /api/v1/health
 * @returns {Promise<{ status: string }>}
 */
export async function healthCheck() {
  return request('/api/v1/health')
}

// ---------------------------------------------------------------------------
// Auth Endpoints (Prompt 009 & Prompt 011)
// ---------------------------------------------------------------------------

/**
 * POST /api/v1/auth/register
 * @param {{ email: string, password: string, fullName: string, role: string }} data
 * @returns {Promise<{ token: string, user: { id: string, email: string, fullName: string, role: string } }>}
 */
export async function registerUser(data) {
  return request('/api/v1/auth/register', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

/**
 * POST /api/v1/auth/login
 * @param {{ email: string, password: string }} credentials
 * @returns {Promise<{ token: string, user: { id: string, email: string, fullName: string, role: string } }>}
 */
export async function loginUser(credentials) {
  return request('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify(credentials),
  })
}

// ---------------------------------------------------------------------------
// Verification / Debug Endpoints (Prompt 010 & Prompt 011)
// ---------------------------------------------------------------------------

/**
 * GET /api/v1/debug/me
 * Returns authenticated principal & authorities from Spring SecurityContext
 */
export async function getAuthenticatedUser() {
  return request('/api/v1/debug/me')
}

/**
 * GET /api/v1/debug/pm-only
 * Method-security protected endpoint requiring PROJECT_MANAGER role
 */
export async function testPmOnlyEndpoint() {
  return request('/api/v1/debug/pm-only')
}

export default {
  healthCheck,
  registerUser,
  loginUser,
  getAuthenticatedUser,
  testPmOnlyEndpoint,
  getStoredToken,
  setStoredToken,
  getStoredUser,
  setStoredUser,
  clearStoredAuth,
}
