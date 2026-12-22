import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { renderWithProviders } from '@/test/render';
import { WithdrawPage } from './WithdrawPage';

function stubApi(user: object | null, answer: () => Response) {
  const fetchMock = vi.fn(async (input: RequestInfo | URL, _init?: RequestInit) => {
    const url = String(input);
    if (url.endsWith('/auth/csrf')) {
      document.cookie = 'XSRF-TOKEN=test-token; path=/';
      return new Response(null, { status: 204 });
    }
    if (url.endsWith('/auth/me')) return Response.json({ authenticated: Boolean(user), user });
    return answer();
  });
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

const received = () => Response.json({ receivedAt: '2026-12-22T10:15:00Z' }, { status: 202 });
const sent = (fetchMock: ReturnType<typeof stubApi>) =>
  fetchMock.mock.calls.filter(([url]) => String(url).endsWith('/withdrawals'));

afterEach(() => vi.unstubAllGlobals());

describe('WithdrawPage', () => {
  it('sends the statement only after "Confirm withdrawal"', async () => {
    const fetchMock = stubApi(null, received);
    renderWithProviders(<WithdrawPage />);
    const user = userEvent.setup();

    await user.type(await screen.findByLabelText('Your name'), 'Anna Schmidt');
    await user.type(screen.getByLabelText('Email address'), 'anna@example.com');
    await user.type(screen.getByLabelText('Order number'), 'PW-2026-000123');
    await user.click(screen.getByRole('button', { name: 'Continue' }));

    expect(await screen.findByText('Whole order')).toBeInTheDocument();
    expect(sent(fetchMock)).toHaveLength(0);

    await user.click(screen.getByRole('button', { name: 'Confirm withdrawal' }));
    expect(await screen.findByText('We have received your withdrawal')).toHaveFocus();
    expect(screen.getByText(/anna@example\.com/)).toBeInTheDocument();
    expect(JSON.parse((sent(fetchMock)[0]?.[1] as RequestInit).body as string)).toEqual({
      name: 'Anna Schmidt',
      email: 'anna@example.com',
      orderNumber: 'PW-2026-000123',
    });
  });

  it('starts with the order and the signed-in customer', async () => {
    stubApi(
      { email: 'anna@example.com', firstName: 'Anna', lastName: 'Schmidt', role: 'CUSTOMER' },
      received,
    );
    renderWithProviders(<WithdrawPage />, { path: '/withdraw?order=PW-2026-000123' });

    expect(await screen.findByLabelText('Order number')).toHaveValue('PW-2026-000123');
    expect(screen.getByLabelText('Your name')).toHaveValue('Anna Schmidt');
    expect(screen.getByLabelText('Email address')).toHaveValue('anna@example.com');
  });

  it('says what is missing and keeps the statement when sending fails', async () => {
    const fetchMock = stubApi(null, () =>
      Response.json({ code: 'RATE_LIMITED', status: 429 }, { status: 429 }),
    );
    renderWithProviders(<WithdrawPage />, { path: '/withdraw?order=PW-1' });
    const user = userEvent.setup();

    await user.click(await screen.findByRole('button', { name: 'Continue' }));
    expect(await screen.findByText('Please fill in this field.')).toBeInTheDocument();
    expect(sent(fetchMock)).toHaveLength(0);

    await user.type(screen.getByLabelText('Your name'), 'Anna');
    await user.type(screen.getByLabelText('Email address'), 'anna@example.com');
    await user.click(screen.getByRole('button', { name: 'Continue' }));
    await user.click(await screen.findByRole('button', { name: 'Confirm withdrawal' }));
    expect(await screen.findByRole('alert')).toBeInTheDocument();
    expect(screen.getByText('PW-1')).toBeInTheDocument();
  });
});
