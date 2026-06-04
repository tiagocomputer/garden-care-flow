import './globals.css';
import type { Metadata } from 'next';
import type { ReactNode } from 'react';
import { AuthProvider } from '@/lib/auth';
import { I18nProvider } from '@/lib/i18n';
import { ThemeProvider, themeInitScript } from '@/lib/theme';

export const metadata: Metadata = {
  title: 'Garden Care Flow — Cuide do seu jardim com inteligência',
  description:
    'Acompanhe cada planta, receba lembretes na hora certa e nunca mais esqueça de regar. Web e mobile.',
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="pt-BR">
      <head>
        {/* Aplica o tema antes da hidratação para evitar flicker. */}
        <script dangerouslySetInnerHTML={{ __html: themeInitScript }} />
      </head>
      <body>
        <ThemeProvider>
          <I18nProvider>
            <AuthProvider>{children}</AuthProvider>
          </I18nProvider>
        </ThemeProvider>
      </body>
    </html>
  );
}
