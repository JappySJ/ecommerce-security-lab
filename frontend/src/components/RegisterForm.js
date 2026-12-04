
import React, { useState } from 'react';
import AuthService from '../services/auth.service';
import { useNavigate, Link } from 'react-router-dom';

const RegisterForm = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);

    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);

        try {
            const response = await AuthService.register(username, password);

            if (response.status === 201) {
                navigate('/login');
            }
        } catch (error) {
            const status = error.response?.status;
            const validationErrors = error.response?.data?.validationErrors || {};
            if (status === 409) {
                setError('Username already exists');
            } else if (validationErrors.password && password.length < 8) {
                setError('Password must be at least 8 characters long.');
            } else if (validationErrors.password && password.length > 100) {
                setError('Password must be no longer than 100 characters.');
            } else if (validationErrors.username) {
                setError('Username must be between 3 and 50 characters long.');
            } else if (Object.keys(validationErrors).length > 0) {
                setError('Please check your details and try again.');
            } else if (!error.response) {
                setError('Registration service is unavailable. Please try again.');
            } else {
                setError('Registration failed. Please try again.');
            }
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <h2>Create account.</h2>
                <p className="auth-subtitle">
                    Get started by creating your account.
                </p>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label>Username</label>
                        <input
                            type="text"
                            placeholder="Choose a username"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Password</label>
                        <input
                            type="password"
                            placeholder="Create a password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    {error && (
                        <div className="error-message" role="alert">{error}</div>
                    )}

                    <button type="submit" className="primary-btn">
                        Create Account
                    </button>
                </form>

                <p className="auth-subtitle" style={{ marginTop: '24px', marginBottom: 0 }}>
                    Already registered? <Link to="/login" style={{ color: '#a5a5ff' }}>Sign in</Link>
                </p>
            </div>
        </div>
    );
};

export default RegisterForm;
