import { t } from './i18n.js';

// Tous les appels HTTP passent par ce fichier
const TOKEN_KEY = 'token';
export const SESSION_EXPIRED = 'session-expired';

export const hasToken = () => sessionStorage.getItem(TOKEN_KEY) !== null;

export async function api(path, { method = 'GET', body } = {}) {
  const headers = {};
  const token = sessionStorage.getItem(TOKEN_KEY);
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const response = await fetch(`/api${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  }).catch(() => {
    throw new Error(t('Cannot reach the server. Check your connection and try again.'));
  });
  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    // réponse non JSON, par exemple si le backend est arrêté
  }
  if (!response.ok) {
    // jeton expiré ou compte désactivé : App affiche de nouveau la page de connexion
    if (response.status === 401 && token) window.dispatchEvent(new Event(SESSION_EXPIRED));
    const error = new Error(data?.message ?? t('The server is not responding. Try again in a moment.'));
    error.status = response.status;
    error.fields = data?.fields ?? {};
    throw error;
  }
  return data;
}

export async function login(username, password) {
  logout();
  const { token, ...user } = await api('/auth/login', { method: 'POST', body: { username, password } });
  sessionStorage.setItem(TOKEN_KEY, token);
  return user;
}

export function logout() {
  sessionStorage.removeItem(TOKEN_KEY);
}
