'use client';

import { useI18n } from '@/lib/i18n';
import { LOCALES, LOCALE_FLAGS, LOCALE_LABELS, type Locale } from '@/lib/translations';
import { useEffect, useRef, useState } from 'react';

export function LanguageToggle() {
  const { locale, setLocale, t } = useI18n();
  const [open, setOpen] = useState(false);
  const wrapperRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    function handleClick(e: MouseEvent) {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    }
    function handleEsc(e: KeyboardEvent) {
      if (e.key === 'Escape') setOpen(false);
    }
    document.addEventListener('mousedown', handleClick);
    document.addEventListener('keydown', handleEsc);
    return () => {
      document.removeEventListener('mousedown', handleClick);
      document.removeEventListener('keydown', handleEsc);
    };
  }, [open]);

  return (
    <div className="lang-menu" ref={wrapperRef}>
      <button
        type="button"
        className="icon-btn"
        onClick={() => setOpen((v) => !v)}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-label={t.preferences.language}
        title={t.preferences.language}
      >
        <span aria-hidden>{LOCALE_FLAGS[locale]}</span>
        <span>{locale.toUpperCase()}</span>
      </button>
      {open && (
        <div className="lang-list" role="listbox">
          {LOCALES.map((code) => (
            <button
              key={code}
              type="button"
              role="option"
              aria-current={code === locale}
              className="lang-item"
              onClick={() => {
                setLocale(code as Locale);
                setOpen(false);
              }}
            >
              <span aria-hidden>{LOCALE_FLAGS[code]}</span>
              <span>{LOCALE_LABELS[code]}</span>
              {code === locale && <span className="lang-check" aria-hidden>✓</span>}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
