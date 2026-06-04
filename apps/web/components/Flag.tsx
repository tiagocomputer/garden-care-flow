import type { Locale } from '@/lib/translations';

interface FlagProps {
  locale: Locale;
  size?: number;
  className?: string;
}

/**
 * Bandeiras SVG inline. Usadas no lugar dos emojis 🇧🇷/🇺🇸/🇫🇷 porque o Windows
 * não tem suporte nativo a glyphs de bandeiras regionais em emoji.
 *
 * São versões simplificadas (legíveis em ~18px) com proporção 10:7.
 */
export function Flag({ locale, size = 18, className }: FlagProps) {
  const height = Math.round((size * 7) / 10);
  const common = {
    width: size,
    height,
    'aria-hidden': true as const,
    className,
    style: {
      display: 'block',
      borderRadius: 2,
      boxShadow: 'inset 0 0 0 1px rgba(15, 23, 42, 0.12)',
      flexShrink: 0,
    },
  };

  switch (locale) {
    case 'pt-BR':
      return (
        <svg viewBox="0 0 20 14" {...common}>
          <rect width="20" height="14" fill="#009C3B" />
          <polygon points="10,1.8 17.5,7 10,12.2 2.5,7" fill="#FEDF00" />
          <circle cx="10" cy="7" r="2.8" fill="#002776" />
        </svg>
      );
    case 'en':
      return (
        <svg viewBox="0 0 20 14" {...common}>
          {Array.from({ length: 7 }).map((_, i) => (
            <rect
              key={i}
              x="0"
              y={i * 2}
              width="20"
              height="2"
              fill={i % 2 === 0 ? '#B22234' : '#FFFFFF'}
            />
          ))}
          <rect x="0" y="0" width="8" height="6" fill="#3C3B6E" />
        </svg>
      );
    case 'fr':
      return (
        <svg viewBox="0 0 20 14" {...common}>
          <rect x="0" width="6.67" height="14" fill="#0055A4" />
          <rect x="6.67" width="6.67" height="14" fill="#FFFFFF" />
          <rect x="13.33" width="6.67" height="14" fill="#EF4135" />
        </svg>
      );
  }
}
