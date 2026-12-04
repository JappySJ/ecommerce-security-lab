import React from 'react';
import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import AuthService from '../services/auth.service';
import RegisterForm from './RegisterForm';

jest.mock('../services/auth.service', () => ({ __esModule: true, default: { register: jest.fn() } }));

function renderRegister() {
    return render(<MemoryRouter initialEntries={['/register']}><Routes>
        <Route path="/register" element={<RegisterForm />} />
        <Route path="/login" element={<div>Login page</div>} />
    </Routes></MemoryRouter>);
}

async function submitForm() {
    await act(async () => {
        fireEvent.click(screen.getByRole('button', { name: 'Create Account' }));
    });
}

function fillForm(username, password) {
    act(() => {
        fireEvent.change(screen.getByPlaceholderText('Choose a username'), { target: { value: username } });
        fireEvent.change(screen.getByPlaceholderText('Create a password'), { target: { value: password } });
    });
}

test('shows the password length validation message for a short password', async () => {
    AuthService.register.mockRejectedValue({
        response: { status: 400, data: { validationErrors: { password: 'Password must be at least 8 characters long.' } } },
    });
    renderRegister();
    fillForm('newcustomer', 'short7');
    await submitForm();
    expect(await screen.findByRole('alert')).toHaveTextContent('Password must be at least 8 characters long.');
    expect(screen.queryByText('Username already exists')).not.toBeInTheDocument();
});

test('accepts a valid password and navigates after successful registration', async () => {
    AuthService.register.mockResolvedValue({ status: 201 });
    renderRegister();
    fillForm('newcustomer', 'securePass123');
    await submitForm();
    expect(await screen.findByText('Login page')).toBeInTheDocument();
    expect(AuthService.register).toHaveBeenCalledWith('newcustomer', 'securePass123');
});

test('shows duplicate username only for a backend conflict response', async () => {
    AuthService.register.mockRejectedValue({ response: { status: 409, data: {} } });
    renderRegister();
    fillForm('existinguser', 'securePass123');
    await submitForm();
    expect(await screen.findByRole('alert')).toHaveTextContent('Username already exists');
});

test('shows a username validation message for other bad requests', async () => {
    AuthService.register.mockRejectedValue({ response: { status: 400, data: { validationErrors: { username: 'invalid' } } } });
    renderRegister();
    fillForm('x', 'securePass123');
    await submitForm();
    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Username must be between 3 and 50 characters long.'));
});
