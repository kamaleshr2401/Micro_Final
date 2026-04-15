import '@testing-library/jest-dom';

import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import AdminDashboard from './AdminDashboard';

/* ================= MOCKS ================= */

// ✅ Mock Navbar
jest.mock('../../components/Navbar', () => () => (
  <div data-testid="navbar">Navbar</div>
));

// ✅ Mock Sidebar
jest.mock('../../components/Sidebar', () => () => (
  <div data-testid="sidebar">Sidebar</div>
));

// ✅ Mock API
const mockGetAllUsersApi = jest.fn();
jest.mock('../../api/services', () => ({
  getAllUsersApi: () => mockGetAllUsersApi(),
}));

/* ================= HELPER ================= */

const setup = () =>
  render(
    <MemoryRouter>
      <AdminDashboard />
    </MemoryRouter>
  );

/* ================= TESTS ================= */

describe('AdminDashboard', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders dashboard layout and stats correctly', async () => {
    mockGetAllUsersApi.mockResolvedValueOnce({
      data: {
        data: [
          { id: 1, role: 'ADMIN' },
          { id: 2, role: 'MUNICIPALITY' },
          { id: 3, role: 'ENGINEER' },
          { id: 4, role: 'ENGINEER' },
          { id: 5, role: 'CITIZEN' },
          { id: 6, role: 'CITIZEN' },
          { id: 7, role: 'CITIZEN' },
        ],
      },
    });

    setup();

    // ✅ wait for API data
    await waitFor(() => {
      expect(screen.getByText(/Admin Dashboard/i)).toBeInTheDocument();
    });

    // ✅ layout components
    expect(screen.getByTestId('navbar')).toBeInTheDocument();
    expect(screen.getByTestId('sidebar')).toBeInTheDocument();

    // ✅ statistics labels
    expect(screen.getByText('Total Users')).toBeInTheDocument();
    expect(screen.getByText('Municipality')).toBeInTheDocument();
    expect(screen.getByText('Engineers')).toBeInTheDocument();
    expect(screen.getByText('Citizens')).toBeInTheDocument();

    // ✅ statistics values
    expect(screen.getByText('7')).toBeInTheDocument(); // Total
    expect(screen.getByText('1')).toBeInTheDocument(); // Municipality
    expect(screen.getByText('2')).toBeInTheDocument(); // Engineers
    expect(screen.getByText('3')).toBeInTheDocument(); // Citizens
  });

  test('handles empty API response gracefully', async () => {
    mockGetAllUsersApi.mockResolvedValueOnce({
      data: { data: [] },
    });

    setup();

    await waitFor(() => {
      expect(screen.getByText(/Admin Dashboard/i)).toBeInTheDocument();
    });

    // ✅ all counts should be 0
    const zeros = screen.getAllByText('0');
    expect(zeros.length).toBeGreaterThanOrEqual(3);
  });
});