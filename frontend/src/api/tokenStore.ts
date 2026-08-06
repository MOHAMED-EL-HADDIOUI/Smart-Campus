// In-memory token storage.
//
// SECURITY: tokens are deliberately NOT persisted in localStorage/sessionStorage.
// Storing JWTs in localStorage exposes them to any XSS payload that can reach
// the page; keeping them in memory means a page script cannot read a persisted
// credential, and tokens are automatically dropped on full page navigation.
//
// The web app relies on a SameSite=Strict HttpOnly refresh cookie for session
// renewal; only the short-lived access token lives in JS memory.
let accessToken: string | null = null;

type Listener = () => void;
const listeners = new Set<Listener>();

export const tokenStore = {
  getAccessToken: () => accessToken,

  setAccessToken: (token: string | null) => {
    accessToken = token;
    listeners.forEach((listener) => listener());
  },

  clear: () => {
    accessToken = null;
    listeners.forEach((listener) => listener());
  },

  subscribe: (listener: Listener) => {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },
};