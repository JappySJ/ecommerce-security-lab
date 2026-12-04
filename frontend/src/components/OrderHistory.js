import React, { useEffect, useState } from 'react';
import shop from '../services/shop.service';
import { Link } from 'react-router-dom';
export default function OrderHistory() {
    const [orders, setOrders] = useState([]); const [error, setError] = useState('');
    useEffect(() => { shop.orders().then((r) => setOrders(r.data)).catch(() => setError('Could not load your orders.')); }, []);
    return <main className="shop-page"><span className="eyebrow">YOUR ACCOUNT</span><h1>Order history</h1>{error && <p>{error}</p>}{!orders.length && !error && <p>No orders yet.</p>}
        {orders.map((order) => <article className="order-card" key={order.id}><header><strong>Order #{order.id}</strong><span>{new Date(order.createdAt).toLocaleDateString()} · {order.status}</span></header>{order.items.map((item) => <p key={`${order.id}-${item.productId}`}>{item.quantity} × {item.productName} · ${Number(item.unitPrice).toFixed(2)} each</p>)}<strong>Total: ${Number(order.total).toFixed(2)}</strong><Link className="order-link" to={`/orders/${order.id}`}>View order details →</Link></article>)}</main>;
}
