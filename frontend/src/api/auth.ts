
export type AuthUser = {
  id: number;
  email: string;
};

type CsrfToken = {
  token: string;
  headerName: string;
  parameterName: string;
};

let csrfToken: CsrfToken | null = null;

export async function refreshCsrfToken(): Promise<void> {
  const response = await fetch('/api/auth/csrf', {
    credentials: 'same-origin',
  });

  if (!response.ok) {
    throw new Error('Could not initialize security token.');
  }

  csrfToken = (await response.json()) as CsrfToken;
}

async function getCsrfToken(): Promise<CsrfToken> {
  if (!csrfToken) {
    await refreshCsrfToken();
  }

  return csrfToken!;
}

export async function authFetch(
  url: string,
  options: RequestInit = {}
): Promise<Response> {
  const method = (options.method ?? 'GET').toUpperCase();

  const headers = new Headers(options.headers);

  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
    const csrf = await getCsrfToken();
    headers.set(csrf.headerName, csrf.token);
  }

  return fetch(url, {
    ...options,
    method,
    headers,
    credentials: 'same-origin',
  });
}

export async function getCurrentUser(): Promise<AuthUser | null> {
  const response = await authFetch('/api/auth/me');

  if (response.status === 401) {
    return null;
  }

  if (!response.ok) {
    throw new Error('Could not check your login session.');
  }

  return (await response.json()) as AuthUser;
}

export async function login(
  email: string,
  password: string
): Promise<AuthUser> {
  const form = new URLSearchParams({
    email,
    password,
  });

  const response = await authFetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: form.toString(),
    redirect: 'manual',
  });

  if (!response.ok) {
    throw new Error('Login failed. Check your email and password.');
  }

  // Spring Security rotates the CSRF token after login.
  csrfToken = null;
  await refreshCsrfToken();

  const user = await getCurrentUser();

  if (!user) {
    throw new Error('Login did not establish a session.');
  }

  return user;
}

export async function register(
  email: string,
  password: string
): Promise<AuthUser> {
  const response = await authFetch('/api/auth/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ email, password }),
  });

  if (response.status === 409) {
    throw new Error('An account with this email already exists.');
  }

  if (!response.ok) {
    throw new Error('Registration failed. Please check your details.');
  }

  return (await response.json()) as AuthUser;
}

export async function logout(): Promise<void> {
  const response = await authFetch('/api/auth/logout', {
    method: 'POST',
    redirect: 'manual',
  });

  if (!response.ok) {
    throw new Error('Logout failed.');
  }

  csrfToken = null;
}
