
import React from 'react';
import { Link } from 'react-router-dom';

const HomePage = () => {
    return (
        <div className="home-container">
            <div style={{
                display: 'inline-block',
                padding: '8px 16px',
                borderRadius: '30px',
                background: 'rgba(99,102,241,0.12)',
                border: '1px solid rgba(129,140,248,0.25)',
                color: '#a5a5ff',
                fontSize: '12px',
                fontWeight: '600',
                marginBottom: '28px'
            }}>
                SIMPLE. SECURE. YOURS.
            </div>

            <h1>
                Your account,<br />
                <span style={{
                    background: 'linear-gradient(90deg, #818cf8, #c084fc)',
                    WebkitBackgroundClip: 'text',
                    WebkitTextFillColor: 'transparent'
                }}>
                    your space.
                </span>
            </h1>

            <p>
                A simple and secure way to manage your account.
                <br />
                Sign in or create an account to get started.
            </p>

            <div style={{
                display: 'flex',
                justifyContent: 'center',
                gap: '14px',
                marginTop: '35px',
                flexWrap: 'wrap'
            }}>
                <Link to="/register" className="primary-btn" style={{
                    width: 'auto',
                    padding: '14px 28px'
                }}>
                    Get Started →
                </Link>

                <Link to="/login" style={{
                    padding: '14px 28px',
                    border: '1px solid #39445c',
                    borderRadius: '10px',
                    color: '#e2e8f0',
                    fontSize: '14px',
                    fontWeight: '600'
                }}>
                    Sign In
                </Link>
            </div>
        </div>
    );
};

export default HomePage;
