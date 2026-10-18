
import { useState } from 'react';
import type { FormEvent } from 'react';

import { login, register } from '../api/auth';
import type { AuthUser } from '../api/auth';

import './AuthScreen.css';

type AuthScreenProps = {
  onAuthenticated: (user: AuthUser) => void;
};

export default function AuthScreen({
  onAuthenticated,
}: AuthScreenProps) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(
    event: FormEvent<HTMLFormElement>
  ): Promise<void> {
    event.preventDefault();

    setError(null);
    setSubmitting(true);

    try {
      if (mode === 'register') {
        await register(email, password);
      }

      // Registration creates the account, then we sign in.
      const user = await login(email, password);

      onAuthenticated(user);
    } catch (error) {
      setError(
        error instanceof Error
          ? error.message
          : 'Something went wrong. Please try again.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  function switchMode(): void {
    setMode((previous) =>
      previous === 'login' ? 'register' : 'login'
    );
    setError(null);
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-brand">
          <span className="auth-brand-mark">O</span>
          <span>orbic</span>
        </div>

        <p className="auth-eyebrow">
          YOUR JOB SEARCH, ORGANIZED
        </p>

        <h1>
          {mode === 'login'
            ? 'Welcome back.'
            : 'Start your journey.'}
        </h1>

        <p className="auth-description">
          {mode === 'login'
            ? 'Sign in to manage your opportunities, applications, and next steps.'
            : 'Create an account to keep your job search organized in one place.'}
        </p>

        <form onSubmit={(event) => void handleSubmit(event)}>
          <label htmlFor="auth-email">Email address</label>
          <input
            id="auth-email"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            placeholder="you@example.com"
            required
          />

          <label htmlFor="auth-password">Password</label>
          <input
            id="auth-password"
            type="password"
            autoComplete={
              mode === 'login'
                ? 'current-password'
                : 'new-password'
            }
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder="At least 8 characters"
            minLength={mode === 'register' ? 8 : undefined}
            required
          />

          {error && (
            <p className="auth-error" role="alert">
              {error}
            </p>
          )}

          <button
            className="auth-submit"
            type="submit"
            disabled={submitting}
          >
            {submitting
              ? 'Please wait...'
              : mode === 'login'
                ? 'Sign in'
                : 'Create account'}
          </button>
        </form>

        <p className="auth-switch">
          {mode === 'login'
            ? "Don't have an account?"
            : 'Already have an account?'}{' '}
          <button
            type="button"
            onClick={switchMode}
            disabled={submitting}
          >
            {mode === 'login'
              ? 'Create one'
              : 'Sign in'}
          </button>
        </p>
      </section>
    </main>
  );
}
