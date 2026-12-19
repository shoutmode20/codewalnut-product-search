import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import { vi, describe, it, expect, beforeEach, afterEach } from 'vitest';
import App from './App.jsx';

describe('App', () => {
  beforeEach(() => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
  });

  afterEach(() => {
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it('renders search results with USD formatting and pagination', async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        items: [
          { id: 'FIX-001', name: 'Alpha Drill', category: 'TOOLS', priceCents: 10000 },
        ],
        page: 0,
        size: 20,
        total: 1,
        totalPages: 1,
      }),
    });

    render(<App />);

    await waitFor(() => {
      expect(screen.getByText('Alpha Drill')).toBeInTheDocument();
    });
    expect(screen.getByText('$100.00')).toBeInTheDocument();
    expect(screen.getByText('1 matching product')).toBeInTheDocument();
  });

  it('debounces rapid typing and ignores stale responses', async () => {
    let resolveFirst;
    const firstPromise = new Promise((res) => {
      resolveFirst = res;
    });

    global.fetch = vi
      .fn()
      .mockResolvedValueOnce({
        ok: true,
        json: async () => ({ items: [], page: 0, size: 20, total: 0, totalPages: 0 }),
      })
      .mockImplementationOnce(() => firstPromise)
      .mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          items: [{ id: 'FIX-005', name: 'A+B Adapter', category: 'ELECTRONICS', priceCents: 2499 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        }),
      });

    render(<App />);
    await waitFor(() => expect(global.fetch).toHaveBeenCalledTimes(1));

    const input = screen.getByLabelText('Product name prefix');
    fireEvent.change(input, { target: { value: 'a' } });
    fireEvent.change(input, { target: { value: 'al' } });
    fireEvent.change(input, { target: { value: 'alpha' } });

    // Not called again before 300ms debounce
    expect(global.fetch).toHaveBeenCalledTimes(1);

    await act(async () => {
      vi.advanceTimersByTime(300);
    });
    expect(global.fetch).toHaveBeenCalledTimes(2);

    // Trigger a newer query before the first resolves
    fireEvent.change(input, { target: { value: 'A+B' } });
    await act(async () => {
      vi.advanceTimersByTime(300);
    });
    expect(global.fetch).toHaveBeenCalledTimes(3);

    await waitFor(() => {
      expect(screen.getByText('A+B Adapter')).toBeInTheDocument();
    });

    // Resolve the stale request; UI must still show A+B Adapter
    await act(async () => {
      resolveFirst({
        ok: true,
        json: async () => ({
          items: [{ id: 'FIX-001', name: 'Alpha Drill', category: 'TOOLS', priceCents: 10000 }],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        }),
      });
    });

    expect(screen.getByText('A+B Adapter')).toBeInTheDocument();
    expect(screen.queryByText('Alpha Drill')).not.toBeInTheDocument();
  });

  it('displays error message when API returns 400', async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: false,
      status: 400,
      json: async () => ({ message: "Parameter 'category' is invalid." }),
    });

    render(<App />);

    await waitFor(() => {
      expect(screen.getByRole('alert')).toHaveTextContent("Parameter 'category' is invalid.");
    });
  });
});

