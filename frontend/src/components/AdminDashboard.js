import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import shop from '../services/shop.service';
export default function AdminDashboard() {
    const [stats, setStats] = useState(null); const [orders, setOrders] = useState([]); const [error, setError] = useState('');
    useEffect(() => { Promise.all([shop.stats(), shop.adminOrders()]).then(([summary, recent]) => { setStats(summary.data); setOrders(recent.data); }).catch(() => setError('Store overview could not be loaded.')); }, []);
    return <main className="shop-page"><header className="catalogue-heading"><div><span className="eyebrow">STORE ADMIN</span><h1>Store overview</h1></div><Link className="shop-button" to="/admin/products">Manage inventory</Link></header>
        {error && <p className="shop-notice" role="alert">{error}</p>}{stats && <section className="stats-grid">{[['Products', stats.products], ['Categories', stats.categories], ['Customers', stats.customers], ['Orders', stats.orders], ['Low stock', stats.lowStockProducts], ['Mock sales', `$${Number(stats.grossSales).toFixed(2)}`]].map(([label, value]) => <article className="stat-card" key={label}><span>{label}</span><strong>{value}</strong></article>)}</section>}
        <header className="catalogue-heading admin-orders-heading"><div><span className="eyebrow">LATEST ACTIVITY</span><h2>Customer orders</h2></div></header>
        {!orders.length && !error ? <p className="empty-state">No orders have been placed yet.</p> : orders.map((order) => <article className="order-card" key={order.id}><header><div><strong>Order #{order.id}</strong><span className="order-customer">{order.customerUsername}</span></div><span>{new Date(order.createdAt).toLocaleDateString()} · {order.status}</span></header><p>{order.items.map((item) => `${item.quantity} × ${item.productName}`).join(' · ')}</p><strong>${Number(order.total).toFixed(2)}</strong></article>)}
    </main>;
}
