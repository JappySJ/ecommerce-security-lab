import { render, screen } from '@testing-library/react';
import App from './App';

jest.mock('./services/auth.service', () => ({ account: () => Promise.reject(new Error('signed out')) }));
jest.mock('./services/shop.service', () => ({
    categories: () => Promise.resolve({ data: [] }),
    products: () => Promise.resolve({ data: { items: [], totalItems: 0, totalPages: 0, page: 0, size: 12 } }),
}));

test('renders the storefront and catalogue controls', async () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: /good things for every day/i })).toBeInTheDocument();
    expect(screen.getByRole('searchbox', { name: /search products/i })).toBeInTheDocument();
    expect(await screen.findByText(/no items match those filters/i)).toBeInTheDocument();
});
