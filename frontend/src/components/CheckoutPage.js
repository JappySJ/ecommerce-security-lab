import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import shop from '../services/shop.service';
export default function CheckoutPage() {
    const [cart, setCart] = useState({ items: [], total: 0 }); const [error, setError] = useState(''); const navigate = useNavigate();
    useEffect(() => { shop.cart().then((r) => setCart(r.data)).catch(() => setError('Your cart is empty.')); }, []);
    const placeOrder = async () => { let key = sessionStorage.getItem('checkoutToken'); if (!key) { key = window.crypto.randomUUID(); sessionStorage.setItem('checkoutToken', key); }
        try { await shop.checkout(key); sessionStorage.removeItem('checkoutToken'); navigate('/orders'); } catch { setError('Checkout could not be completed. Please review your cart and retry.'); }
    };
    return <main className="shop-page"><span className="eyebrow">MOCK CHECKOUT</span><h1>Review your order</h1>{error && <p className="shop-notice">{error}</p>}
        {cart.items.map((i) => <p key={i.productId}>{i.quantity} × {i.name} <strong>${Number(i.subtotal).toFixed(2)}</strong></p>)}<div className="cart-total"><strong>Total</strong><strong>${Number(cart.total).toFixed(2)}</strong></div>
        <p className="muted">No payment will be collected in this demo.</p><button className="shop-button" disabled={!cart.items.length} onClick={placeOrder}>Place demo order</button> <Link to="/cart">Back to cart</Link></main>;
}
