'use client';

import { useAuth } from '@/lib/auth';
import { ApiError } from '@garden/api-client';
import { useRouter } from 'next/navigation';
import { useState } from 'react';

export function LoginForm() {
  const { login, register } = useAuth();
  const router = useRouter();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone;
      if (mode === 'register') {
        await register({ name, email, password, timezone });
      } else {
        await login({ email, password });
      }
      router.replace('/');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Algo deu errado. Tente novamente.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="card auth-card">
        <div className="center">
          <h1 style={{ color: 'var(--green-700)', marginBottom: 4 }}>🌱 Garden Care Flow</h1>
          <p className="muted" style={{ marginTop: 0 }}>
            {mode === 'login' ? 'Entre para cuidar da sua horta' : 'Crie sua conta'}
          </p>
        </div>

        <form onSubmit={handleSubmit}>
          {mode === 'register' && (
            <>
              <label htmlFor="name">Nome</label>
              <input
                id="name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
                autoComplete="name"
              />
            </>
          )}

          <label htmlFor="email">E-mail</label>
          <input
            id="email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            autoComplete="email"
          />

          <label htmlFor="password">Senha</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={8}
            autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
          />

          {error && <p className="error">{error}</p>}

          <button className="btn" type="submit" disabled={submitting} style={{ width: '100%', marginTop: 16, justifyContent: 'center' }}>
            {submitting ? 'Aguarde…' : mode === 'login' ? 'Entrar' : 'Cadastrar'}
          </button>
        </form>

        <p className="center muted" style={{ marginTop: 16, fontSize: 13 }}>
          {mode === 'login' ? 'Ainda não tem conta?' : 'Já tem conta?'}{' '}
          <a
            href="#"
            onClick={(e) => {
              e.preventDefault();
              setError(null);
              setMode(mode === 'login' ? 'register' : 'login');
            }}
          >
            {mode === 'login' ? 'Cadastre-se' : 'Entrar'}
          </a>
        </p>
      </div>
    </div>
  );
}
