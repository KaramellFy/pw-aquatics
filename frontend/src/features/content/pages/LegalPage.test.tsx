import { screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { renderRoutes } from '@/test/render';
import { LegalPage } from './LegalPage';

const routes = [{ path: '/legal/:page', element: <LegalPage /> }];
const operator = {
  name: 'Example Aquatics GmbH',
  representative: 'Erika Example',
  street: 'Example Street 1',
  postalCode: '12345',
  city: 'Example City',
  countryCode: 'DE',
  email: 'shop@example.com',
  phone: '+49 30 123456',
  register: null,
  vatId: 'DE000000000',
};

function stubShopInfo(value: object | null) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async () => Response.json({ shippingPause: null, operator: value })),
  );
}

afterEach(() => vi.unstubAllGlobals());

describe('LegalPage', () => {
  it('shows who runs the shop on the legal notice', async () => {
    stubShopInfo(operator);
    renderRoutes(routes, { path: '/legal/imprint' });

    expect(await screen.findByText('Example Aquatics GmbH')).toBeInTheDocument();
    expect(screen.getByText('Erika Example')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: '+49 30 123456' })).toHaveAttribute('href', 'tel:+4930123456');
    expect(screen.queryByText('Register')).not.toBeInTheDocument();
  });

  it('links the withdrawal function from the right of withdrawal', async () => {
    stubShopInfo(null);
    renderRoutes(routes, { path: '/legal/withdrawal' });

    expect(await screen.findByRole('link', { name: 'Withdraw from contract' })).toHaveAttribute(
      'href',
      '/withdraw',
    );
  });
});
