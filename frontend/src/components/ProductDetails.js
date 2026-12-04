import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import shop from '../services/shop.service';
export default function ProductDetails({ isLoggedIn }) {
    const { id } = useParams(); const [product, setProduct] = useState(null); const [notice, setNotice] = useState('');
    useEffect(() => { shop.product(id).then((r) => setProduct(r.data)).catch(() => setNotice('Product not found.')); }, [id]);
    const add = async () => { try { await shop.add(id); setNotice('Added to your cart.'); } catch { setNotice('Sign in to add this item.'); } };
    if (!product) return <main className="shop-page">{notice || 'Loading item…'}</main>;
    return <main className="shop-page detail-layout"><div className="product-art detail-art">{product.category.name.slice(0, 1)}</div><section><span className="eyebrow">{product.category.name}</span><h1>{product.name}</h1><p>{product.description}</p><h2>${Number(product.price).toFixed(2)}</h2><p>{product.stock} available</p>
        {isLoggedIn ? <button className="shop-button" onClick={add}>Add to cart</button> : <Link className="shop-button" to="/login">Sign in to shop</Link>}{notice && <p className="shop-notice">{notice}</p>}</section></main>;
}
