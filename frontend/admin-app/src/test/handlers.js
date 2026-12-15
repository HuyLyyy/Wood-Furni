/**
 * Shared MSW request handlers for admin-app tests.
 */
import { http, HttpResponse } from 'msw';

// Keep in sync with the baseURL pinned in src/test/setup.js (3001).
// Vitest's env sets 3000 for app code, but MSW handlers must match the
// axios instance that setup.js actually patches.
export const API_BASE =
    (typeof process !== 'undefined' && process.env?.VITEST_TEST_API_BASE)
    || 'http://localhost:3001/api/v1';

export const ok = (data, message = 'OK') =>
    HttpResponse.json({
        success: true,
        message,
        data,
        errors: null,
        timestamp: new Date().toISOString(),
    });

export const err = (status, message, errors = null) =>
    HttpResponse.json(
        {
            success: false,
            message,
            data: null,
            errors,
            timestamp: new Date().toISOString(),
        },
        { status }
    );

export const handlers = [
    /**
     * Default handler for /auth/me — AuthContext's bootstrap effect
     * (`fetch /auth/me` on mount) always issues this call when a token
     * is present in localStorage. Returning 401 lets the AuthContext
     * silently clear the session. Individual tests that need a valid
     * session can override via `server.use(...)`.
     */
    http.get(`${API_BASE}/auth/me`, () =>
        err(401, 'Unauthenticated')
    ),
];
