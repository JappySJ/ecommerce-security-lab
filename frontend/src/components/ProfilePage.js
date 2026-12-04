
import React, { useCallback, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import AuthService from '../services/auth.service';

const ProfilePage = ({ currentUser, onLogout }) => {
    const navigate = useNavigate();

    useEffect(() => {
        if (!currentUser) {
            navigate('/login');
        }
    }, [currentUser, navigate]);

    const handleDeleteAccount = useCallback(async () => {
        if (!window.confirm('Are you sure you want to delete your account?')) {
            return;
        }

        try {
            const response = await AuthService.deleteUser(currentUser.username);

            if (response.status === 200) {
                onLogout();
                navigate('/login');
            }
        } catch (error) {
            console.error('Error deleting account:', error);
            alert('Unable to delete account. Please try again.');
        }
    }, [currentUser, navigate, onLogout]);

    return (
        <div className="profile-container">
            {currentUser && (
                <div className="profile-card">
                    <h1>Your Profile</h1>
                    <p>Welcome back, <strong>{currentUser.username}</strong>.</p>

                    <button
                        className="delete-btn"
                        onClick={handleDeleteAccount}
                    >
                        Delete My Account
                    </button>
                </div>
            )}
        </div>
    );
};

export default ProfilePage;
