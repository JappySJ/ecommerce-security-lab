import './App.css';
import React, { useEffect, useState } from 'react';
import { BrowserRouter as Router, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import LoginForm from './components/LoginForm';
import NavigationBar from './components/NavigationBar';
import ProfilePage from './components/ProfilePage';
import RegisterForm from './components/RegisterForm';
import AuthService from './services/auth.service';
import ProductCatalogue from './components/ProductCatalogue';
import ProductDetails from './components/ProductDetails';
import CartPage from './components/CartPage';
import CheckoutPage from './components/CheckoutPage';
import OrderHistory from './components/OrderHistory';
import AdminProducts from './components/AdminProducts';
import AdminDashboard from './components/AdminDashboard';
import OrderDetail from './components/OrderDetail';

function RequireAuth({ isLoggedIn, loading, children }) {
    const location = useLocation();
    if (loading) return <main className="shop-page">Restoring your session…</main>;
    return isLoggedIn ? children : <Navigate to="/login" replace state={{ from: location }} />;
}

function App() {
    const [isLoggedIn, setIsLoggedIn] = useState(false);
    const [currentUser, setCurrentUser] = useState(null);
    const [authLoading, setAuthLoading] = useState(true);

    useEffect(() => {
        AuthService.account()
            .then((response) => {
                setIsLoggedIn(true);
                setCurrentUser(response.data);
            })
            .catch(() => {
                setIsLoggedIn(false);
                setCurrentUser(null);
            }).finally(() => setAuthLoading(false));
    }, []);

    const handleLogin = (user) => {
        setIsLoggedIn(true);
        setCurrentUser(user);
    };

    const handleLogout = () => {
        setIsLoggedIn(false);
        setCurrentUser(null);
    };

    return (
        <Router>
            <div>
                <NavigationBar isLoggedIn={isLoggedIn} currentUser={currentUser} onLogout={handleLogout} />
                <Routes>
                    <Route path="/" element={<ProductCatalogue isLoggedIn={isLoggedIn} />} />
                    <Route path="/register" element={<RegisterForm />} />
                    <Route path="/login" element={<LoginForm onLogin={handleLogin} />} />
                    {/* Update the line below */}
                    <Route path="/profile" element={<ProfilePage currentUser={currentUser} onLogout={handleLogout} />} />
                    <Route path="/products/:id" element={<ProductDetails isLoggedIn={isLoggedIn} />} />
                    <Route path="/cart" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}><CartPage /></RequireAuth>} />
                    <Route path="/checkout" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}><CheckoutPage /></RequireAuth>} />
                    <Route path="/orders" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}><OrderHistory /></RequireAuth>} />
                    <Route path="/orders/:id" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}><OrderDetail /></RequireAuth>} />
                    <Route path="/admin" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}>{currentUser?.role === 'ADMIN' ? <AdminDashboard /> : <ProductCatalogue isLoggedIn={isLoggedIn} />}</RequireAuth>} />
                    <Route path="/admin/products" element={<RequireAuth isLoggedIn={isLoggedIn} loading={authLoading}>{currentUser?.role === 'ADMIN' ? <AdminProducts /> : <ProductCatalogue isLoggedIn={isLoggedIn} />}</RequireAuth>} />
                </Routes>
            </div>
        </Router>
    );
}

export default App;
