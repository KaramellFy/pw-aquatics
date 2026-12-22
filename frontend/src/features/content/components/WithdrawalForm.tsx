import { zodResolver } from '@hookform/resolvers/zod';
import type { TFunction } from 'i18next';
import { CheckCircle2 } from 'lucide-react';
import { useEffect, useMemo, useRef, useState } from 'react';
import { useForm } from 'react-hook-form';
import { useTranslation } from 'react-i18next';
import { Alert } from '@/components/ui/Alert';
import { Button } from '@/components/ui/Button';
import { TextAreaField, TextField } from '@/components/ui/Field';
import { useApiErrorMessage } from '@/lib/api/useApiErrorMessage';
import { formatInstantDateTime } from '@/lib/format/date';
import { useIntlLocale } from '@/lib/i18n';
import { z } from '@/lib/validation/zod';
import { useSubmitWithdrawal } from '../api/withdrawal';

function withdrawalSchema(t: TFunction) {
  const required = (max: number) =>
    z.string().trim().min(1, t('withdraw.validation.required')).max(max, t('withdraw.validation.tooLong'));
  return z.object({
    name: required(150),
    email: z.email(t('withdraw.validation.emailInvalid')).max(254, t('withdraw.validation.tooLong')),
    orderNumber: required(20),
    items: z.string().trim().max(1000, t('withdraw.validation.tooLong')),
  });
}

export type WithdrawalValues = z.infer<ReturnType<typeof withdrawalSchema>>;

/**
 * The online withdrawal function the law prescribes (§ 356a BGB): a statement with name, order and
 * email address, sent with a separate "Confirm withdrawal" button. It asks for nothing else, and
 * never for a reason. The server accepts every statement and sends the acknowledgement of receipt.
 */
export function WithdrawalForm({ defaults }: { defaults: WithdrawalValues }) {
  const { t, i18n } = useTranslation();
  const locale = useIntlLocale();
  const errorMessage = useApiErrorMessage();
  // Rebuild the schema when the language changes so messages are translated.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const schema = useMemo(() => withdrawalSchema(t), [t, i18n.language]);
  const submit = useSubmitWithdrawal();
  const [statement, setStatement] = useState<WithdrawalValues | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<WithdrawalValues>({ resolver: zodResolver(schema), defaultValues: defaults });

  // Each step replaces the one before it, so the focus moves to its heading.
  const heading = useRef<HTMLHeadingElement>(null);
  const step = submit.isSuccess ? 'done' : statement ? 'review' : 'form';
  useEffect(() => {
    if (step !== 'form') heading.current?.focus();
  }, [step]);

  if (submit.isSuccess && statement) {
    return (
      <div className="rounded-card border border-brand-100 bg-brand-50 p-10 text-center">
        <CheckCircle2 aria-hidden className="mx-auto size-10 text-brand-700" strokeWidth={1.2} />
        <h2 ref={heading} tabIndex={-1} className="mt-6 scroll-mt-32 text-title outline-none">
          {t('withdraw.success.title')}
        </h2>
        <p className="mt-3 text-ink-soft">
          {t('withdraw.success.text', {
            date: formatInstantDateTime(submit.data.receivedAt, locale),
            email: statement.email,
          })}
        </p>
      </div>
    );
  }

  if (statement) {
    const rows = [
      [t('withdraw.form.name'), statement.name],
      [t('withdraw.form.email'), statement.email],
      [t('withdraw.form.orderNumber'), statement.orderNumber],
      [t('withdraw.review.items'), statement.items || t('withdraw.review.wholeOrder')],
    ];
    const send = () => {
      if (submit.isPending) return;
      submit.mutate({ ...statement, items: statement.items || undefined });
    };
    return (
      <div className="space-y-6">
        <h2 ref={heading} tabIndex={-1} className="scroll-mt-32 text-title outline-none">
          {t('withdraw.review.title')}
        </h2>
        {submit.isError && <Alert tone="error">{errorMessage(submit.error)}</Alert>}
        <p>{t('withdraw.review.statement')}</p>
        <dl className="divide-y divide-line border-y border-line">
          {rows.map(([label, value]) => (
            <div key={label} className="py-3 sm:flex sm:gap-6">
              <dt className="shrink-0 text-muted sm:w-44">{label}</dt>
              <dd className="min-w-0 break-words whitespace-pre-line">{value}</dd>
            </div>
          ))}
        </dl>
        <div className="flex flex-col gap-3 sm:flex-row">
          <Button size="lg" aria-busy={submit.isPending || undefined} onClick={send}>
            {submit.isPending ? t('withdraw.review.confirming') : t('withdraw.review.confirm')}
          </Button>
          <Button
            size="lg"
            variant="secondary"
            onClick={() => {
              submit.reset();
              setStatement(null);
            }}
          >
            {t('withdraw.review.back')}
          </Button>
        </div>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit(setStatement)} noValidate className="space-y-6">
      <TextField
        label={t('withdraw.form.name')}
        autoComplete="name"
        error={errors.name?.message}
        {...register('name')}
      />
      <TextField
        label={t('withdraw.form.email')}
        hint={t('withdraw.form.emailHint')}
        type="email"
        autoComplete="email"
        error={errors.email?.message}
        {...register('email')}
      />
      <TextField
        label={t('withdraw.form.orderNumber')}
        hint={t('withdraw.form.orderNumberHint')}
        placeholder="PW-2027-000123"
        error={errors.orderNumber?.message}
        {...register('orderNumber')}
      />
      <TextAreaField
        label={t('withdraw.form.items')}
        hint={t('withdraw.form.itemsHint')}
        rows={3}
        error={errors.items?.message}
        {...register('items')}
      />
      <Button type="submit" size="lg">
        {t('withdraw.form.next')}
      </Button>
    </form>
  );
}
