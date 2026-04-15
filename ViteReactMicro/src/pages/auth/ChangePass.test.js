import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import ChangePassword from './ChangePassword';
import { changePasswordApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { toast } from 'react-toastify';
import { BrowserRouter } from 'react-router-dom';

/* ───────────────────── Mocks ───────────────────── */

// Mock API
jest.mock('../../api/services', () => ({
  changePasswordApi: jest.fn(),
}));

// Mock AuthContext
jest.mock('../../context/AuthContext', () => ({
  useAuth: jest.fn(),
}));

// Mock react-router navigate
const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

// Mock toast
jest.mock('react-toastify', () => ({
  toast: {
    success: jest.fn(),
    error: jest.fn(),
  },
}));

/* ─────────────────── Helper ─────────────────── */

const renderComponent = () =>
  render(
    <BrowserRouter>
      <ChangePassword />
    </BrowserRouter>
  );

/* ─────────────────── Tests ─────────────────── */

describe('ChangePassword', () => {
  const mockLogout = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();

    useAuth.mockReturnValue({
      user: { role: 'CITIZEN' },
      logout: mockLogout,
    });
  });

  test('renders change password form', () => {
    renderComponent();

    expect(screen.getByText(/Change Password/i)).toBeInTheDocument();
    expect(
      screen.getByLabelText(/Current \/ Temporary Password/i)
    ).toBeInTheDocument();
    expect(screen.getByLabelText(/New Password/i)).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: /Update Password/i })
    ).toBeInTheDocument();
  });

  test('submits form and handles success flow', async () => {
    changePasswordApi.mockResolvedValueOnce({});

    renderComponent();

    fireEvent.change(
      screen.getByLabelText(/Current \/ Temporary Password/i),
      { target: { value: 'oldpass123' } }
    );

    fireEvent.change(screen.getByLabelText(/New Password/i), {
      target: { value: 'newpass123' },
    });

    fireEvent.click(
      screen.getByRole('button', { name: /Update Password/i })
    );

    // ✅ API called with correct payload
    expect(changePasswordApi).toHaveBeenCalledWith({
      currentPassword: 'oldpass123',
      newPassword: 'newpass123',
    });

    // ✅ Success flow
    expect(await screen.findByText(/Change Password/i)).toBeInTheDocument();
    expect(toast.success).toHaveBeenCalledWith(
      'Password changed! Please login again.'
    );
    expect(mockLogout).toHaveBeenCalled();
    expect(mockNavigate).toHaveBeenCalledWith('/login');
  });

  test('shows error toast on API failure', async () => {
    changePasswordApi.mockRejectedValueOnce({
      response: {
        data: { message: 'Incorrect current password' },
      },
    });

    renderComponent();

    fireEvent.change(
      screen.getByLabelText(/Current \/ Temporary Password/i),
      { target: { value: 'wrongpass' } }
    );

    fireEvent.change(screen.getByLabelText(/New Password/i), {
      target: { value: 'newpass123' },
    });

    fireEvent.click(
      screen.getByRole('button', { name: /Update Password/i })
    );

    expect(await screen.findByText(/Change Password/i)).toBeInTheDocument();
    expect(toast.error).toHaveBeenCalledWith(
      'Incorrect current password'
    );
    expect(mockLogout).not.toHaveBeenCalled();
    expect(mockNavigate).not.toHaveBeenCalled();
  });
});