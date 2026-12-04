
import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthService from '../services/auth.service';

const NavigationBar = ({ isLoggedIn, currentUser, onLogout }) => {
    const navigate = useNavigate();

    const handleLogoutClick = async (e) => {
        e.preventDefault();
        try {
            await AuthService.logout();
        } finally {
            onLogout();
            navigate('/login');
        }
    };

    return (
        <nav>
            <Link to="/">EVERYDAY</Link>
            <Link to="/">Shop</Link>

            {!isLoggedIn && <Link to="/register">Register</Link>}
            {!isLoggedIn && <Link to="/login">Login</Link>}

            {isLoggedIn && <Link to="/cart">Cart</Link>}
            {isLoggedIn && <Link to="/orders">Orders</Link>}
            {currentUser?.role === 'ADMIN' && <Link to="/admin">Store admin</Link>}
            {isLoggedIn && <Link to="/profile">Profile</Link>}

            {isLoggedIn && (
                <a href="/logout" onClick={handleLogoutClick}>
                    Logout
                </a>
            )}
        </nav>
    );
};

export default NavigationBar;
