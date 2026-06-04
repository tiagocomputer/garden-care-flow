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
        className="icon-btn lang-trigger"
        onClick={() => setOpen((v) => !v)}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-label={t.preferences.language}
      >
        <span aria-hidden className="lang-flag">{LOCALE_FLAGS[locale]}</span>
        <span className="lang-name">{LOCALE_LABELS[locale]}</span>
        <span aria-hidden className="lang-caret">▾</span>
      </button>
      {open && (
        <div className="lang-list" role="listbox" aria-label={t.preferences.language}>
          {LOCALES.map((code) => {
            const active = code === locale;
            return (
              <button
                key={code}
                type="button"
                role="option"
                aria-selected={active}
                aria-current={active}
                className="lang-item"
                onClick={() => {
                  setLocale(code as Locale);
                  setOpen(false);
                }}
              >
                <span aria-hidden className="lang-flag">{LOCALE_FLAGS[code]}</span>
                <span className="lang-item-name">{LOCALE_LABELS[code]}</span>
                <span className="lang-item-code">{code.toUpperCase()}</span>
                {active && <span className="lang-check" aria-hidden>✓</span>}
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}
