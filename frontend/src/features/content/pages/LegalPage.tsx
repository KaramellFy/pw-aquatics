import { useTranslation } from 'react-i18next';
import { useParams } from 'react-router';
import { NotFoundPage } from '@/app/pages/NotFoundPage';
import { Alert } from '@/components/ui/Alert';
import { ButtonLink } from '@/components/ui/Button';
import { Container } from '@/components/ui/Container';
import { PageMeta } from '@/lib/seo/PageMeta';
import { useShopInfo } from '../api/shopInfo';
import { OperatorDetails } from '../components/OperatorDetails';

const LEGAL_PAGES = ['imprint', 'privacy', 'terms', 'withdrawal', 'shipping'] as const;
type LegalPageKey = (typeof LEGAL_PAGES)[number];

function isLegalPage(value: string | undefined): value is LegalPageKey {
  return LEGAL_PAGES.some((page) => page === value);
}

/**
 * Legal page shells. The legal notice shows who runs the shop, from the server's settings
 * (`OPERATOR_*`). The other final texts must be written with legal advice before launch
 * (see docs/ARCHITECTURE.md R6) and will be managed as content.
 */
export function LegalPage() {
  const { t } = useTranslation();
  const { page } = useParams();
  const operator = useShopInfo().data?.operator;

  if (!isLegalPage(page)) return <NotFoundPage />;

  const title = t(`legal.pages.${page}.title`);
  return (
    <>
      <PageMeta title={`${title} – ${t('common.brand')}`} noIndex />
      <Container className="max-w-3xl py-20 sm:py-28">
        <h1 className="text-headline">{title}</h1>
        {page === 'imprint' && operator ? (
          <OperatorDetails operator={operator} />
        ) : (
          <Alert className="mt-10">{t('legal.placeholder')}</Alert>
        )}
        {page === 'withdrawal' && (
          <ButtonLink to="/withdraw" className="mt-8">
            {t('withdraw.link')}
          </ButtonLink>
        )}
      </Container>
    </>
  );
}
