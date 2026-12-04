import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import shop from '../services/shop.service';
export default function CartPage() {
    const [cart, setCart] = useState({ items: [], total: 0 }); const [error, setError] = useState(''); const navigate = useNavigate();
    const load = () => shop.cart().then((r) => setCart(r.data)).catch(() => setCart({ items: [], total: 0 }));
    useEffect(() => { load(); }, []);
    const change = async (id, qty) => { try { if (qty < 1) await shop.remove(id); else await shop.update(id, qty); await load(); } catch { setError('Could not update cart.'); } };
    return <main className="shop-page"><span className="eyebrow">YOUR SELECTION</span><h1>Shopping cart</h1>{error && <p className="shop-notice">{error}</p>}
        {!cart.items.length ? <p>Your cart is empty. <Link to="/">Browse products</Link></p> : <><div className="cart-list">{cart.items.map((item) => <article className="cart-row" key={item.productId}><div><h2>{item.name}</h2><p>${Number(item.price).toFixed(2)} each</p></div><input aria-label={`Quantity for ${item.name}`} type="number" min="0" max="99" value={item.quantity} onChange={(e) => change(item.productId, Number(e.target.value))} /><strong>${Number(item.subtotal).toFixed(2)}</strong><button className="text-button" onClick={() => change(item.productId, 0)}>Remove</button></article>)}</div><div className="cart-total"><strong>Total</strong><strong>${Number(cart.total).toFixed(2)}</strong></div><button className="shop-button" onClick={() => navigate('/checkout')}>Continue to checkout</button></>}</main>;
}
