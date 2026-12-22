import { useTranslation } from 'react-i18next';
import type { Schemas } from '@/lib/api/types';

/** Who runs the shop, as the law requires it on the legal notice (§ 5 DDG). */
export function OperatorDetails({ operator }: { operator: Schemas['OperatorView'] }) {
  const { t, i18n } = useTranslation();
  const country = new Intl.DisplayNames([i18n.resolvedLanguage ?? 'en'], { type: 'region' }).of(
    operator.countryCode,
  );
  const linkClass = 'text-brand-700 underline underline-offset-4';
  const details = [
    { label: t('legal.operator.representative'), value: operator.representative },
    { label: t('legal.operator.register'), value: operator.register },
    { label: t('legal.operator.vatId'), value: operator.vatId },
  ].filter((detail) => detail.value);

  return (
    <div className="mt-10 space-y-8 text-lg leading-relaxed">
      <address className="not-italic">
        <span className="block font-medium">{operator.name}</span>
        <span className="block">{operator.street}</span>
        <span className="block">
          {operator.postalCode} {operator.city}
        </span>
        <span className="block">{country}</span>
      </address>
      <section>
        <h2 className="font-sans eyebrow text-ink">{t('legal.operator.contact')}</h2>
        <p className="mt-3">
          {t('legal.operator.email')}:{' '}
          <a href={`mailto:${operator.email}`} className={linkClass}>
            {operator.email}
          </a>
        </p>
        <p>
          {t('legal.operator.phone')}:{' '}
          <a href={`tel:${operator.phone.replace(/[^+\d]/g, '')}`} className={linkClass}>
            {operator.phone}
          </a>
        </p>
      </section>
      {details.map(({ label, value }) => (
        <section key={label}>
          <h2 className="font-sans eyebrow text-ink">{label}</h2>
          <p className="mt-3">{value}</p>
        </section>
      ))}
    </div>
  );
}
