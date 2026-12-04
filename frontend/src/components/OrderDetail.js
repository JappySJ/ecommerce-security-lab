import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import shop from '../services/shop.service';
export default function OrderDetail() {
    const { id } = useParams(); const [order, setOrder] = useState(null); const [error, setError] = useState('');
    useEffect(() => { shop.order(id).then((response) => setOrder(response.data)).catch(() => setError('That order could not be found.')); }, [id]);
    if (error) return <main className="shop-page"><p className="shop-notice" role="alert">{error}</p><Link to="/orders">Back to your orders</Link></main>;
    if (!order) return <main className="shop-page" role="status">Loading order…</main>;
    return <main className="shop-page"><Link to="/orders" className="back-link">← Order history</Link><span className="eyebrow">ORDER DETAILS</span><h1>Order #{order.id}</h1><p className="muted">{new Date(order.createdAt).toLocaleString()} · {order.status}</p><section className="order-detail-list">{order.items.map((item) => <article className="cart-row" key={item.productId}><div><strong>{item.productName}</strong><p>{item.quantity} × ${Number(item.unitPrice).toFixed(2)}</p></div><strong>${(Number(item.unitPrice) * item.quantity).toFixed(2)}</strong></article>)}</section><div className="cart-total"><strong>Order total</strong><strong>${Number(order.total).toFixed(2)}</strong></div><p className="muted">This is a mock order. No payment was collected.</p></main>;
}
