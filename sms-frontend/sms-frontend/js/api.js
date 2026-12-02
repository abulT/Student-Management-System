'use strict';

class ApiError extends Error {
  constructor(status, message, fields) {
    super(message);
    this.status = status;
    this.fields = fields || null;
  }
}

const Api = (() => {
  const SESSION_KEY = 'sms.session';
  let unauthorizedHandler = () => {};

  function getSession() {
    try {
      const s = JSON.parse(localStorage.getItem(SESSION_KEY) || 'null');
      if (s && s.expiresAt && Date.now() >= s.expiresAt) {
        localStorage.removeItem(SESSION_KEY);
        return null;
      }
      return s;
    } catch {
      return null;
    }
  }

  function setSession(authResponse) {
    const session = {
      token: authResponse.token,
      email: authResponse.email,
      role: authResponse.role,
      expiresAt: Date.now() + authResponse.expiresInMs
    };
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    return session;
  }

  function clearSession() {
    localStorage.removeItem(SESSION_KEY);
  }

  async function request(path, { method = 'GET', body, auth = true } = {}) {
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    const session = getSession();
    if (auth && session) headers.Authorization = `Bearer ${session.token}`;

    let res;
    try {
      res = await fetch(window.SMS_CONFIG.API_BASE + path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
    } catch {
      throw new ApiError(0, `Cannot reach the server at ${window.SMS_CONFIG.API_BASE}. Check that the backend is running.`);
    }

    if (res.status === 204) return null;
    const data = await res.json().catch(() => null);

    if (!res.ok) {
      if (res.status === 401 && auth) unauthorizedHandler();
      throw new ApiError(res.status, (data && data.message) || `Request failed (${res.status})`, data && data.validationErrors);
    }
    return data;
  }

  return {
    getSession, setSession, clearSession,
    onUnauthorized: fn => { unauthorizedHandler = fn; },
    get: path => request(path),
    post: (path, body, opts = {}) => request(path, { method: 'POST', body, ...opts }),
    put: (path, body) => request(path, { method: 'PUT', body }),
    patch: (path, body) => request(path, { method: 'PATCH', body }),
    del: path => request(path, { method: 'DELETE' })
  };
})();
