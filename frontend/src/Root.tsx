import { useEffect, useState } from 'react';

import App from './App';
import AuthScreen from './components/AuthScreen';

import { getCurrentUser, logout } from './api/auth';
import type { AuthUser } from './api/auth';

export default function Root() {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [sessionError, setSessionError] = useState<string | null>(null);
  const [loggingOut, setLoggingOut] = useState(false);

  useEffect(() => {
    let active = true;

    async function checkSession() {
      try {
        const currentUser = await getCurrentUser();

        if (active) {
          setUser(currentUser);
        }
      } catch {
        if (active) {
          setSessionError('Could not check your session. Please refresh.');
        }
      } finally {
        if (active) {
          setCheckingSession(false);
        }
      }
    }

    void checkSession();

    return () => {
      active = false;
    };
  }, []);

  async function handleLogout() {
    setLoggingOut(true);

    try {
      await logout();
      setUser(null);
      setSessionError(null);
    } catch {
      setSessionError('Could not sign out. Please try again.');
    } finally {
      setLoggingOut(false);
    }
  }

  if (checkingSession) {
    return <p style={{ padding: 32 }}>Loading My Space...</p>;
  }

  if (sessionError) {
    return (
      <main style={{ padding: 32 }}>
        <p role="alert">{sessionError}</p>
        <button
          type="button"
          onClick={() => window.location.reload()}
        >
          Retry
        </button>
      </main>
    );
  }

  if (!user) {
    return (
      <AuthScreen
        onAuthenticated={(authenticatedUser) => {
          setUser(authenticatedUser);
          setSessionError(null);
        }}
      />
    );
  }

  return (
    <App
      userEmail={user.email}
      onLogout={() => void handleLogout()}
      loggingOut={loggingOut}
    />
  );
}
