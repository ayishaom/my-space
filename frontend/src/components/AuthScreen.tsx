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
      <div className="auth-layout">
        <section className="auth-story" aria-label="Welcome to My Space">
          <div className="auth-story-brand">
            <span className="auth-story-flower" aria-hidden="true">
              ✿
            </span>
            <span>my space.</span>
          </div>

          <div className="auth-story-content">
            <span className="auth-story-eyebrow">
               WHERE YOUR PLANS COME TOGETHER, BEAUTIFULLY
            </span>

            <h2>
              Your next chapter
              <br />
              starts here.
            </h2>

            <p>
              A lovely little space to discover opportunities,
              organize your goals, and celebrate every step forward.
            </p>

            <div className="auth-story-decoration" aria-hidden="true">
              <span>✿</span>
              <span>✧</span>
              <span>❀</span>
            </div>
          </div>

          <p className="auth-story-footer">
            Little steps, lovely progress.
          </p>
        </section>

        <section className="auth-form-panel">
          <div className="auth-card">
            <div className="auth-mobile-brand">
              <span aria-hidden="true">✿</span> my space.
            </div>



            <h1>
              {mode === 'login'
                ? 'Hello again!'
                : 'Make room for new beginnings.'}
            </h1>

            <p className="auth-description">
              {mode === 'login'
                ? 'Ready for your next step?'
                : 'Create your space to organize opportunities and grow at your own pace.'}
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
                placeholder={
                  mode === 'register'
                    ? 'At least 8 characters'
                    : 'Enter your password'
                }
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
                {mode === 'login' ? 'Create one' : 'Sign in'}
              </button>
            </p>

            <p className="auth-form-footer">
              A little progress looks lovely on you. ✿
            </p>
          </div>
        </section>
      </div>
    </main>
  );
}
