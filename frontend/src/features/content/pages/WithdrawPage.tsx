import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router';
import { Container } from '@/components/ui/Container';
import { useSession } from '@/features/auth';
import { PageMeta } from '@/lib/seo/PageMeta';
import { WithdrawalForm } from '../components/WithdrawalForm';

/** "Withdraw from contract", linked from the footer of every page and from each order. */
export function WithdrawPage() {
  const { t } = useTranslation();
  const [params] = useSearchParams();
  const session = useSession();
  const user = session.data?.user;

  return (
    <>
      <PageMeta title={t('withdraw.meta.title')} noIndex />
      <Container className="max-w-2xl py-20 sm:py-28">
        <h1 className="text-headline">{t('withdraw.title')}</h1>
        <p className="mt-6 text-lg leading-relaxed text-ink-soft">{t('withdraw.lead')}</p>
        <div className="mt-10">
          {/* The form starts with what we know, so it waits for the answer (or the failure). */}
          {session.isPending ? (
            <p role="status" className="text-muted">
              {t('common.loading')}
            </p>
          ) : (
            <WithdrawalForm
              defaults={{
                name: user ? `${user.firstName} ${user.lastName}`.trim() : '',
                email: user?.email ?? '',
                orderNumber: params.get('order') ?? '',
                items: '',
              }}
            />
          )}
        </div>
      </Container>
    </>
  );
}
