
import React, { useState } from 'react';
import AuthService from '../services/auth.service';
import { useNavigate, Link, useLocation } from 'react-router-dom';

const LoginForm = (props) => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);

    const navigate = useNavigate();
    const location = useLocation();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);

        try {
            const response = await AuthService.login(username, password);

            if (response.status === 200) {
                props.onLogin(response.data);
                navigate(location.state?.from?.pathname || '/profile', { replace: true });
            }
        } catch (error) {
            setError('Invalid username or password');
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <h2>Welcome back.</h2>
                <p className="auth-subtitle">
                    Sign in to continue to your account.
                </p>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label>Username</label>
                        <input
                            type="text"
                            placeholder="Enter your username"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Password</label>
                        <input
                            type="password"
                            placeholder="Enter your password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    {error && (
                        <div className="error-message">{error}</div>
                    )}

                    <button type="submit" className="primary-btn">
                        Sign In
                    </button>
                </form>

                <p className="auth-subtitle" style={{ marginTop: '24px', marginBottom: 0 }}>
                    Don't have an account? <Link to="/register" style={{ color: '#a5a5ff' }}>Create one</Link>
                </p>
            </div>
        </div>
    );
};

export default LoginForm;
