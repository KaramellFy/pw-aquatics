import { useMutation } from '@tanstack/react-query';
import { api } from '@/lib/api/client';
import type { Schemas } from '@/lib/api/types';

export type WithdrawalRequest = Schemas['WithdrawalRequest'];

/** Declares the withdrawal from a contract (docs/API.md §2.8); works without signing in. */
export function useSubmitWithdrawal() {
  return useMutation({
    mutationFn: (request: WithdrawalRequest) =>
      api.post<Schemas['WithdrawalReceiptView']>('/withdrawals', request),
  });
}
