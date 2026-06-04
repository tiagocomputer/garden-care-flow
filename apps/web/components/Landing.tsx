'use client';

import { LanguageToggle } from '@/components/LanguageToggle';
import { ThemeToggle } from '@/components/ThemeToggle';
import { useAuth } from '@/lib/auth';
import { useI18n } from '@/lib/i18n';
import Link from 'next/link';

export function Landing() {
  const { t } = useI18n();
  const { user } = useAuth();
  const loggedTarget = user ? '/dashboard' : '/login';
  const ctaTarget = user ? '/dashboard' : '/login?mode=register';

  return (
    <div className="land-shell">
      <header className="nav">
        <div className="nav-inner">
          <Link href="/" className="brand" aria-label="Garden Care Flow">
            <span className="brand-mark" aria-hidden>🌱</span>
            <span>Garden Care Flow</span>
          </Link>

          <nav className="nav-links" aria-label="Primary">
            <a href="#features">{t.nav.features}</a>
            <a href="#how">{t.nav.how}</a>
            <a href="#testimonials">{t.nav.testimonials}</a>
          </nav>

          <div className="nav-actions">
            <LanguageToggle />
            <ThemeToggle />
            <Link href={loggedTarget} className="icon-btn" style={{ whiteSpace: 'nowrap' }}>
              {user ? '→' : ''} {t.nav.login}
            </Link>
            <Link href={ctaTarget} className="btn" style={{ whiteSpace: 'nowrap' }}>
              {t.nav.signup}
            </Link>
          </div>
        </div>
      </header>

      {/* HERO */}
      <section className="hero">
        <div>
          <span className="eyebrow">{t.hero.badge}</span>
          <h1>
            {t.hero.title1}{' '}
            <span className="gradient">{t.hero.titleHighlight}</span>
            {t.hero.title2}
          </h1>
          <p className="lead">{t.hero.subtitle}</p>
          <div className="cta-row">
            <Link href={ctaTarget} className="btn lg">{t.hero.ctaPrimary}</Link>
            <a href="#how" className="btn secondary lg">{t.hero.ctaSecondary}</a>
          </div>
          <div className="stats">
            <div className="stat"><strong>12k+</strong><span>{t.hero.stats.plants}</span></div>
            <div className="stat"><strong>80k+</strong><span>{t.hero.stats.reminders}</span></div>
            <div className="stat"><strong>60+</strong><span>{t.hero.stats.species}</span></div>
          </div>
        </div>

        <div className="hero-art" aria-hidden>
          {t.hero.mockPlants.map((p) => (
            <MockCard key={p.name} emoji={p.emoji} name={p.name} meta={p.meta} tone={p.tone} />
          ))}
        </div>
      </section>

      {/* FEATURES */}
      <section className="section" id="features">
        <div className="section-head">
          <span className="eyebrow">{t.features.eyebrow}</span>
          <h2>{t.features.title}</h2>
          <p>{t.features.subtitle}</p>
        </div>
        <div className="grid-4">
          {t.features.items.map((f) => (
            <div className="feature" key={f.title}>
              <div className="feature-icon" aria-hidden>{f.icon}</div>
              <h3>{f.title}</h3>
              <p>{f.body}</p>
            </div>
          ))}
        </div>
      </section>

      {/* HOW IT WORKS */}
      <section className="section" id="how">
        <div className="section-head">
          <span className="eyebrow">{t.how.eyebrow}</span>
          <h2>{t.how.title}</h2>
          <p>{t.how.subtitle}</p>
        </div>
        <div className="grid-3">
          {t.how.steps.map((s, i) => (
            <div className="step" key={s.title}>
              <div className="step-num">{i + 1}</div>
              <h3 style={{ margin: 0, fontSize: 17, fontWeight: 700 }}>{s.title}</h3>
              <p style={{ color: 'var(--text-muted)', marginTop: 6, lineHeight: 1.55 }}>{s.body}</p>
            </div>
          ))}
        </div>
      </section>

      {/* TESTIMONIALS */}
      <section className="section" id="testimonials">
        <div className="section-head">
          <span className="eyebrow">{t.testimonials.eyebrow}</span>
          <h2>{t.testimonials.title}</h2>
          <p>{t.testimonials.subtitle}</p>
        </div>
        <div className="grid-3">
          {t.testimonials.items.map((tm) => (
            <article className="testimonial" key={tm.name}>
              <div className="stars" aria-label="5 de 5">★★★★★</div>
              <blockquote>“{tm.body}”</blockquote>
              <div className="testimonial-author">
                <div className="avatar" aria-hidden>{initials(tm.name)}</div>
                <div>
                  <div className="author-name">{tm.name}</div>
                  <div className="author-role">{tm.role}</div>
                </div>
              </div>
            </article>
          ))}
        </div>
      </section>

      {/* CTA */}
      <section className="section" style={{ paddingTop: 0 }}>
        <div className="cta-section">
          <h2>{t.cta.title}</h2>
          <p>{t.cta.body}</p>
          <Link href={ctaTarget} className="btn lg">{t.cta.button}</Link>
        </div>
      </section>

      {/* FOOTER */}
      <footer className="footer">
        <div className="footer-inner">
          <div>
            <div className="brand" style={{ marginBottom: 8 }}>
              <span className="brand-mark" aria-hidden>🌱</span>
              <span>Garden Care Flow</span>
            </div>
            <p style={{ color: 'var(--text-muted)', margin: 0, lineHeight: 1.55 }}>{t.footer.tagline}</p>
          </div>
          <div>
            <h4>{t.footer.sections.product}</h4>
            <ul>
              <li><a href="#features">{t.footer.links.features}</a></li>
              <li><a href="#how">{t.footer.links.how}</a></li>
              <li><a href="#testimonials">{t.footer.links.testimonials}</a></li>
            </ul>
          </div>
          <div>
            <h4>{t.footer.sections.resources}</h4>
            <ul>
              <li><Link href="/login">{t.nav.login}</Link></li>
              <li><a href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noopener noreferrer">{t.footer.links.api}</a></li>
              <li><a href="https://github.com/tiagocomputer/garden-care-flow" target="_blank" rel="noopener noreferrer">{t.footer.links.github}</a></li>
            </ul>
          </div>
          <div>
            <h4>{t.preferences.theme} & {t.preferences.language}</h4>
            <div style={{ display: 'flex', gap: 8 }}>
              <ThemeToggle />
              <LanguageToggle />
            </div>
          </div>
        </div>
        <div className="footer-bottom">
          <span>© {new Date().getFullYear()} Garden Care Flow. {t.footer.rights}</span>
          <span>Made with 🌱</span>
        </div>
      </footer>
    </div>
  );
}

function MockCard({
  emoji,
  name,
  meta,
  tone,
}: {
  emoji: string;
  name: string;
  meta: string;
  tone: 'ok' | 'warn' | 'info';
}) {
  return (
    <div className="mock-card">
      <div className="mock-leaf" aria-hidden>{emoji}</div>
      <div>
        <div className="mock-name">{name}</div>
        <div className="mock-meta">{meta}</div>
      </div>
      <div className="mock-spacer" />
      <span className={`badge ${tone}`}>💧</span>
    </div>
  );
}

function initials(name: string): string {
  return name
    .split(/\s+/)
    .map((p) => p[0])
    .filter(Boolean)
    .slice(0, 2)
    .join('')
    .toUpperCase();
}
