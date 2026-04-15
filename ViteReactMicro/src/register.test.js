import '@testing-library/jest-dom';

import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Register from './Register';

/* ================= MOCKS ================= */

// ✅ mock navigation
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  Link: ({ children }) => <span>{children}</span>,
}));

// ✅ mock API services
const mockRegisterApi = jest.fn();
const mockGetPublicWardsApi = jest.fn();
jest.mock('../../api/services', () => ({
  registerApi: (...args) => mockRegisterApi(...args),
  getPublicWardsApi: () => mockGetPublicWardsApi(),
}));

// ✅ mock toast
jest.mock('react-toastify', () => ({
  toast: {
    error: jest.fn(),
    success: jest.fn(),
  },
}));

/* ================= HELPER ================= */

const setup = async () => {
  mockGetPublicWardsApi.mockResolvedValueOnce({
    data: {
      data: [
        { id: 1, name: 'Ward 1' },
        { id: 2, name: 'Ward 2' },
      ],
    },
  });

  render(
    <MemoryRouter>
      <Register />
    </MemoryRouter>
  );

  // wait for wards to load
  await waitFor(() => {
    expect(screen.getByText(/Ward 1/i)).toBeInTheDocument();
  });
};

/* ================= TESTS ================= */

describe('Register Page', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders registration form', async () => {
    await setup();

    expect(screen.getByText(/Citizen Registration/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/Enter full name/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/example@gmail.com/i)).toBeInTheDocument();
    expect(
      screen.getByPlaceholderText(/Min 8 chars with upper/i)
    ).toBeInTheDocument();
    expect(screen.getByText(/Ward 1/i)).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: /register/i })
    ).toBeInTheDocument();
  });

  test('shows validation errors on empty submit', async () => {
    await setup();

    fireEvent.click(
      screen.getByRole('button', { name: /register/i })
    );

    await waitFor(() => {
      expect(screen.getByText(/Name is required/i)).toBeInTheDocument();
      expect(screen.getByText(/Email is required/i)).toBeInTheDocument();
      expect(screen.getByText(/Password is required/i)).toBeInTheDocument();
      expect(screen.getByText(/Please select your ward/i)).toBeInTheDocument();
    });
  });

  test('successful registration submits data and navigates to login', async () => {
    mockRegisterApi.mockResolvedValueOnce({});

    await setup();

    fireEvent.change(
      screen.getByPlaceholderText(/Enter full name/i),
      { target: { value: 'Test User' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/example@gmail.com/i),
      { target: { value: 'testuser@gmail.com' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/Min 8 chars with upper/i),
      { target: { value: 'Password@1' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/10-digit mobile number/i),
      { target: { value: '9876543210' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/Enter your full address/i),
      { target: { value: '123 Sample Street, Chennai' } }
    );

    fireEvent.change(
      screen.getByRole('combobox'),
      { target: { value: '1' } }
    );

    fireEvent.click(
      screen.getByRole('button', { name: /register/i })
    );

    await waitFor(() => {
      expect(mockRegisterApi).toHaveBeenCalled();
      expect(mockNavigate).toHaveBeenCalledWith('/login');
    });
  });

  test('shows error toast on API failure', async () => {
    mockRegisterApi.mockRejectedValueOnce({
      response: { data: { message: 'Email already exists' } },
    });

    await setup();

    fireEvent.change(
      screen.getByPlaceholderText(/Enter full name/i),
      { target: { value: 'Test User' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/example@gmail.com/i),
      { target: { value: 'testuser@gmail.com' } }
    );

    fireEvent.change(
      screen.getByPlaceholderText(/Min 8 chars with upper/i),
      { target: { value: 'Password@1' } }
    );

    fireEvent.change(
      screen.getByRole('combobox'),
      { target: { value: '1' } }
    );

    fireEvent.click(
      screen.getByRole('button', { name: /register/i })
    );

    await waitFor(() => {
      const { toast } = require('react-toastify');
      expect(toast.error).toHaveBeenCalledWith('Email already exists');
    });
  });
});