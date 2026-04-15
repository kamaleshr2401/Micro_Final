import '@testing-library/jest-dom'; // ✅ fixes toBeInTheDocument

import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Login from './Login';

/* ================= MOCKS ================= */

// ✅ mock navigate ONCE
const mockNavigate = jest.fn();

jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  Link: ({ children }) => <span>{children}</span>,
}));

// ✅ mock AuthContext
const mockLogin = jest.fn();
jest.mock('../../context/AuthContext', () => ({
  useAuth: () => ({
    login: mockLogin,
  }),
}));

// ✅ mock API
const mockLoginApi = jest.fn();
jest.mock('../../api/services', () => ({
  loginApi: (...args) => mockLoginApi(...args),
}));

// ✅ mock jwtDecode
const mockJwtDecode = jest.fn();
jest.mock('jwt-decode', () => ({
  jwtDecode: (...args) => mockJwtDecode(...args),
}));

// ✅ mock toast
jest.mock('react-toastify', () => ({
  toast: {
    error: jest.fn(),
  },
}));

/* ================= HELPER ================= */

const setup = () =>
  render(
    <MemoryRouter>
      <Login />
    </MemoryRouter>
  );

/* ================= TESTS ================= */

describe('Login Page', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders login UI', () => {
    setup();

    expect(screen.getByText(/Urban Issue Tracker/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/example@gmail.com/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/Enter your password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
  });

  test('shows validation errors on empty submit', async () => {
    setup();

    fireEvent.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(screen.getByText(/Email is required/i)).toBeInTheDocument();
      expect(screen.getByText(/Password is required/i)).toBeInTheDocument();
    });
  });

  test('successful login navigates to citizen dashboard', async () => {
    mockLoginApi.mockResolvedValueOnce({
      data: {
        data: {
          token: 'fake.jwt.token',
          mustChangePassword: false,
        },
      },
    });

    mockJwtDecode.mockReturnValue({ role: 'CITIZEN' });

    setup();

    fireEvent.change(screen.getByPlaceholderText(/example@gmail.com/i), {
      target: { value: 'user@gmail.com' },
    });

    fireEvent.change(screen.getByPlaceholderText(/Enter your password/i), {
      target: { value: 'password123' },
    });

    fireEvent.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(mockLoginApi).toHaveBeenCalled();
      expect(mockLogin).toHaveBeenCalledWith('fake.jwt.token');
      expect(mockNavigate).toHaveBeenCalledWith(
        '/citizen/dashboard',
        { replace: true }
      );
    });
  });

  test('redirects to change-password when required', async () => {
    mockLoginApi.mockResolvedValueOnce({
      data: {
        data: {
          token: 'fake.jwt.token',
          mustChangePassword: true,
        },
      },
    });

    mockJwtDecode.mockReturnValue({ role: 'CITIZEN' });

    setup();

    fireEvent.change(screen.getByPlaceholderText(/example@gmail.com/i), {
      target: { value: 'user@gmail.com' },
    });

    fireEvent.change(screen.getByPlaceholderText(/Enter your password/i), {
      target: { value: 'password123' },
    });

    fireEvent.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(mockNavigate).toHaveBeenCalledWith(
        '/change-password',
        { replace: true }
      );
    });
  });
});