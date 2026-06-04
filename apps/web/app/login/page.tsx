'use client';

import { LoginForm } from '@/components/LoginForm';
import { useAuth } from '@/lib/auth';
import { useRouter } from 'next/navigation';
import { Suspense, useEffect } from 'react';

function LoginPageInner() {
  const { user, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!loading && user) {
      router.replace('/dashboard');
    }
  }, [user, loading, router]);

  if (loading || user) {
    return null;
  }
  return <LoginForm />;
}

export default function LoginPage() {
  // <LoginForm /> usa useSearchParams; precisa de Suspense no App Router.
  return (
    <Suspense fallback={null}>
      <LoginPageInner />
    </Suspense>
  );
}
