const DEFAULT_TARGET = '/account';

/**
 * Where to go after signing in. Only same-site paths are accepted, so a crafted
 * link like /login?redirect=https://evil.example cannot send users elsewhere.
 */
export function safeRedirectTarget(value: string | null): string {
  // Browsers drop tabs and line breaks from addresses, so "/<tab>/evil.example" would leave the site.
  if (!value || !/^\/(?!\/)[\x21-\x7e]*$/.test(value) || value.includes('\\')) {
    return DEFAULT_TARGET;
  }
  return new URL(value, window.location.origin).origin === window.location.origin ? value : DEFAULT_TARGET;
}

export function loginPathFor(pathname: string, search = ''): string {
  return `/login?redirect=${encodeURIComponent(pathname + search)}`;
}
