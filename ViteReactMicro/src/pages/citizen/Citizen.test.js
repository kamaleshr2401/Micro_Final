import React from 'react';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import CitizenDashboard from './CitizenDashboard';
import { getMyIssuesApi } from '../../api/services';

/* ──────────────────── Mocks ──────────────────── */

jest.mock('../../components/Navbar', () => () => (
  <div data-testid="navbar">Navbar</div>
));

jest.mock('../../components/Sidebar', () => () => (
  <div data-testid="sidebar">Sidebar</div>
));

jest.mock('../../api/services', () => ({
  getMyIssuesApi: jest.fn(),
}));

/* ─────────────────── Helper ─────────────────── */

const renderComponent = async () => {
  render(
    <BrowserRouter>
      <CitizenDashboard />
    </BrowserRouter>
  );

  // ✅ Ensures useEffect + state updates finish (removes act warning)
  await screen.findByText(/My Issue Dashboard/i);
};

/* ───────────────── Test Data ────────────────── */

const mockIssues = [
  {
    id: 1,
    title: 'Water Leakage',
    categoryName: 'Water',
    status: 'REPORTED',
    createdAt: '2024-01-10',
  },
  {
    id: 2,
    title: 'Street Light Issue',
    categoryName: 'Electricity',
    status: 'IN_PROGRESS',
    createdAt: '2024-01-12',
  },
  {
    id: 3,
    title: 'Garbage Not Collected',
    categoryName: 'Sanitation',
    status: 'RESOLVED',
    createdAt: '2024-01-15',
  },
];

/* ─────────────────── Tests ─────────────────── */

describe('CitizenDashboard', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders Navbar, Sidebar and page title', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: [] } });

    await renderComponent();

    expect(screen.getByTestId('navbar')).toBeInTheDocument();
    expect(screen.getByTestId('sidebar')).toBeInTheDocument();
    expect(screen.getByText(/My Issue Dashboard/i)).toBeInTheDocument();
  });

  test('displays KPI counts correctly', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: mockIssues } });

    await renderComponent();

    const total = screen.getByText('Total Issues').closest('div');
    const reported = screen.getByText('Reported').closest('div');
    const inProgress = screen.getByText('In Progress').closest('div');
    const resolved = screen.getByText('Resolved').closest('div');

    expect(total).toHaveTextContent('3');
    expect(reported).toHaveTextContent('1');
    expect(inProgress).toHaveTextContent('1');
    expect(resolved).toHaveTextContent('1');
  });

  test('renders issues in table', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: mockIssues } });

    await renderComponent();

    expect(screen.getByText('Water Leakage')).toBeInTheDocument();
    expect(screen.getByText('Street Light Issue')).toBeInTheDocument();
    expect(screen.getByText('Garbage Not Collected')).toBeInTheDocument();
  });

  test('renders correct View links', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: mockIssues } });

    await renderComponent();

    const links = screen.getAllByText('View');
    expect(links[0]).toHaveAttribute('href', '/citizen/issues/1');
    expect(links[1]).toHaveAttribute('href', '/citizen/issues/2');
    expect(links[2]).toHaveAttribute('href', '/citizen/issues/3');
  });

  test('shows empty state when there are no issues', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: [] } });

    await renderComponent();

    expect(
      screen.getByText(/No issues reported yet/i)
    ).toBeInTheDocument();
  });

  test('renders Report New Issue button with correct link', async () => {
    getMyIssuesApi.mockResolvedValueOnce({ data: { data: [] } });

    await renderComponent();

    const button = screen.getByText('+ Report New Issue');
    expect(button).toBeInTheDocument();
    expect(button.closest('a')).toHaveAttribute(
      'href',
      '/citizen/report'
    );
  });
});