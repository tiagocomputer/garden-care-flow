import './globals.css';
import type { Metadata } from 'next';
import type { ReactNode } from 'react';
import { AuthProvider } from '@/lib/auth';

export const metadata: Metadata = {
  title: 'Garden Care Flow',
  description: 'Cuide da sua horta passo a passo: plantio, rega, lembretes e pragas.',
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="pt-BR">
      <body>
        <AuthProvider>{children}</AuthProvider>
      </body>
    </html>
  );
}
